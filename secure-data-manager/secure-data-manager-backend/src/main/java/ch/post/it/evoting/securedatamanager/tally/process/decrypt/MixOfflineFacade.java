/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.decrypt;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.TallyComponentShufflePayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.VerifiablePlaintextDecryption;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline.ProcessPlaintextsOutput;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.MixDecOfflineOutput;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.MixDecOfflineService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.ProcessPlaintextsService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;

/**
 * Handles the offline mixing steps.
 */
@Service
@ConditionalOnProperty("role.isTally")
public class MixOfflineFacade {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixOfflineFacade.class);

	private final BallotBoxService ballotBoxService;
	private final MixDecOfflineService mixDecOfflineService;
	private final VerifyMixOfflineService verifyMixOfflineService;
	private final ProcessPlaintextsService processPlaintextsService;
	private final TallyComponentVotesService tallyComponentVotesService;
	private final SignatureKeystore<Alias> signatureKeystoreServiceSdmTally;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final TallyComponentShufflePayloadFileRepository tallyComponentShufflePayloadFileRepository;

	@Autowired
	MixOfflineFacade(final BallotBoxService ballotBoxService,
			final MixDecOfflineService mixDecOfflineService,
			final VerifyMixOfflineService verifyMixOfflineService,
			final ProcessPlaintextsService processPlaintextsService,
			final TallyComponentVotesService tallyComponentVotesService,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystore<Alias> signatureKeystoreServiceSdmTally,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final TallyComponentShufflePayloadFileRepository tallyComponentShufflePayloadFileRepository) {
		this.ballotBoxService = ballotBoxService;
		this.mixDecOfflineService = mixDecOfflineService;
		this.verifyMixOfflineService = verifyMixOfflineService;
		this.processPlaintextsService = processPlaintextsService;
		this.tallyComponentVotesService = tallyComponentVotesService;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.tallyComponentShufflePayloadFileRepository = tallyComponentShufflePayloadFileRepository;
	}

	/**
	 * Coordinates the offline mixing: mixing, decryption, factorisation and persistence.
	 *
	 * @param electionEventId                the id of the election event for which we want to mix a ballot box. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    the id of the ballot box to mix. Must be non-null and a valid UUID.
	 * @param electoralBoardMembersPasswords the list of electoral board members' password. Not null
	 * @throws CheckedIllegalStateException if the ballot box has not been downloaded prior.
	 */
	public void mixOffline(final String electionEventId, final String ballotBoxId, final List<char[]> electoralBoardMembersPasswords)
			throws CheckedIllegalStateException {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(electoralBoardMembersPasswords);
		checkArgument(electoralBoardMembersPasswords.size() >= 2);

		final String ballotId = ballotBoxService.getBallotId(ballotBoxId);
		final ElectionEventContextPayload electionEventContextPayload = loadElectionEventContextPayload(electionEventId);
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();

		validateConsistency(electionEventId, ballotId, ballotBoxId);

		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final VerificationCardSetContext verificationCardSetContext = electionEventContext.verificationCardSetContexts().stream()
				.filter(vcsContext -> vcsContext.getBallotBoxId().equals(ballotBoxId))
				.collect(MoreCollectors.onlyElement());

		final PrimesMappingTable primesMappingTable = verificationCardSetContext.getPrimesMappingTable();

		final ControlComponentShufflePayload controlComponentShufflePayload = verifyMixOfflineService.verifyMixDecrypt(electionEventId, ballotId,
				ballotBoxId, verificationCardSetContext);

		ballotBoxService.updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.DECRYPTING);
		LOGGER.info("Mixing and decrypting. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		final MixDecOfflineOutput mixDecOfflineOutput = mixDecOfflineService.mixDecOffline(electionEventId, ballotId, ballotBoxId,
				primesMappingTable, controlComponentShufflePayload, electoralBoardMembersPasswords);
		LOGGER.info("Successfully mixed the votes and performed the final decryption. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]",
				electionEventId, ballotId, ballotBoxId);

		final TallyComponentShufflePayload tallyComponentShufflePayload = createAndPersistTallyComponentShufflePayload(electionEventId, ballotId,
				ballotBoxId, encryptionGroup, mixDecOfflineOutput);
		LOGGER.info("Persisted tally component shuffle payload. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId,
				ballotBoxId);

		final ProcessPlaintextsOutput processPlaintextsOutput = processPlaintextsService.processPlaintexts(electionEventId, ballotId, ballotBoxId,
				tallyComponentShufflePayload, primesMappingTable);
		LOGGER.info("Voter selections factorized. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		createAndPersistTallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId, encryptionGroup, processPlaintextsOutput);
		LOGGER.info("Persisted tally component votes payload. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId,
				ballotBoxId);
	}

	private void validateConsistency(final String electionEventId, final String ballotId, final String ballotBoxId)
			throws CheckedIllegalStateException {

		if (!ballotBoxService.isDownloaded(ballotBoxId)) {
			throw new CheckedIllegalStateException(String.format(
					"Ballot box has not been downloaded, hence it cannot be mixed. [electionEventId: %s, ballotId: %s, ballotBoxId: %S]",
					electionEventId, ballotId, ballotBoxId));
		}

		validateMixIsAllowed(electionEventId, ballotBoxId, LocalDateTime::now);
		validateBallotBoxConsistency(electionEventId);
	}

	@VisibleForTesting
	void validateMixIsAllowed(final String electionEventId, final String ballotBoxId, final Supplier<LocalDateTime> now) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(now);

		final int gracePeriod = ballotBoxService.getGracePeriod(ballotBoxId);
		final boolean isTestBallotBox = ballotBoxService.isTestBallotBox(ballotBoxId);
		final ElectionEventContext electionEventContext = electionEventContextPayloadService.load(electionEventId).getElectionEventContext();

		final boolean afterGracePeriod = now.get().isAfter(electionEventContext.finishTime().plusSeconds(gracePeriod));

		// Test ballot boxes can be mixed and decrypted at any time. Real ballot boxes can be mixed and decrypted only after the election event period ended.
		checkState(isTestBallotBox || afterGracePeriod,
				"The ballot box can not be mixed. [isTestBallotBox: %s, finishTime: %s, electionEventId: %s, ballotBoxId: %s]",
				isTestBallotBox, electionEventContext.finishTime(), electionEventId, ballotBoxId);
	}

	@VisibleForTesting
	void validateBallotBoxConsistency(final String electionEventId) {
		validateUUID(electionEventId);

		final List<String> ballotBoxIdsFromContext = electionEventContextPayloadService.load(electionEventId).getElectionEventContext()
				.verificationCardSetContexts().stream()
				.map(VerificationCardSetContext::getBallotBoxId)
				.toList();

		final List<String> ballotBoxIdsFromDb = ballotBoxService.getBallotBoxesId(electionEventId);

		final boolean isCountEquals = ballotBoxIdsFromDb.size() == ballotBoxIdsFromContext.size();
		checkState(isCountEquals,
				"The number of ballot boxes in the DB and in the context mismatch. [electionEventId: %s, dbCount: %s, contextCount: %s]",
				electionEventId, ballotBoxIdsFromDb.size(), ballotBoxIdsFromContext.size());

		checkState(hasNoDuplicates(ballotBoxIdsFromDb), "There are duplicate values. [electionEventId: %s, dbContent: %s]", electionEventId,
				ballotBoxIdsFromDb);
		checkState(hasNoDuplicates(ballotBoxIdsFromContext), "There are duplicate values. [electionEventId: %s, contextContent: %s]", electionEventId,
				ballotBoxIdsFromContext);

		final Set<String> uniqueBallotBoxIdsFromContext = new HashSet<>(ballotBoxIdsFromContext);
		final Set<String> uniqueBallotBoxIdsFromDb = new HashSet<>(ballotBoxIdsFromDb);
		final boolean isIdsStrictlyEqual = uniqueBallotBoxIdsFromContext.equals(uniqueBallotBoxIdsFromDb);
		checkState(isIdsStrictlyEqual,
				"The ballot boxes are not the same in the DB and in the context. [electionEventId: %s, dbContent: %s, contextContent: %s]",
				electionEventId, uniqueBallotBoxIdsFromDb, uniqueBallotBoxIdsFromContext);
	}

	private ElectionEventContextPayload loadElectionEventContextPayload(final String electionEventId) {
		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);

		final CryptoPrimitivesSignature signature = electionEventContextPayload.getSignature();

		checkState(signature != null, "The signature of the election event context payload is null. [electionEventId: %s]", electionEventId);

		final Hashable additionalContextData = ChannelSecurityContextData.electionEventContext(electionEventId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreServiceSdmTally.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload,
					additionalContextData, signature.signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the election event context. [electionEventId: %s]", electionEventId));
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(ElectionEventContextPayload.class,
					String.format("[electionEventId: %s]", electionEventId));
		}
		return electionEventContextPayload;
	}

	private TallyComponentShufflePayload createAndPersistTallyComponentShufflePayload(final String electionEventId, final String ballotId,
			final String ballotBoxId, final GqGroup encryptionGroup, final MixDecOfflineOutput mixDecOfflineOutput) {
		final VerifiableShuffle verifiableShuffle = mixDecOfflineOutput.getVerifiableShuffle();
		final VerifiablePlaintextDecryption verifiablePlaintextDecryption = mixDecOfflineOutput.getVerifiablePlaintextDecryption();

		final TallyComponentShufflePayload tallyComponentShufflePayload = new TallyComponentShufflePayload(encryptionGroup, electionEventId,
				ballotBoxId, verifiableShuffle, verifiablePlaintextDecryption);

		final Hashable additionalContextData = ChannelSecurityContextData.tallyComponentShuffle(electionEventId, ballotBoxId);
		final CryptoPrimitivesSignature signature = getPayloadSignature(tallyComponentShufflePayload, additionalContextData);
		tallyComponentShufflePayload.setSignature(signature);

		tallyComponentShufflePayloadFileRepository.savePayload(electionEventId, ballotId, ballotBoxId, tallyComponentShufflePayload);

		return tallyComponentShufflePayload;
	}

	private void createAndPersistTallyComponentVotesPayload(final String electionEventId, final String ballotId,
			final String ballotBoxId, final GqGroup encryptionGroup, final ProcessPlaintextsOutput processPlaintextsOutput) {
		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> encodedSelectedVotingOptions = processPlaintextsOutput.getSelectedEncodedVotingOptions();
		final List<List<String>> actualSelectedVotingOptions = processPlaintextsOutput.getSelectedDecodedVotingOptions();
		final List<List<String>> decodedWriteInVotes = processPlaintextsOutput.getSelectedDecodedWriteInVotes();

		final TallyComponentVotesPayload tallyComponentVotesPayload = new TallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId,
				encryptionGroup, encodedSelectedVotingOptions, actualSelectedVotingOptions, decodedWriteInVotes);

		final Hashable additionalContextData = ChannelSecurityContextData.tallyComponentVotes(electionEventId, ballotBoxId);
		final CryptoPrimitivesSignature signature = getPayloadSignature(tallyComponentVotesPayload, additionalContextData);
		tallyComponentVotesPayload.setSignature(signature);

		tallyComponentVotesService.save(tallyComponentVotesPayload);
	}

	private CryptoPrimitivesSignature getPayloadSignature(final SignedPayload payload, final Hashable additionalContextData) {
		try {
			final byte[] signature = signatureKeystoreServiceSdmTally.generateSignature(payload, additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException se) {
			throw new IllegalStateException(
					String.format("Failed to generate payload signature [%s, %s]", payload.getClass().getSimpleName(), additionalContextData), se);
		}
	}
}
