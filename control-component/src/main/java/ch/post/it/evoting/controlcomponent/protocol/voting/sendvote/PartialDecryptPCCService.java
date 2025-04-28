/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.function.Function;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponent.process.CcrjReturnCodesKeysService;
import ch.post.it.evoting.controlcomponent.protocol.preliminaries.extractedelectionevent.ExtractElectionEventService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;

@Service
public class PartialDecryptPCCService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartialDecryptPCCService.class);

	private final ExtractElectionEventService extractElectionEventService;
	private final PartialDecryptPCCAlgorithm partialDecryptPCCAlgorithm;
	private final CcrjReturnCodesKeysService ccrjReturnCodesKeysService;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	@Value("${nodeID}")
	private int nodeId;

	public PartialDecryptPCCService(final ExtractElectionEventService extractElectionEventService,
			final PartialDecryptPCCAlgorithm partialDecryptPCCAlgorithm,
			final CcrjReturnCodesKeysService ccrjReturnCodesKeysService,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.extractElectionEventService = extractElectionEventService;
		this.partialDecryptPCCAlgorithm = partialDecryptPCCAlgorithm;
		this.ccrjReturnCodesKeysService = ccrjReturnCodesKeysService;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
	}

	/**
	 * Invokes the PartialDecryptPCC algorithm.
	 *
	 * @param encryptionGroup         the encryption group. Must be non-null.
	 * @param primesMappingTable      the primes mapping table. Must be non-null.
	 * @param encryptedVerifiableVote the encrypted vote. Must be non-null.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if the inputs have different encryption groups.
	 */
	public PartialDecryptPCCOutput partialDecryptPCC(final GqGroup encryptionGroup, final PrimesMappingTable primesMappingTable,
			final EncryptedVerifiableVote encryptedVerifiableVote) {
		checkNotNull(encryptionGroup);
		checkNotNull(encryptedVerifiableVote);
		checkArgument(allEqual(
				Stream.of(encryptionGroup, primesMappingTable.getEncryptionGroup(), encryptedVerifiableVote.encryptedVote().getGroup()),
				Function.identity()));

		final ContextIds contextIds = encryptedVerifiableVote.contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardId = contextIds.verificationCardId();

		final int numberOfSelections = primesMappingTableAlgorithms.getPsi(primesMappingTable);
		final int numberOfWriteInsPlusOne = primesMappingTableAlgorithms.getDelta(primesMappingTable);

		final ExtractedElectionEvent extractedElectionEvent = extractElectionEventService.extractElectionEvent(electionEventId);
		checkState(extractedElectionEvent.encryptionGroup().equals(encryptionGroup),
				"The group of the extracted election event must be equal to the encryption group.");

		final ElGamalMultiRecipientKeyPair ccrjChoiceReturnCodesEncryptionKeyPair = ccrjReturnCodesKeysService.getCcrjChoiceReturnCodesEncryptionKeyPair(
				electionEventId);

		// Perform partial decryption of the encrypted partial Choice Return codes.
		final DecryptPCCContext decryptPCCContext = new DecryptPCCContext.Builder()
				.setNodeId(nodeId)
				.setVerificationCardId(verificationCardId)
				.setNumberOfSelections(numberOfSelections)
				.setNumberOfWriteInsPlusOne(numberOfWriteInsPlusOne)
				.setExtractedElectionEvent(extractedElectionEvent)
				.build();

		final PartialDecryptPCCInput partialDecryptPCCInput = new PartialDecryptPCCInput.Builder()
				.setEncryptedVote(encryptedVerifiableVote.encryptedVote())
				.setExponentiatedEncryptedVote(encryptedVerifiableVote.exponentiatedEncryptedVote())
				.setEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.encryptedPartialChoiceReturnCodes())
				.setCcrjChoiceReturnCodesEncryptionPublicKey(ccrjChoiceReturnCodesEncryptionKeyPair.getPublicKey())
				.setCcrjChoiceReturnCodesEncryptionSecretKey(ccrjChoiceReturnCodesEncryptionKeyPair.getPrivateKey())
				.build();

		LOGGER.debug("Performing Partial Decrypt PCC algorithm... [contextIds: {}, nodeId: {}]", contextIds, nodeId);

		return partialDecryptPCCAlgorithm.partialDecryptPCC(decryptPCCContext, partialDecryptPCCInput);
	}
}
