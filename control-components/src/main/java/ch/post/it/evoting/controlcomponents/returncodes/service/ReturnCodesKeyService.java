/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.service;

import java.security.KeyManagementException;
import java.security.cert.X509Certificate;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.TimeoutException;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeys;
import ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeys;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.domain.returncodes.CCPublicKey;
import ch.post.it.evoting.domain.returncodes.KeyCreationDTO;
import ch.post.it.evoting.domain.returncodes.KeyType;

@Service
public class ReturnCodesKeyService {

	private static final int CCR_J_RETURN_CODES_GENERATION_KEY_LENGTH = 1;

	/**
	 * The size of the CCRj Choice Return Codes encryption key corresponds to 𝜑 in the specification and must support the maximum number of
	 * selectable voting options
	 */
	private static final int PHI = 120;
	private final KeysManager keysManager;
	private final ElectionSigningKeysService electionSigningKeysService;
	@Value("${key.node.id}")
	String nodeId;

	public ReturnCodesKeyService(final KeysManager keysManager, final ElectionSigningKeysService electionSigningKeysService) {
		this.keysManager = keysManager;
		this.electionSigningKeysService = electionSigningKeysService;
	}

	@Transactional
	@Retryable(value = TimeoutException.class, maxAttempts = 5, backoff = @Backoff(delay = 1000, multiplier = 2, random = true))
	public KeyCreationDTO getOrGenerateKey(final KeyCreationDTO requestDTO)
			throws GeneralCryptoLibException, KeyManagementException, InterruptedException, TimeoutException {

		final String electionEventId = requestDTO.getElectionEventId();
		final String verificationCardSetId = requestDTO.getResourceId();
		final ZonedDateTime from = requestDTO.getFrom();
		final ZonedDateTime to = requestDTO.getTo();

		//Election signing keys are required to generate CCRj return codes key
		final ElectionSigningKeys electionSigningKeys = electionSigningKeysService.getOrCreateElectionSigningKeys(electionEventId, from, to);

		final CcrjReturnCodesKeys ccrjReturnCodesKeys = getOrCreateCCRjReturnCodesKeys(requestDTO, electionEventId, verificationCardSetId);

		final X509Certificate signingCertificate = electionSigningKeys.certificate();

		final CCPublicKey ccrReturnCodesGenerationPublicKey = new CCPublicKey();
		ccrReturnCodesGenerationPublicKey.setKeytype(KeyType.CCR_J_RETURN_CODES_GENERATION_KEY);
		ccrReturnCodesGenerationPublicKey.setPublicKey(ccrjReturnCodesKeys.getCcrjReturnCodesGenerationPublicKey());
		ccrReturnCodesGenerationPublicKey.setSignerCertificate(signingCertificate);
		ccrReturnCodesGenerationPublicKey.setNodeCACertificate(keysManager.nodeCACertificate());
		ccrReturnCodesGenerationPublicKey.setKeySignature(ccrjReturnCodesKeys.getCcrjReturnCodesGenerationPublicKeySignature());

		final CCPublicKey ccrChoiceReturnCodesEncryptionPublicKey = new CCPublicKey();
		ccrChoiceReturnCodesEncryptionPublicKey.setKeytype(KeyType.CCR_J_CHOICE_RETURN_CODES_ENCRYPTION_KEY);
		ccrChoiceReturnCodesEncryptionPublicKey.setPublicKey(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionPublicKey());
		ccrChoiceReturnCodesEncryptionPublicKey.setSignerCertificate(signingCertificate);
		ccrChoiceReturnCodesEncryptionPublicKey.setNodeCACertificate(keysManager.nodeCACertificate());
		ccrChoiceReturnCodesEncryptionPublicKey.setKeySignature(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionPublicKeySignature());

		final KeyCreationDTO responseDTO = new KeyCreationDTO(requestDTO);
		// Contains both the CcrjReturnCodesGenerationPublicKey and the ccrChoiceReturnCodesEncryptionPublicKey
		responseDTO.setPublicKey(Arrays.asList(ccrReturnCodesGenerationPublicKey, ccrChoiceReturnCodesEncryptionPublicKey));

		return responseDTO;
	}

	//JVM safe through optimistic locking
	private CcrjReturnCodesKeys getOrCreateCCRjReturnCodesKeys(final KeyCreationDTO requestDTO, final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException, GeneralCryptoLibException {
		final Optional<CcrjReturnCodesKeys> ccrjReturnCodesKeys = keysManager.getCcrjReturnCodesKeys(electionEventId, verificationCardSetId);
		if (!ccrjReturnCodesKeys.isPresent()) {
			final CcrjReturnCodesKeysSpec ccrjReturnCodesKeysSpec = new CcrjReturnCodesKeysSpec.Builder().setCcrjChoiceReturnCodesEncryptionKeyLength(PHI)
					.setElectionEventId(requestDTO.getElectionEventId())
					.setCcrjReturnCodesGenerationKeyLength(CCR_J_RETURN_CODES_GENERATION_KEY_LENGTH)
					.setVerificationCardSetId(requestDTO.getResourceId())
					.setParameters(ElGamalEncryptionParameters.fromJson(requestDTO.getEncryptionParameters()))
					.build();

			return keysManager.createCcrjReturnCodesKeys(ccrjReturnCodesKeysSpec);
		} else {
			return ccrjReturnCodesKeys.get();
		}
	}

}
