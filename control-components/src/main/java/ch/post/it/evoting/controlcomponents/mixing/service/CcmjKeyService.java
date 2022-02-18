/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.mixing.service;

import java.security.KeyManagementException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.Lock;

import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.support.locks.LockRegistry;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeys;
import ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeys;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.keymanagement.LockKey;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.domain.returncodes.CCPublicKey;
import ch.post.it.evoting.domain.returncodes.KeyCreationDTO;
import ch.post.it.evoting.domain.returncodes.KeyType;

@Service
public class CcmjKeyService {

	/**
	 * The size of the CCMj election keys corresponds to μ in the specification and must support the maximum supported number of write-ins.
	 */
	private static final int MU = 16;
	private static final Logger LOGGER = LoggerFactory.getLogger(CcmjKeyService.class);
	private final LockRegistry nodeLockRegistry;
	private final KeysManager keysManager;
	private final ElectionSigningKeysService electionSigningKeysService;
	@Value("${key.node.id}")
	String nodeId;

	public CcmjKeyService(final LockRegistry nodeLockRegistry, final KeysManager keysManager, final ElectionSigningKeysService electionSigningKeysService) {
		this.nodeLockRegistry = nodeLockRegistry;
		this.keysManager = keysManager;
		this.electionSigningKeysService = electionSigningKeysService;
	}

	@Transactional
	@Retryable(value = TimeoutException.class, maxAttempts = 5, backoff = @Backoff(delay = 1000, multiplier = 2, random = true))
	public KeyCreationDTO getOrGenerateKey(final KeyCreationDTO requestDTO)
			throws GeneralCryptoLibException, KeyManagementException, InterruptedException, TimeoutException {

		final String electionEventId = requestDTO.getElectionEventId();
		final ZonedDateTime from = requestDTO.getFrom();
		final ZonedDateTime to = requestDTO.getTo();

		//Election signing keys are required to generate CCMj election keys
		final ElectionSigningKeys electionSigningKeys = electionSigningKeysService.getOrCreateElectionSigningKeys(electionEventId, from, to);

		final CcmjElectionKeys ccmjElectionKeys = getOrCreateCCMjElectionKeys(requestDTO, electionEventId);

		final X509Certificate signingCertificate = electionSigningKeys.certificate();
		final ElGamalPublicKey ccmjElectionPublicKey = ccmjElectionKeys.getCcmjElectionPublicKey();

		final CCPublicKey generatedKey = new CCPublicKey();
		generatedKey.setKeytype(KeyType.CCM_J_ELECTION_KEY);
		generatedKey.setPublicKey(ccmjElectionPublicKey);
		generatedKey.setSignerCertificate(signingCertificate);
		generatedKey.setKeySignature(keysManager.getCcmjElectionPublicKeySignature(electionEventId));
		generatedKey.setNodeCACertificate(keysManager.nodeCACertificate());

		final KeyCreationDTO responseDTO = new KeyCreationDTO(requestDTO);
		responseDTO.setPublicKey(Collections.singletonList(generatedKey));

		return responseDTO;
	}

	//JVM safe
	private CcmjElectionKeys getOrCreateCCMjElectionKeys(final KeyCreationDTO requestDTO, final String electionEventId)
			throws InterruptedException, KeyManagementException, GeneralCryptoLibException, TimeoutException {
		//Node level lock across all instances
		final String lockId = LockKey.CCM_KEY.getKey();
		final Lock lock = nodeLockRegistry.obtain(lockId);

		CcmjElectionKeys ccmjElectionKeys;
		if (lock.tryLock(5, TimeUnit.SECONDS)) {
			try {
				LOGGER.info("Acquired node lock [node: {},lockId: {} ]", nodeId, lockId);

				final Optional<CcmjElectionKeys> optionalCCMjElectionKeys = keysManager.getCcmjElectionKeys(electionEventId);
				if (!optionalCCMjElectionKeys.isPresent()) {
					LOGGER.info("CCMj election keys do not exist");

					//Create CCM_ELECTION_KEY database entry. Elgamal Key Pair
					final CcmjElectionKeysSpec keySpec = new CcmjElectionKeysSpec
							.Builder()
							.setElectionEventId(electionEventId)
							.setLength(MU)
							.setElectoralAuthorityId(requestDTO.getResourceId())
							.setParameters(ElGamalEncryptionParameters.fromJson(requestDTO.getEncryptionParameters()))
							.build();

					ccmjElectionKeys = keysManager.createCcmElectionKey(keySpec);

				} else {
					ccmjElectionKeys = optionalCCMjElectionKeys.get();
				}
			} finally {
				lock.unlock();
				LOGGER.info("Released node lock");
			}
		} else {
			throw new TimeoutException("Failed to acquire node lock");
		}
		return ccmjElectionKeys;
	}

	public ElGamalPrivateKey getCcmjElectionSecretKey(final String electionId) throws KeyManagementException {
		return keysManager.getCcmjElectionSecretKey(electionId);
	}

	public PrivateKey getSigningKey(final String electionEventId) throws KeyManagementException {
		return electionSigningKeysService.getElectionSigningPrivateKey(electionEventId);
	}

	public X509Certificate[] getVerificationCertificateChain(final String electionEventId) throws KeyManagementException {
		// The chain consists of the verification key certificate and the node CA certificate.
		return new X509Certificate[] { electionSigningKeysService.getElectionSigningCertificate(electionEventId), keysManager.nodeCACertificate() };
	}

	public X509Certificate getPlatformCACertificate() {
		// The chain consists only of the verification key certificate.
		return keysManager.getPlatformCACertificate();
	}
}
