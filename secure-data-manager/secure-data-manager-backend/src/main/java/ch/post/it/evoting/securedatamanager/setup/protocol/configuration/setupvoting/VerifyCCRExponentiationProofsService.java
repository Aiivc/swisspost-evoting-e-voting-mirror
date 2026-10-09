/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedNodeLongReturnCodeSharesChunk;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedSingleNodeLongReturnCodeSharesChunk;

@Service
@ConditionalOnProperty("role.isSetup")
public class VerifyCCRExponentiationProofsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyCCRExponentiationProofsService.class);

	private final VerifyCCRExponentiationProofsAlgorithm verifyCCRExponentiationProofsAlgorithm;

	public VerifyCCRExponentiationProofsService(final VerifyCCRExponentiationProofsAlgorithm verifyCCRExponentiationProofsAlgorithm) {
		this.verifyCCRExponentiationProofsAlgorithm = verifyCCRExponentiationProofsAlgorithm;
	}

	/**
	 * Invokes the VerifyCCRExponentiationProofs algorithm.
	 *
	 * @param electionEventContextPayload            the election event context payload. Must be non-null.
	 * @param primesMappingTable                     the primes mapping table. Must be non-null.
	 * @param verificationCardSetId                  the verification card set id. Must be non-null and a valid UUID.
	 * @param encryptedNodeLongReturnCodeSharesChunk the encrypted node long return code shares chunk. Must be non-null.
	 * @param proofVerifiedCallback                  callback invoked after each individual exponentiation proof is verified. Must be non-null.
	 * @return {@code true} if all proofs verify successfully, {@code false} otherwise.
	 */
	public boolean verifyCCRExponentiationProofs(final ElectionEventContextPayload electionEventContextPayload,
			final PrimesMappingTable primesMappingTable, final String verificationCardSetId,
			final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk,
			final Runnable proofVerifiedCallback) {
		validate(electionEventContextPayload, primesMappingTable, verificationCardSetId, encryptedNodeLongReturnCodeSharesChunk);
		checkNotNull(proofVerifiedCallback);

		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final String electionEventId = electionEventContext.electionEventId();
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();

		final VerifyCCRExponentiationProofsContext context = new VerifyCCRExponentiationProofsContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardIds(encryptedNodeLongReturnCodeSharesChunk.getVerificationCardIds())
				.setNumberOfVotingOptions(primesMappingTable.getNumberOfVotingOptions())
				.setMaximumNumberOfVotingOptions(electionEventContext.maximumNumberOfVotingOptions())
				.build();
		final VerifyCCRExponentiationProofsInput input = prepareVerifyCCRExponentiationProofsInput(encryptedNodeLongReturnCodeSharesChunk);

		final int chunkId = encryptedNodeLongReturnCodeSharesChunk.getChunkId();
		LOGGER.debug("Performing VerifyCCRExponentiationProofs algorithm... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
				electionEventId, verificationCardSetId, chunkId);

		return verifyCCRExponentiationProofsAlgorithm.verifyCCRExponentiationProofs(context, input, proofVerifiedCallback);
	}

	private static void validate(final ElectionEventContextPayload electionEventContextPayload, final PrimesMappingTable primesMappingTable,
			final String verificationCardSetId, final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk) {
		checkNotNull(electionEventContextPayload);
		checkNotNull(primesMappingTable);
		validateUUID(verificationCardSetId);
		checkNotNull(encryptedNodeLongReturnCodeSharesChunk);

		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final String electionEventId = electionEventContext.electionEventId();

		checkArgument(electionEventId.equals(encryptedNodeLongReturnCodeSharesChunk.getElectionEventId()),
				"The encrypted node long return code shares chunk does not correspond to the expected election event id. [expected: %s, actual: %s]",
				electionEventId, encryptedNodeLongReturnCodeSharesChunk.getElectionEventId());
		checkArgument(verificationCardSetId.equals(encryptedNodeLongReturnCodeSharesChunk.getVerificationCardSetId()),
				"The encrypted node long return code shares chunk does not correspond to the expected verification card set id. [expected: %s, actual: %s]",
				verificationCardSetId, encryptedNodeLongReturnCodeSharesChunk.getVerificationCardSetId());
		checkArgument(electionEventContextPayload.getEncryptionGroup().equals(primesMappingTable.getEncryptionGroup()),
				"The encryption group of the election event context payload and the primes mapping table must be equal.");

		checkArgument(electionEventContext.verificationCardSetContexts().stream()
						.map(VerificationCardSetContext::getVerificationCardSetId)
						.anyMatch(vcs -> vcs.equals(verificationCardSetId)),
				"The given verification card set id does not exist. [verificationCardSetId: %s]", verificationCardSetId);
	}

	private static VerifyCCRExponentiationProofsInput prepareVerifyCCRExponentiationProofsInput(
			final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk) {
		final ImmutableList<EncryptedSingleNodeLongReturnCodeSharesChunk> controlComponentCodeSharesChunks = encryptedNodeLongReturnCodeSharesChunk.getControlComponentCodeSharesChunks();

		final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterChoiceReturnCodeGenerationPublicKeysVectors = controlComponentCodeSharesChunks.stream()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getVoterChoiceReturnCodeGenerationPublicKeys)
				.collect(toGroupVector());

		final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterVoteCastReturnCodeGenerationPublicKeysVectors = controlComponentCodeSharesChunks.stream()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getVoterVoteCastReturnCodeGenerationPublicKeys)
				.collect(toGroupVector());

		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> partialChoiceReturnCodes = controlComponentCodeSharesChunks.stream()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getExponentiatedEncryptedHashedPartialChoiceReturnCodes)
				.map(GroupVector::from)
				.collect(toGroupVector());

		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> confirmationKeys = controlComponentCodeSharesChunks.stream()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getExponentiatedEncryptedHashedConfirmationKey)
				.map(GroupVector::from)
				.collect(toGroupVector());

		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> partialChoiceReturnCodesExponentiationProofs = controlComponentCodeSharesChunks.stream()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getProofsOfCorrectPartialChoiceReturnCodesExponentiation)
				.collect(toGroupVector());
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> confirmationKeyExponentiationProofs = controlComponentCodeSharesChunks.stream()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getProofsOfCorrectConfirmationKeyExponentiation)
				.collect(toGroupVector());

		return new VerifyCCRExponentiationProofsInput.Builder()
				.setEncryptedHashedPartialChoiceReturnCodes(encryptedNodeLongReturnCodeSharesChunk.getEncryptedHashedPartialChoiceReturnCodes())
				.setEncryptedHashedConfirmationKeys(encryptedNodeLongReturnCodeSharesChunk.getEncryptedHashedConfirmationKeys())
				.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
				.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
				.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(partialChoiceReturnCodes)
				.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(partialChoiceReturnCodesExponentiationProofs)
				.setExponentiatedEncryptedHashedConfirmationKeysVectors(confirmationKeys)
				.setProofsOfCorrectConfirmationKeysExponentiation(confirmationKeyExponentiationProofs)
				.build();
	}
}
