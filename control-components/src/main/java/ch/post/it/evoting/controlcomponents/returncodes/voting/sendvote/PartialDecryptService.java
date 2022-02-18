/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.returncodes.service.PartialDecryptPCCService.PartialDecryptPCCInput;
import static ch.post.it.evoting.controlcomponents.returncodes.service.PartialDecryptPCCService.PartialDecryptPCCInputBuilder;
import static ch.post.it.evoting.controlcomponents.returncodes.service.PartialDecryptPCCService.PartialDecryptPCCOutput;
import static ch.post.it.evoting.controlcomponents.returncodes.service.VerifyBallotCCRService.VerifyBallotCCRInput;
import static ch.post.it.evoting.controlcomponents.returncodes.service.VerifyBallotCCRService.VerifyBallotCCRInputBuilder;

import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesNodeContext;
import ch.post.it.evoting.controlcomponents.returncodes.domain.VerificationCardPublicKeyExtendedRepository;
import ch.post.it.evoting.controlcomponents.returncodes.service.PartialDecryptPCCService;
import ch.post.it.evoting.controlcomponents.returncodes.service.VerifyBallotCCRService;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.cryptoadapters.CryptoAdapters;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCC;

/**
 * Verifies the encrypted vote's zero-knowledge proofs and partially decrypts the partial Choice Return Codes.
 */
