/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static ch.post.it.evoting.domain.SharedQueue.GEN_ENC_LONG_CODE_SHARES_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.GEN_ENC_LONG_CODE_SHARES_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.CcrjReturnCodesKeys;
import ch.post.it.evoting.controlcomponents.CcrjReturnCodesKeysService;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ChoiceCodeGenerationDTO;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SetupComponentVerificationData;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;

/**
 * Consumer class for the generation of Return Codes in the configuration phase of the Swiss Post Voting Protocol.
 */
@Service
public class ReturnCodesGenerationConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesGenerationConsumer.class);

	@SuppressWarnings("java:S115")
	private static final int l_HB64 = 44;

	private final RabbitTemplate rabbitTemplate;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ObjectMapper objectMapper;
	private final CcrjReturnCodesKeysService ccrjReturnCodesKeysService;
	private final GenEncLongCodeSharesAlgorithm genEncLongCodeSharesAlgorithm;
	private final VerificationCardSetService verificationCardSetService;

	@Value("${nodeID}")
	private int nodeId;

	public ReturnCodesGenerationConsumer(
			final RabbitTemplate rabbitTemplate,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ObjectMapper objectMapper,
			final CcrjReturnCodesKeysService ccrjReturnCodesKeysService,
			final GenEncLongCodeSharesAlgorithm genEncLongCodeSharesAlgorithm,
			final VerificationCardSetService verificationCardSetService) {

		this.rabbitTemplate = rabbitTemplate;
		this.signatureKeystoreService = signatureKeystoreService;
		this.objectMapper = objectMapper;
		this.ccrjReturnCodesKeysService = ccrjReturnCodesKeysService;
		this.genEncLongCodeSharesAlgorithm = genEncLongCodeSharesAlgorithm;
		this.verificationCardSetService = verificationCardSetService;
	}

	@RabbitListener(queues = GEN_ENC_LONG_CODE_SHARES_REQUEST_PATTERN + "${nodeID}", autoStartup = "false")
	public void onMessage(final Message message) throws IOException, TimeoutException {
		checkNotNull(message);

		final byte[] messageBody = message.getBody();
		final byte[] dtoBytes = new byte[messageBody.length - 1];
		System.arraycopy(messageBody, 1, dtoBytes, 0, messageBody.length - 1);

		final ChoiceCodeGenerationDTO<SetupComponentVerificationDataPayload> choiceCodeGenerationDTO = objectMapper
				.readValue(dtoBytes, new TypeReference<>() {
				});

		final SetupComponentVerificationDataPayload payload = choiceCodeGenerationDTO.getPayload();

		try {
			validateSignature(payload);
			final String electionEventId = payload.getElectionEventId();
			final String verificationCardSetId = payload.getVerificationCardSetId();
			final CcrjReturnCodesKeys ccrjReturnCodesKeys = ccrjReturnCodesKeysService.getCcrjReturnCodesKeys(electionEventId);
			final GqGroup gqGroup = ccrjReturnCodesKeys.ccrjChoiceReturnCodesEncryptionKeyPair().getGroup();

			// Sanity check the partial Choice Return Codes allow list before saving.
			final List<String> payloadAllowList = validateAllowList(payload);

			verificationCardSetService.updateAllowList(electionEventId, verificationCardSetId, payloadAllowList,
					payload.getCombinedCorrectnessInformation());

			final GenEncLongCodeSharesContext context = new GenEncLongCodeSharesContext.Builder()
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setGqGroup(gqGroup)
					.setNodeID(nodeId)
					.build();

			final GenEncLongCodeSharesInput input = new GenEncLongCodeSharesInput.Builder()
					.returnCodesGenerationSecretKey(ccrjReturnCodesKeys.ccrjReturnCodesGenerationSecretKey())
					.verificationCardIds(getVerificationCardIDs(payload))
					.verificationCardPublicKeys(getVerificationCardPublicKeys(payload))
					.encryptedHashedPartialChoiceReturnCodes(getEncryptedHashedPartialChoiceReturnCodes(payload))
					.encryptedHashedConfirmationKeys(getEncryptedHashedConfirmationKeys(payload))
					.build();

			final GenEncLongCodeSharesOutput output = genEncLongCodeSharesAlgorithm.genEncLongCodeShares(context, input);

			final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload =
					toControlComponentCodeSharesPayload(electionEventId, verificationCardSetId, gqGroup, payload, output);

			sendResponse(controlComponentCodeSharesPayload, choiceCodeGenerationDTO);

		} catch (final MessagingException e) {
			LOGGER.error("Failed to handle the return code generation request.", e);
		}
	}

	private ControlComponentCodeSharesPayload toControlComponentCodeSharesPayload(final String electionEventId,
			final String verificationCardSetId, final GqGroup gqGroup, final SetupComponentVerificationDataPayload payload,
			final GenEncLongCodeSharesOutput output) {
		final List<String> vc = getVerificationCardIDs(payload);
		final List<ControlComponentCodeShare> returnCodeGenerationOutputs = new ArrayList<>();

		checkArgument(vc.size() == output.getExponentiatedEncryptedHashedPartialChoiceReturnCodes().size());

		for (int id = 0; id < output.getExponentiatedEncryptedHashedPartialChoiceReturnCodes().size(); id++) {
			final String vc_id = vc.get(id);
			final GqElement voterChoiceReturnCodeGenerationPublicKeys = output.getVoterChoiceReturnCodeGenerationPublicKeys().get(id);
			final GqElement voterVoteCastReturnCodeGenerationPublicKeys = output.getVoterVoteCastReturnCodeGenerationPublicKeys().get(id);
			final ElGamalMultiRecipientCiphertext exponentiatedEncryptedHashedPartialChoiceReturnCodes =
					output.getExponentiatedEncryptedHashedPartialChoiceReturnCodes().get(id);
			final ExponentiationProof proofsCorrectExponentiationPartialChoiceReturnCodes =
					output.getProofsCorrectExponentiationPartialChoiceReturnCodes().get(id);
			final ElGamalMultiRecipientCiphertext exponentiatedEncryptedHashedConfirmationKeys =
					output.getExponentiatedEncryptedHashedConfirmationKeys().get(id);
			final ExponentiationProof proofsCorrectExponentiationConfirmationKeys =
					output.getProofsCorrectExponentiationConfirmationKeys().get(id);

			final ControlComponentCodeShare returnCodeGenerationOutput = new ControlComponentCodeShare(
					vc_id,
					new ElGamalMultiRecipientPublicKey(Collections.singletonList(voterChoiceReturnCodeGenerationPublicKeys)),
					new ElGamalMultiRecipientPublicKey(Collections.singletonList(voterVoteCastReturnCodeGenerationPublicKeys)),
					exponentiatedEncryptedHashedPartialChoiceReturnCodes,
					proofsCorrectExponentiationPartialChoiceReturnCodes,
					exponentiatedEncryptedHashedConfirmationKeys,
					proofsCorrectExponentiationConfirmationKeys);

			returnCodeGenerationOutputs.add(returnCodeGenerationOutput);
		}

		final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload =
				new ControlComponentCodeSharesPayload(payload.getTenantId(), electionEventId, verificationCardSetId, payload.getChunkId(), gqGroup,
						returnCodeGenerationOutputs, nodeId);

		signPayload(controlComponentCodeSharesPayload, electionEventId, verificationCardSetId);

		return controlComponentCodeSharesPayload;
	}

	private List<String> getVerificationCardIDs(final SetupComponentVerificationDataPayload payload) {
		final List<SetupComponentVerificationData> returnCodeGenerationInputs = payload.getSetupComponentVerificationData();

		return returnCodeGenerationInputs.stream().map(SetupComponentVerificationData::verificationCardId).toList();
	}

	private GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getVerificationCardPublicKeys(final SetupComponentVerificationDataPayload payload) {
		final List<SetupComponentVerificationData> returnCodeGenerationInputs = payload.getSetupComponentVerificationData();

		return returnCodeGenerationInputs.stream().map(SetupComponentVerificationData::verificationCardPublicKey).collect(GroupVector.toGroupVector());
	}

	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedHashedPartialChoiceReturnCodes(
			final SetupComponentVerificationDataPayload payload) {
		final List<SetupComponentVerificationData> returnCodeGenerationInputs = payload.getSetupComponentVerificationData();

		return returnCodeGenerationInputs.stream().map(SetupComponentVerificationData::encryptedHashedSquaredPartialChoiceReturnCodes)
				.collect(GroupVector.toGroupVector());
	}

	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedHashedConfirmationKeys(
			final SetupComponentVerificationDataPayload payload) {
		final List<SetupComponentVerificationData> returnCodeGenerationInputs = payload.getSetupComponentVerificationData();

		return returnCodeGenerationInputs.stream().map(SetupComponentVerificationData::encryptedHashedSquaredConfirmationKey)
				.collect(GroupVector.toGroupVector());
	}

	private void validateSignature(final SetupComponentVerificationDataPayload payload) {

		final String electionEventId = payload.getElectionEventId();
		final String verificationCardSetId = payload.getVerificationCardSetId();
		final String payloadId = String.format("[electionEventId: %s, verificationCardSetId: %s, chunkID: %s, nodeId: %s]",
				electionEventId, verificationCardSetId, payload.getChunkId(), nodeId);

		final CryptoPrimitivesSignature signature = payload.getSignature();
		checkState(signature != null, "The signature of the setup component verification data payload is null. %s", payloadId);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentVerificationData(electionEventId,
				verificationCardSetId);

		LOGGER.info("Checking the signature of payload... {}", payloadId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, payload,
					additionalContextData,
					signature.signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Unable to verify the setup component verification data payload signature. %s", payloadId),
					e);
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(SetupComponentVerificationDataPayload.class, payloadId);
		}

		LOGGER.info("Successfully verified the signature of the setup component verification data payload. {}", payloadId);
	}

	private List<String> validateAllowList(final SetupComponentVerificationDataPayload payload) {
		final List<String> payloadAllowList = payload.getPartialChoiceReturnCodesAllowList();
		final int totalNumberOfVotingOptions = payload.getCombinedCorrectnessInformation().getTotalNumberOfVotingOptions();
		final int numberOfVotingCards = payload.getSetupComponentVerificationData().size();
		checkArgument(totalNumberOfVotingOptions * numberOfVotingCards == payloadAllowList.size(), String.format(
				"The total number of voting options times the number of voting cards must be equal to the size of the partial Choice Return Codes allow list. [voting options: %s, voting cards: %s, allow list: %s]",
				totalNumberOfVotingOptions, numberOfVotingCards, payloadAllowList.size()));
		payloadAllowList.forEach(element -> checkArgument(element.length() == l_HB64, String.format(
				"At least one element in the partial Choice Return Codes allow list has incorrect length. [element: %s, allowed length: %s]", element,
				l_HB64)));
		final ArrayList<String> payloadAllowListCopy = new ArrayList<>(payloadAllowList);
		Collections.sort(payloadAllowListCopy);
		checkArgument(payloadAllowList.equals(payloadAllowListCopy), "The allow list is not lexicographically sorted.");

		return payloadAllowList;
	}

	private void sendResponse(final ControlComponentCodeSharesPayload responsePayload,
			final ChoiceCodeGenerationDTO<SetupComponentVerificationDataPayload> choiceCodeGenerationDTO) {

		final String responseJson;
		try {
			final ChoiceCodeGenerationDTO<ControlComponentCodeSharesPayload> choiceCodeGenerationDTOResponse =
					new ChoiceCodeGenerationDTO<>(choiceCodeGenerationDTO.getCorrelationId(), choiceCodeGenerationDTO.getRequestId(),
							responsePayload);

			responseJson = objectMapper.writeValueAsString(choiceCodeGenerationDTOResponse);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize response ChoiceCodeGenerationDTO.", e);
		}

		final byte[] serializedResponsePayloadBytes = responseJson.getBytes(StandardCharsets.UTF_8);

		// The MessagingService in the voting-server expects the first byte to be the type.
		final byte[] byteContent = new byte[serializedResponsePayloadBytes.length + 1];
		byteContent[0] = 0;
		System.arraycopy(serializedResponsePayloadBytes, 0, byteContent, 1, serializedResponsePayloadBytes.length);

		rabbitTemplate.convertAndSend(GEN_ENC_LONG_CODE_SHARES_RESPONSE_PATTERN + nodeId, byteContent);
	}

	private void signPayload(final ControlComponentCodeSharesPayload payload, final String electionEventId, final String verificationCardSetId) {
		final Hashable additionalContextData = ChannelSecurityContextData.controlComponentCodeShares(nodeId, electionEventId, verificationCardSetId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload, additionalContextData);

			payload.setSignature(new CryptoPrimitivesSignature(signature));

			LOGGER.info("Successfully signed control component code shares payload [nodeId: {}, electionEventId: {}, verificationCardSetId: {}]",
					nodeId, electionEventId, verificationCardSetId);
		} catch (final SignatureException se) {
			final String message = String.format(
					"Failed to sign the control component code shares payload [nodeId: %s, electionEventId: %s, verificationCardSetId: %s]",
					nodeId, electionEventId, verificationCardSetId);
			throw new IllegalStateException(message, se);
		}
	}
}
