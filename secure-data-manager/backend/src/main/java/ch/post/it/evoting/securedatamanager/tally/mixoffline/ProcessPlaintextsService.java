/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.TallyComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.PrimesMappingTableEntry;
import ch.post.it.evoting.domain.configuration.SetupComponentTallyDataPayload;
import ch.post.it.evoting.securedatamanager.SetupComponentTallyDataPayloadService;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;
import ch.post.it.evoting.securedatamanager.services.domain.model.mixing.PrimeFactors;

/**
 * Handles the processing plaintexts step of the offline mixing.
 */
@Service
@ConditionalOnProperty("role.isTally")
public class ProcessPlaintextsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessPlaintextsService.class);

	private final BallotService ballotService;
	private final ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;
	private final VotePrimeFactorsFileRepository votePrimeFactorsFileRepository;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadService;

	public ProcessPlaintextsService(final BallotService ballotService,
			final ProcessPlaintextsAlgorithm processPlaintextsAlgorithm,
			final VotePrimeFactorsFileRepository votePrimeFactorsFileRepository,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystore<Alias> signatureKeystoreService,
			final SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadService) {
		this.ballotService = ballotService;
		this.processPlaintextsAlgorithm = processPlaintextsAlgorithm;
		this.votePrimeFactorsFileRepository = votePrimeFactorsFileRepository;
		this.signatureKeystoreService = signatureKeystoreService;
		this.setupComponentTallyDataPayloadService = setupComponentTallyDataPayloadService;
	}

	/**
	 * Factorizes each plaintext vote and saves the list of selected encoded voting options.
	 *
	 * @param electionEventId                the identifier of the election. Must be non-null and a valid UUID.
	 * @param ballotId                       the identifier of the ballot. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    the identifier of the ballot box. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne the number of write-ins + 1. Must be greater or equal to 1.
	 * @param finalPayload                   the tally component shuffle payload. Must be non-null.
	 * @param electionEventContext           the election event context. Must be non-null.
	 * @return the list of all selected encoded voting options.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 * @throws IllegalArgumentException  if number of write-ins + 1 is strictly smaller than 1.
	 */
	List<PrimeFactors> processPlaintexts(final String electionEventId, final String ballotId, final String ballotBoxId,
			final int numberOfAllowedWriteInsPlusOne, final TallyComponentShufflePayload finalPayload,
			final ElectionEventContext electionEventContext) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);
		checkNotNull(finalPayload);
		checkNotNull(electionEventContext);
		checkArgument(numberOfAllowedWriteInsPlusOne >= 1, "The number of allowed write-ins + 1 must be at least 1.");

		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes = finalPayload.getVerifiablePlaintextDecryption().getDecryptedVotes();
		final Ballot ballot = ballotService.getBallot(electionEventId, ballotId);

		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);
		final int numberOfSelectableVotingOptions = combinedCorrectnessInformation.getTotalNumberOfSelections();

		final String verificationCardSetId = electionEventContext.getVerificationCardSetContexts().get(0).verificationCardSetId();

		final List<GqElement> encodedVotingOptions = loadSetupComponentTallyDataPayload(electionEventId, verificationCardSetId)
				.getPrimesMappingTable()
				.getPTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.toList();

		final List<PrimeFactors> selectedEncodedVotingOptions = processPlaintextsAlgorithm.processPlaintexts(decryptedVotes,
				numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne, encodedVotingOptions);

		votePrimeFactorsFileRepository.saveDecompressedVotes(selectedEncodedVotingOptions, electionEventId, ballotId, ballotBoxId);
		LOGGER.info("Decompressed votes persisted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		return selectedEncodedVotingOptions;
	}

	private SetupComponentTallyDataPayload loadSetupComponentTallyDataPayload(final String electionEventId, final String verificationCardSetId) {
		final SetupComponentTallyDataPayload setupComponentTallyDataPayload =
				setupComponentTallyDataPayloadService.load(electionEventId, verificationCardSetId);

		final CryptoPrimitivesSignature signature = setupComponentTallyDataPayload.getSignature();

		checkState(signature != null,
				"The signature of the setup component tally data payload is null. [electionEventId: %s, verificationCardSetId: %s]",
				electionEventId, electionEventId);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentTallyData(electionEventId, verificationCardSetId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, setupComponentTallyDataPayload,
					additionalContextData, setupComponentTallyDataPayload.getSignature().signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format(
							"Could not verify the signature of the setup component tally data payload. [electionEventId: %s, verificationCardSetId: %s]",
							electionEventId, electionEventId));
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(SetupComponentTallyDataPayload.class,
					String.format("[electionEventId: %s, verificationCardSetId: %s]", electionEventId, electionEventId));
		}

		return setupComponentTallyDataPayload;
	}
}
