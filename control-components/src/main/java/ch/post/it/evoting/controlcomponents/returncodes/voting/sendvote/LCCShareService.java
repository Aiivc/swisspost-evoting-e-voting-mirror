/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.returncodes.service.CreateLCCShareService.CreateLCCShareOutput;
import static ch.post.it.evoting.controlcomponents.returncodes.service.DecryptPCCService.DecryptPPCInput;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;

import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyManagementException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ControlComponentContext;
import ch.post.it.evoting.controlcomponents.returncodes.domain.LongChoiceReturnCodesShareExponentiationProof;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesMessage;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesMessageFactory;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesNodeContext;
import ch.post.it.evoting.controlcomponents.returncodes.service.CreateLCCShareService;
import ch.post.it.evoting.controlcomponents.returncodes.service.DecryptPCCService;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandRepository;
import ch.post.it.evoting.domain.cryptoadapters.CryptoAdapters;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.returncodes.EncryptedVerifiableVotePayload;
import ch.post.it.evoting.domain.returncodes.LongChoiceReturnCodesShare;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesShare;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCCPayload;

/**
 * Decrypts the partially decrypted encrypted Choice Return Codes and creates the CCR_j long Choice Return Code shares.
 */
@Service
public class LCCShareService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LCCShareService.class);
	private static final org.apache.logging.log4j.Logger SECURE_LOGGER = LogManager.getLogger("SecureLog");

	private static final int PHI = VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;

	private final KeysManager keysManager;
	private final ObjectMapper objectMapper;
	private final CommandRepository commandRepository;
	private final DecryptPCCService decryptPCCService;
	private final CreateLCCShareService createLCCShareService;
	private final ReturnCodesMessageFactory returnCodesMessageFactory;

	@Value("${nodeID}")
	private int nodeId;

	@Value("${keys.nodeId:defCcxId}")
	private String controlComponentId;

	public LCCShareService(
			final KeysManager keysManager,
			final ObjectMapper objectMapper,
			final CommandRepository commandRepository,
			final DecryptPCCService decryptPCCService,
			final CreateLCCShareService createLCCShareService,
			final ReturnCodesMessageFactory returnCodesMessageFactory) {
		this.keysManager = keysManager;
		this.objectMapper = objectMapper;
		this.commandRepository = commandRepository;
		this.decryptPCCService = decryptPCCService;
		this.createLCCShareService = createLCCShareService;
		this.returnCodesMessageFactory = returnCodesMessageFactory;
	}

	/**
	 * Decrypts the partially decrypted encrypted Choice Return Codes with the DecryptPCC_j algorithm and computes the CCR_j long Choice Return Codes
	 * share with the CreateLCCShare_j algorithm.
	 *
	 * @param partiallyDecryptedEncryptedPCCPayloads the partially decrypted encrypted node contributions.
	 * @return the Long Choice Return Codes share as a {@link LongReturnCodesShare}.
	 * @throws KeyManagementException if the retrieval of the Ccrj's Return Codes Generation secret key fails.
	 * @throws IOException            if the creation of the {@link DecryptPPCInput} fails.
	 */
	LongReturnCodesShare computeLCCShares(final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads)
			throws KeyManagementException, IOException {
		final ContextIds contextIds = partiallyDecryptedEncryptedPCCPayloads.get(0).getPartiallyDecryptedEncryptedPCC().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();
		final String requestId = partiallyDecryptedEncryptedPCCPayloads.get(0).getRequestId();
		final GqGroup gqGroup = partiallyDecryptedEncryptedPCCPayloads.get(0).getEncryptionGroup();

		LOGGER.debug("Starting decryption of the partially decrypted encrypted Choice Return Codes. [contextIds: {}]", contextIds);

		// Decrypt.
		final ReturnCodesNodeContext context = new ReturnCodesNodeContext(nodeId, electionEventId, verificationCardSetId, gqGroup);
		final DecryptPPCInput decryptPPCInput = buildDecryptPPCInput(partiallyDecryptedEncryptedPCCPayloads, contextIds, gqGroup);

		final GroupVector<GqElement, GqGroup> decryptedPartialChoiceCodes = decryptPCCService.decryptPCC(context, decryptPPCInput);

		// Create LCC shares.
		final ZqElement ccrjReturnCodesGenerationSecretKey = CryptoAdapters.convert(
				keysManager.getCcrjReturnCodesGenerationSecretKey(electionEventId, verificationCardSetId)).get(0);
		final CreateLCCShareOutput createLCCShareOutput = createLCCShareService.createLCCShare(decryptedPartialChoiceCodes,
				ccrjReturnCodesGenerationSecretKey, verificationCardId, context);

		// Create Secure log message.
		final LongChoiceReturnCodesShareExponentiationProof exponentiationProof = new LongChoiceReturnCodesShareExponentiationProof(
				verificationCardId, createLCCShareOutput.getHashedPartialChoiceReturnCodes(),
				createLCCShareOutput.getLongChoiceReturnCodeShare(), createLCCShareOutput.getExponentiationProof());

		final ControlComponentContext ccContext = new ControlComponentContext(electionEventId, verificationCardSetId, controlComponentId);
		final ReturnCodesMessage message = returnCodesMessageFactory
				.buildLongChoiceReturnCodesShareExponentiationProofLogMessage(ccContext, exponentiationProof);
		SECURE_LOGGER.info(message);

		return new LongChoiceReturnCodesShare(UUID.randomUUID(), electionEventId, verificationCardSetId, verificationCardId, requestId, nodeId,
				createLCCShareOutput.getLongChoiceReturnCodeShare(), createLCCShareOutput.getVoterChoiceReturnCodeGenerationPublicKey(),
				createLCCShareOutput.getExponentiationProof());
	}

	private DecryptPPCInput buildDecryptPPCInput(final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads,
			final ContextIds contextIds, final GqGroup gqGroup) throws IOException {

		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = partiallyDecryptedEncryptedPCCPayloads.stream()
				.map(PartiallyDecryptedEncryptedPCCPayload::getPartiallyDecryptedEncryptedPCC)
				.filter(pcc -> pcc.getNodeId() == nodeId)
				.findAny() // Uniqueness ensured by the combined payload.
				.orElseThrow(() -> new IllegalStateException(
						String.format("Missing node contribution. [contextIds: %s, nodeId: %d]", contextIds, nodeId)));
		final GroupVector<GqElement, GqGroup> exponentiatedGammas = partiallyDecryptedEncryptedPCC.getExponentiatedGammas();
		final List<PartiallyDecryptedEncryptedPCC> otherPartiallyDecryptedEncryptedPCC = partiallyDecryptedEncryptedPCCPayloads.stream()
				.map(PartiallyDecryptedEncryptedPCCPayload::getPartiallyDecryptedEncryptedPCC)
				.filter(pcc -> pcc.getNodeId() != nodeId)
				.sorted(Comparator.comparingInt(PartiallyDecryptedEncryptedPCC::getNodeId))
				.collect(Collectors.toList());
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherCcrExponentiatedGammas = otherPartiallyDecryptedEncryptedPCC.stream()
				.map(PartiallyDecryptedEncryptedPCC::getExponentiatedGammas)
				.collect(toGroupVector());
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherCcrExponentiationProofs = otherPartiallyDecryptedEncryptedPCC.stream()
				.map(PartiallyDecryptedEncryptedPCC::getExponentiationProofs)
				.collect(toGroupVector());

		// For now get the EncryptedVerifiableVote from the Command.
		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		final Optional<Command> command = commandRepository.findByContextIdAndContextAndNodeId(contextId,
				Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC.toString(), nodeId);
		final EncryptedVerifiableVote encryptedVerifiableVote = objectMapper.readValue(command
						.orElseThrow(() -> new IllegalStateException(String.format("Command not found. [contextIds: %s]", contextIds)))
						.getRequestPayload(), EncryptedVerifiableVotePayload.class)
				.getEncryptedVerifiableVote();

		// Keys will be provided by sdm configuration in the future. For now, use dummy keys and skip proof verification in DecryptPCC_j.
		final ElGamalMultiRecipientPublicKey dummyOtherCcrEncryptionPublicKey = new ElGamalMultiRecipientPublicKey(
				Stream.generate(() -> GqElement.GqElementFactory.fromValue(BigInteger.valueOf(4), gqGroup))
						.limit(PHI)
						.collect(Collectors.toList()));

		return new DecryptPPCInput.Builder()
				.addVerificationCardId(verificationCardId)
				.addExponentiatedGammaElements(exponentiatedGammas)
				.addOtherCcrExponentiatedGammaElements(otherCcrExponentiatedGammas)
				.addOtherCcrExponentiationProofs(otherCcrExponentiationProofs)
				.addOtherCcrChoiceReturnCodesEncryptionKeys(GroupVector.from(Collections.nCopies(3, dummyOtherCcrEncryptionPublicKey)))
				.addEncryptedVote(encryptedVerifiableVote.getEncryptedVote())
				.addExponentiatedEncryptedVote(encryptedVerifiableVote.getExponentiatedEncryptedVote())
				.addEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.getEncryptedPartialChoiceReturnCodes())
				.build();
	}

}
