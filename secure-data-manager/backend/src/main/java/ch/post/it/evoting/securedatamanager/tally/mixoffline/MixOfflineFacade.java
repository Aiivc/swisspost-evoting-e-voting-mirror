/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.security.SignatureException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.TallyComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.securedatamanager.configuration.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.services.application.exception.CheckedIllegalStateException;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.services.domain.model.mixing.PrimeFactors;

/**
 * Handles the offline mixing steps.
 */
@Service
@ConditionalOnProperty("role.isTally")
public class MixOfflineFacade {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixOfflineFacade.class);

	private final BallotBoxService ballotBoxService;
	private final ProcessPlaintextsService processPlaintextsService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final TallyComponentVotesService tallyComponentVotesService;
	private final MixDecOfflineService mixDecOfflineService;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally;
	private final VerifyMixDecOfflineService verifyMixDecOfflineService;

	@Autowired
	MixOfflineFacade(final BallotBoxService ballotBoxService,
			final ProcessPlaintextsService processPlaintextsService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final TallyComponentVotesService tallyComponentVotesService,
			final MixDecOfflineService mixDecOfflineService,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally,
			final VerifyMixDecOfflineService verifyMixDecOfflineService) {
		this.ballotBoxService = ballotBoxService;
		this.processPlaintextsService = processPlaintextsService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.tallyComponentVotesService = tallyComponentVotesService;
		this.mixDecOfflineService = mixDecOfflineService;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
		this.verifyMixDecOfflineService = verifyMixDecOfflineService;
	}

	/**
	 * Coordinates the offline mixing: mixing, decryption, factorisation and persistence.
	 *
	 * @param electionEventId                the id of the election event for which we want to mix a ballot box. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    the id of the ballot box to mix. Must be non-null and a valid UUID.
	 * @param electoralBoardMembersPasswords the list of electoral board members' password. Not null
	 * @throws ResourceNotFoundException    if no ballot can be found for this ballot box id.
	 * @throws CheckedIllegalStateException if the ballot box has not been downloaded prior.
	 */
	public void mixOffline(final String electionEventId, final String ballotBoxId, final List<char[]> electoralBoardMembersPasswords)
			throws ResourceNotFoundException, CheckedIllegalStateException {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(electoralBoardMembersPasswords);
		checkArgument(electoralBoardMembersPasswords.size() >= 2);

		final String ballotId = ballotBoxService.getBallotId(ballotBoxId);

		if (!ballotBoxService.isDownloaded(ballotBoxId)) {
			throw new CheckedIllegalStateException(String.format(
					"Ballot box has not been downloaded, hence it cannot be mixed. [electionEventId: %s, ballotId: %s, ballotBoxId: %S]",
					electionEventId, ballotId, ballotBoxId));
		}

		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);
		final boolean signatureValid;
		try {
			signatureValid = signatureKeystoreServiceSdmTally.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload,
					ChannelSecurityContextData.setupComponentPublicKeys(electionEventId),
					electionEventContextPayload.getSignature().signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the election event context. [electionEventId: %s]", electionEventId));
		}
		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(ElectionEventContextPayload.class,
					String.format("[electionEventId: %s]", electionEventId));
		}
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final int numberOfAllowedWriteInsPlusOne = electionEventContext.getMaxNumberOfWriteInFields() + 1;

		final ControlComponentShufflePayload lastNodePayload = verifyMixDecOfflineService.verifyMixDecrypt(electionEventId, ballotId, ballotBoxId,
				numberOfAllowedWriteInsPlusOne, electionEventContext);
		LOGGER.info("The online control-component's mixing and decryption proofs are valid. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]",
				electionEventId, ballotId, ballotBoxId);

		ballotBoxService.updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.DECRYPTING);
		LOGGER.info("Mixing and decrypting. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		final TallyComponentShufflePayload payload = mixDecOfflineService.mixDecrypt(electionEventId, ballotId, ballotBoxId, numberOfAllowedWriteInsPlusOne,
				lastNodePayload, electoralBoardMembersPasswords);
		LOGGER.info("Successfully mixed the votes and performed the final decryption. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]",
				electionEventId, ballotId, ballotBoxId);

		final List<PrimeFactors> voterSelections = processPlaintextsService.processPlaintexts(electionEventId, ballotId, ballotBoxId,
				numberOfAllowedWriteInsPlusOne, payload);
		LOGGER.info("Voter selections factorized. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		final List<List<BigInteger>> votes = voterSelections.stream()
				.map(vs -> vs.getFactors().stream()
						.map(GqElement::getValue)
						.toList())
				.toList();
		final TallyComponentVotesPayload tallyComponentVotesPayload = createTallyComponentVotesPayload(electionEventId, ballotBoxId, ballotId, votes);
		tallyComponentVotesService.save(tallyComponentVotesPayload);
		LOGGER.info("Persisted tally component votes. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		ballotBoxService.updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.DECRYPTED);
		LOGGER.info("Updated ballot box status to decrypted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId,
				ballotBoxId);
	}

	private TallyComponentVotesPayload createTallyComponentVotesPayload(final String electionEventId, final String ballotBoxId, final String ballotId,
			final List<List<BigInteger>> votes) {
		final TallyComponentVotesPayload tallyComponentVotesPayload = new TallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId, votes);
		try {
			final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(
					signatureKeystoreServiceSdmTally.generateSignature(tallyComponentVotesPayload,
							ChannelSecurityContextData.tallyComponentVotes(electionEventId, ballotBoxId)), null);
			tallyComponentVotesPayload.setSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not sign tally component votes payload. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]", electionEventId,
							ballotId, ballotBoxId));
		}
		return tallyComponentVotesPayload;
	}
}