@Service
public class PartialDecryptService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartialDecryptService.class);
	private static final int BODY_POS = 1;
	private static final String SEPARATOR = "\\.";

	private final KeysManager keysManager;
	private final VerifyBallotCCRService verifyBallotCCRService;
	private final PartialDecryptPCCService partialDecryptPCCService;
	private final VerificationCardPublicKeyExtendedRepository verificationCardPublicKeyExtendedRepository;

	@Value("${nodeID}")
	private int nodeId;

	public PartialDecryptService(
			final KeysManager keysManager,
			final VerifyBallotCCRService verifyBallotCCRService,
			final PartialDecryptPCCService partialDecryptPCCService,
			final VerificationCardPublicKeyExtendedRepository verificationCardPublicKeyExtendedRepository) {
		this.keysManager = keysManager;
		this.verifyBallotCCRService = verifyBallotCCRService;
		this.partialDecryptPCCService = partialDecryptPCCService;
		this.verificationCardPublicKeyExtendedRepository = verificationCardPublicKeyExtendedRepository;
	}

	/**
	 * Verifies the {@link EncryptedVerifiableVote} in the VerifyBallotCCR_j algorithm and then partially decrypts the encrypted partial Choice Return
	 * Codes with the CCR_j Choice Return Codes encryption secret key in the PartialDecryptPCC_j algorithm.
	 *
	 * @param encryptedVerifiableVote the object containing the encrypted vote and the corresponding zero-knowledge proofs.
	 * @return the partially decrypted encrypted Partial Choice Return Codes as a {@link PartiallyDecryptedEncryptedPCC}.
	 * @throws KeyManagementException    if the retrieval of the Ccrj's keys fails.
	 * @throws GeneralCryptoLibException if the retrieval the of election and encryption public keys fails.
	 * @throws JsonProcessingException   if the deserialization of the election or encryption public keys fails.
	 */
	PartiallyDecryptedEncryptedPCC performPartialDecrypt(final EncryptedVerifiableVote encryptedVerifiableVote)
			throws KeyManagementException, GeneralCryptoLibException, JsonProcessingException {

		final ContextIds contextIds = encryptedVerifiableVote.getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();
		final GqGroup gqGroup = encryptedVerifiableVote.getEncryptedVote().getGroup();

		LOGGER.debug("Starting partial decryption of partial Choice Return Codes. [contextIds: {}]", contextIds);

		// Verify the encrypted vote's zero-knowledge proofs.
		final ReturnCodesNodeContext context = new ReturnCodesNodeContext(nodeId, electionEventId, verificationCardSetId, gqGroup);

		final GqElement verificationCardPublicKey = verificationCardPublicKeyExtendedRepository.findById(verificationCardId)
				.orElseThrow(() -> new IllegalArgumentException(String.format("No key found for id. [verificationCardId: %s]", verificationCardId)))
				.getVerificationCardPublicKey()
				.get(0);

		final VerifyBallotCCRInput input = new VerifyBallotCCRInputBuilder()
				.setVerificationCardId(verificationCardId)
				.setEncryptedVote(encryptedVerifiableVote.getEncryptedVote())
				.setExponentiatedEncryptedVote(encryptedVerifiableVote.getExponentiatedEncryptedVote())
				.setEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.getEncryptedPartialChoiceReturnCodes())
				.setVerificationCardPublicKey(verificationCardPublicKey)
				.setElectionPublicKey(getElectionPublicKey(encryptedVerifiableVote.getElectionPublicKey()))
				.setChoiceReturnCodesEncryptionPublicKey(
						getChoiceReturnCodesEncryptionPublicKey(encryptedVerifiableVote.getVerificationCardSetData()))
				.setExponentiationProof(encryptedVerifiableVote.getExponentiationProof())
				.setPlaintextEqualityProof(encryptedVerifiableVote.getPlaintextEqualityProof())
				.build();

		if (!verifyBallotCCRService.verifyBallotCCR(context, input)) {
			LOGGER.error("The client's encrypted vote zero-knowledge proofs are invalid. [contextIds: {}]", contextIds);
			throw new IllegalArgumentException("The client's encrypted vote zero-knowledge proofs are invalid.");
		}
		LOGGER.debug("The client's encrypted vote zero-knowledge proofs are valid. [contextIds: {}]", contextIds);

		// Perform partial decryption of the encrypted partial Choice Return codes.
		final ElGamalMultiRecipientPublicKey publicKey = CryptoAdapters.convert(
				keysManager.getCcrjChoiceReturnCodesEncryptionPublicKey(electionEventId, verificationCardSetId));
		final ElGamalMultiRecipientPrivateKey privateKey = CryptoAdapters.convert(
				keysManager.getCcrjChoiceReturnCodesEncryptionSecretKey(electionEventId, verificationCardSetId));

		final PartialDecryptPCCInput partialDecryptPCCInput = new PartialDecryptPCCInputBuilder()
				.setVerificationCardId(verificationCardId)
				.setEncryptedVote(encryptedVerifiableVote.getEncryptedVote())
				.setExponentiatedEncryptedVote(encryptedVerifiableVote.getExponentiatedEncryptedVote())
				.setEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.getEncryptedPartialChoiceReturnCodes())
				.setCcrjChoiceReturnCodesEncryptionPublicKey(publicKey)
				.setCcrjChoiceReturnCodesEncryptionSecretKey(privateKey)
				.createPartialDecryptPCCInput();
		final PartialDecryptPCCOutput partialDecryptPCCOutput = partialDecryptPCCService.partialDecryptPCC(context, partialDecryptPCCInput);
		LOGGER.info("Successfully partially decrypted the encrypted partial Choice Return Codes. [contextIds: {}]", contextIds);

		final GroupVector<GqElement, GqGroup> exponentiatedGammas = partialDecryptPCCOutput.getExponentiatedGammas();
		final GroupVector<ExponentiationProof, ZqGroup> exponentiationProofs = partialDecryptPCCOutput.getExponentiationProofs();

		return new PartiallyDecryptedEncryptedPCC(contextIds, nodeId, exponentiatedGammas, exponentiationProofs);
	}

	/**
	 * Currently, we do not verify the signature of the jwt because we don't have the admin board public key. This will be removed once the CCs have
	 * the election public key in their database.
	 */
	private ElGamalMultiRecipientPublicKey getElectionPublicKey(final String electionPublicKeyJwt)
			throws GeneralCryptoLibException, JsonProcessingException {

		final String bodyBase64 = electionPublicKeyJwt.split(SEPARATOR)[BODY_POS];
		final String bodyString = new String(Base64.getDecoder().decode(bodyBase64), StandardCharsets.UTF_8);

		final ObjectMapper objectMapper = new ObjectMapper();
		final JsonNode jsonNode = objectMapper.readTree(bodyString);
		final String encodedElectionPublicKey = jsonNode.get("objectToSign").get("publicKey").asText();

		final ElGamalPublicKey electionPublicKey = ElGamalPublicKey.fromJson(
				new String(Base64.getDecoder().decode(encodedElectionPublicKey), StandardCharsets.UTF_8));

		return CryptoAdapters.convert(electionPublicKey);
	}

	/**
	 * Currently, we do not verify the signature of the jwt because we don't have the admin board public key. This will be removed once the CCs have
	 * the choices Codes Encryption public key in their database.
	 */
	private ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey(final String verificationCardSetData)
			throws GeneralCryptoLibException, JsonProcessingException {

		final String bodyBase64 = verificationCardSetData.split(SEPARATOR)[BODY_POS];
		final String bodyString = new String(Base64.getDecoder().decode(bodyBase64), StandardCharsets.UTF_8);

		final ObjectMapper objectMapper = new ObjectMapper();
		final JsonNode jsonNode = objectMapper.readTree(bodyString);
		final String encodedChoicesCodesEncryptionPublicKey = jsonNode.get("objectToSign").get("choicesCodesEncryptionPublicKey").asText();

		final ElGamalPublicKey choiceReturnCodesEncryptionPublicKey = ElGamalPublicKey.fromJson(
				new String(Base64.getDecoder().decode(encodedChoicesCodesEncryptionPublicKey), StandardCharsets.UTF_8));

		return CryptoAdapters.convert(choiceReturnCodesEncryptionPublicKey);
	}

}
