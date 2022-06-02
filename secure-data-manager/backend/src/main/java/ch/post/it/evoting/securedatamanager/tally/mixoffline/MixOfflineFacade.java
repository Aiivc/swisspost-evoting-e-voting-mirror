/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static com.google.common.collect.ImmutableList.toImmutableList;

import java.math.BigInteger;
import java.security.SignatureException;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.MixnetFinalPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.MixnetShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.domain.tally.FactorizedVotesPayload;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.application.exception.CheckedIllegalStateException;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;
import ch.post.it.evoting.securedatamanager.services.domain.model.mixing.PrimeFactors;
import ch.post.it.evoting.securedatamanager.tally.MixnetShufflePayloadFileRepository;

/**
 * Handles the offline mixing steps.
 */
@Service
public class MixOfflineFacade {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixOfflineFacade.class);

	private final BallotBoxService ballotBoxService;
	private final MixnetShufflePayloadFileRepository shufflePayloadFileRepository;
	private final MixnetFinalPayloadFileRepository finalPayloadFileRepository;
	private final FactorizeService factorizeService;
	private final FactorizedVotesService factorizedVotesService;
	private final VotePrimeFactorsFileRepository votePrimeFactorsFileRepository;
	private final BallotService ballotService;
	private final MixDecOfflineService mixDecryptService;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally;

	@Autowired
	MixOfflineFacade(final BallotBoxService ballotBoxService, final MixnetShufflePayloadFileRepository shufflePayloadFileRepository,
			final MixnetFinalPayloadFileRepository finalPayloadFileRepository, final FactorizeService factorizeService,
			final VotePrimeFactorsFileRepository votePrimeFactorsFileRepository, final BallotService ballotService,
			final MixDecOfflineService mixDecryptService,
			final FactorizedVotesService factorizedVotesService,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally) {
		this.ballotBoxService = ballotBoxService;
		this.shufflePayloadFileRepository = shufflePayloadFileRepository;
		this.finalPayloadFileRepository = finalPayloadFileRepository;
		this.factorizeService = factorizeService;
		this.votePrimeFactorsFileRepository = votePrimeFactorsFileRepository;
		this.factorizedVotesService = factorizedVotesService;
		this.ballotService = ballotService;
		this.mixDecryptService = mixDecryptService;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
	}

	/**
	 * Coordinates the offline mixing: mixing, decryption, factorisation and persistence
	 *
	 * @param electionEventId the id of the election event for which we want to mix a ballot box. Not null
	 * @param ballotBoxId     the id of the ballot box to mix. Not null
	 * @throws ResourceNotFoundException    if no ballot can be found for this ballot box id
	 * @throws CheckedIllegalStateException if the ballot box has not been downloaded prior
	 */
	public void mixOffline(final String electionEventId, final String ballotBoxId) throws ResourceNotFoundException, CheckedIllegalStateException {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		final String ballotId = ballotBoxService.getBallotId(ballotBoxId);

		if (!ballotBoxService.isDownloaded(ballotBoxId)) {
			throw new CheckedIllegalStateException(String.format(
					"Ballot box has not been downloaded, hence it cannot be mixed. [electionEventId: %s, ballotId: %s, ballotBoxId: %S]",
					electionEventId, ballotId, ballotBoxId));
		}

		ballotBoxService.updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.DECRYPTING);
		LOGGER.info("Mixing and decrypting. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		final MixnetFinalPayload payload = mixDecrypt(electionEventId, ballotId, ballotBoxId);

		finalPayloadFileRepository.savePayload(electionEventId, ballotId, ballotBoxId, payload);
		LOGGER.info("Final payload persisted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes = payload.getVerifiablePlaintextDecryption().getDecryptedVotes();
		final GroupVector<GqElement, GqGroup> encodedVoterSelections = extractEncodedVoterSelection(decryptedVotes);
		final Ballot ballot = ballotService.getBallot(electionEventId, ballotId);
		final List<GqElement> encodedVotingOptions = getVoteOptions(payload.getEncryptionGroup(), ballot);
		final int numberOfSelections = getNumberOfSelections(ballot);

		final List<PrimeFactors> voterSelections = factorizeService.factorize(encodedVoterSelections, encodedVotingOptions, numberOfSelections);
		LOGGER.info("Voter selections factorized. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		votePrimeFactorsFileRepository.saveDecompressedVotes(voterSelections, electionEventId, ballotId, ballotBoxId);
		LOGGER.info("Decompressed votes persisted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		LOGGER.info("Persisting factorized votes. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId,
				ballotBoxId);
		List<List<BigInteger>> votes = voterSelections == null ?
				Collections.emptyList() :
				voterSelections.stream().map(vs -> vs.getFactors().stream().map(GqElement::getValue).toList()).toList();

		final FactorizedVotesPayload factorizedVotesPayload = createFactorizedVotesPayload(electionEventId, ballotBoxId, ballotId, votes);
		factorizedVotesService.save(factorizedVotesPayload);

		ballotBoxService.updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.DECRYPTED);
		LOGGER.info("Updated ballot box status to decrypted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId,
				ballotBoxId);
	}

	private FactorizedVotesPayload createFactorizedVotesPayload(final String electionEventId, final String ballotBoxId, final String ballotId,
			final List<List<BigInteger>> votes) {
		FactorizedVotesPayload factorizedVotesPayload = new FactorizedVotesPayload(electionEventId, ballotId, ballotBoxId, votes);
		try {
			CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(
					signatureKeystoreServiceSdmTally.generateSignature(factorizedVotesPayload,
							ChannelSecurityContextData.decodedVotes(electionEventId, ballotBoxId)), null);
			factorizedVotesPayload.setSignature(signature);
		} catch (SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not sign factorized votes payload. [electionEventId: %s, ballotId: %s, ballotboxId: %s]", electionEventId,
							ballotId, ballotBoxId));
		}
		return factorizedVotesPayload;
	}

	private GroupVector<GqElement, GqGroup> extractEncodedVoterSelection(final GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes) {
		// Currently, we do not support the write-ins and we remove the dummy votes here until decodePlaintexts is implemented.
		final GqElement identity = GqElementFactory.fromValue(BigInteger.ONE, decryptedVotes.getGroup());
		final Predicate<GqElement> isNotDummyVote = vote -> !vote.equals(identity);

		return decryptedVotes.stream()
				.map(message -> message.get(0))
				.filter(isNotDummyVote)
				.collect(toGroupVector());
	}

	/**
	 * Computes the allowed number of selections
	 */
	private int getNumberOfSelections(final Ballot ballot) {
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);
		return combinedCorrectnessInformation.getTotalNumberOfSelections();
	}

	private ImmutableList<GqElement> getVoteOptions(final GqGroup encryptionGroup, final Ballot ballot) {
		final List<BigInteger> encodedVotingOptions = ballot.getEncodedVotingOptions();
		return encodedVotingOptions.stream().map(bigInteger -> GqElementFactory.fromValue(bigInteger, encryptionGroup)).collect(toImmutableList());
	}

	/**
	 * Mixes and decrypts the votes in the specified ballot box.
	 *
	 * @param electionEventId identifier of the election event.
	 * @param ballotBoxId     identifier of the ballot box to mix and decrypt.
	 * @return the result of the mixing and decryption as a MixnetPayload object.
	 */
	private MixnetFinalPayload mixDecrypt(final String electionEventId, final String ballotId, final String ballotBoxId) {

		final int lastNodeId = Constants.NODE_IDS.last();
		final MixnetShufflePayload lastPayload = shufflePayloadFileRepository.getPayload(electionEventId, ballotId, ballotBoxId, lastNodeId);

		final GqGroup encryptionGroup = lastPayload.getEncryptionGroup();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = GroupVector.from(lastPayload.getEncryptedVotes());
		final ElGamalMultiRecipientPublicKey remainingElectionPublicKey = lastPayload.getRemainingElectionPublicKey();

		// Hard-coded passwords for now
		final ImmutableList<char[]> passwords = ImmutableList.of("Password_EB1_2".toCharArray(), "Password_EB2_2".toCharArray());

		final Instant start = Instant.now();

		final int NUMBER_OF_ALLOWED_WRITE_INS_PLUS_ONE = 1;
		MixDecOfflineOutput mixDecOfflineOutput = mixDecryptService
				.mixDecOffline(electionEventId, ballotId, NUMBER_OF_ALLOWED_WRITE_INS_PLUS_ONE, ciphertexts, passwords);
		LOGGER.info("Mixing duration was {}", Duration.between(start, Instant.now()));
		return new MixnetFinalPayload(encryptionGroup, mixDecOfflineOutput.getVerifiableShuffle(),
				mixDecOfflineOutput.getVerifiablePlaintextDecryption(), remainingElectionPublicKey);
	}
}
