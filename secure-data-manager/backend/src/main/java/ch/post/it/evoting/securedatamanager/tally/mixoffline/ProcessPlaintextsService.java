/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.collect.ImmutableList.toImmutableList;

import java.math.BigInteger;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.TallyComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;
import ch.post.it.evoting.securedatamanager.services.domain.model.mixing.PrimeFactors;

/**
 * Handles the processing plaintexts step of the offline mixing.
 */
@Service
public class ProcessPlaintextsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessPlaintextsService.class);

	private final BallotService ballotService;
	private final ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;
	private final VotePrimeFactorsFileRepository votePrimeFactorsFileRepository;

	public ProcessPlaintextsService(final BallotService ballotService,
			final ProcessPlaintextsAlgorithm processPlaintextsAlgorithm,
			final VotePrimeFactorsFileRepository votePrimeFactorsFileRepository) {
		this.ballotService = ballotService;
		this.processPlaintextsAlgorithm = processPlaintextsAlgorithm;
		this.votePrimeFactorsFileRepository = votePrimeFactorsFileRepository;
	}

	/**
	 * Factorizes each plaintext vote and saves the list of selected encoded voting options.
	 *
	 * @param electionEventId                the identifier of the election. Must be non-null and a valid UUID.
	 * @param ballotId                       the identifier of the ballot. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    the identifier of the ballot box. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne the number of write-ins + 1. Must be greater or equal to 1.
	 * @param finalPayload                   the tally component shuffle payload. Must be non-null.
	 * @return the list of all selected encoded voting options.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 * @throws IllegalArgumentException  if number of write-ins + 1 is strictly smaller than 1.
	 */
	List<PrimeFactors> processPlaintexts(final String electionEventId, final String ballotId, final String ballotBoxId,
			final int numberOfAllowedWriteInsPlusOne, final TallyComponentShufflePayload finalPayload) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);
		checkNotNull(finalPayload);
		checkArgument(numberOfAllowedWriteInsPlusOne >= 1, "The number of allowed write-ins + 1 must be at least 1.");

		final GqGroup group = finalPayload.getEncryptionGroup();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes = finalPayload.getVerifiablePlaintextDecryption().getDecryptedVotes();
		final Ballot ballot = ballotService.getBallot(electionEventId, ballotId);

		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);
		final int numberOfSelectableVotingOptions = combinedCorrectnessInformation.getTotalNumberOfSelections();

		final List<BigInteger> encodedVotingOptionsBigInteger = ballot.getEncodedVotingOptions();
		final ImmutableList<GqElement> encodedVotingOptions = encodedVotingOptionsBigInteger.stream()
				.map(bigInteger -> GqElement.GqElementFactory.fromValue(bigInteger, group))
				.collect(toImmutableList());

		final List<PrimeFactors> selectedEncodedVotingOptions = processPlaintextsAlgorithm.processPlaintexts(decryptedVotes,
				numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne, encodedVotingOptions);

		votePrimeFactorsFileRepository.saveDecompressedVotes(selectedEncodedVotingOptions, electionEventId, ballotId, ballotBoxId);
		LOGGER.info("Decompressed votes persisted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		return selectedEncodedVotingOptions;
	}
}
