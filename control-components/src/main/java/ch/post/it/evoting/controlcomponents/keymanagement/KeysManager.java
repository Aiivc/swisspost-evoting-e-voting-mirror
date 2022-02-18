/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.text.MessageFormat.format;

import java.io.IOException;
import java.io.InputStream;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStore.PasswordProtection;
import java.security.KeyStore.PrivateKeyEntry;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.keymanagement.exception.InvalidKeyStoreException;
import ch.post.it.evoting.controlcomponents.keymanagement.exception.InvalidNodeCAException;
import ch.post.it.evoting.controlcomponents.keymanagement.exception.InvalidPasswordException;
import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.stores.StoresServiceAPI;
import ch.post.it.evoting.cryptolib.api.stores.bean.KeyStoreType;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;

/**
 * <p>
 * This implementation uses a relational database as persistence storage of the keys. Clients should respect the following rules while implementing
 * the transaction management:
 * <ul>
 * <li>The supplied {@link DataSource} must be configured with the auto-commit switched off.</li>
 * <li>All the methods like
 * {@code activateNodeKeys, createAndActivateNodeKeys, createXXX, getXXX, hasValidElectionSigningKeys}
 * must be invoked in transaction.</li>
 * <li>All the checked exceptions but the generic {@link KeyManagementException} indicates some
 * precondition check failure. They are thrown before any data is actually written to the database.
 * Thus in such a case the client can proceed with the current transaction without a risk to damage
 * the data.</li>
 * </ul>
 */
@Service
public class KeysManager {
	private static final Logger LOGGER = LoggerFactory.getLogger(KeysManager.class);

	private final AsymmetricServiceAPI asymmetricService;
	private final StoresServiceAPI storesService;
	private final Generator generator;
	private final KeysRepository keysRepository;
	private final Cache cache;
	private final String controlComponentId;

	private AtomicReference<NodeKeys> nodeKeys;

	public KeysManager(final AsymmetricServiceAPI asymmetricService, final StoresServiceAPI storesService, final Generator generator,
			final KeysRepository keysRepository, final Cache cache,
			@Value("${key.node.id}")
			final String controlComponentId) {
		this.asymmetricService = asymmetricService;
		this.storesService = storesService;
		this.generator = generator;
		this.keysRepository = keysRepository;
		this.cache = cache;
		this.controlComponentId = controlComponentId;
	}

	KeyStore loadKeyStore(final InputStream stream, final PasswordProtection password) throws IOException, KeyManagementException {
		final KeyStore keyStore;
		try {
			keyStore = storesService.loadKeyStore(KeyStoreType.PKCS12, stream, password.getPassword());
		} catch (final GeneralCryptoLibException e) {
			if (e.getCause().getCause() instanceof UnrecoverableEntryException) {
				throw new InvalidPasswordException("Password is invalid.", e);
			} else if (e.getCause() instanceof IOException) {
				throw (IOException) e.getCause();
			} else {
				throw new KeyManagementException("Failed to open keystore.", e);
			}
		}
		return keyStore;
	}

	X509Certificate[] getCertificates(final PrivateKeyEntry privateKeyEntry) throws InvalidNodeCAException {
		final Certificate[] certificateChain = privateKeyEntry.getCertificateChain();
		for (final Certificate certificate : certificateChain) {
			if (!(certificate instanceof X509Certificate)) {
				throw new InvalidNodeCAException("Certificate chain contains non-X509 certificates.");
			}
		}
		return (X509Certificate[]) certificateChain;
	}

	PrivateKeyEntry getPrivateKeyEntry(final KeyStore keyStore, final String alias, final PasswordProtection password) throws KeyManagementException {
		final PrivateKeyEntry entry;
		try {
			if (!keyStore.entryInstanceOf(alias, PrivateKeyEntry.class)) {
				throw new InvalidKeyStoreException(format("Invalid CCN CA alias ''{0}''", alias));
			}
			entry = (PrivateKeyEntry) keyStore.getEntry(alias, password);
		} catch (final UnrecoverableEntryException e) {
			throw new InvalidPasswordException("Password is invalid.", e);
		} catch (final KeyStoreException | NoSuchAlgorithmException e) {
			throw new KeyManagementException("Failed to open keystore.", e);
		}
		return entry;
	}

	public CcrjReturnCodesKeys createCcrjReturnCodesKeys(final CcrjReturnCodesKeysSpec ccrjReturnCodesKeysSpec) throws KeyManagementException {

		checkNotNull(ccrjReturnCodesKeysSpec);

		throwIfNodeKeysAbsent();

		final Optional<ElectionSigningKeys> electionSigningKeys = keysRepository.loadElectionSigningKeys(
				ccrjReturnCodesKeysSpec.getElectionEventId());
		if (!electionSigningKeys.isPresent()) {
			throw new KeyManagementException("Cannot create a CCRj Return Code key as there are no election signing keys present");
		}
		final String electionEventId = ccrjReturnCodesKeysSpec.getElectionEventId();
		final String verificationCardSetId = ccrjReturnCodesKeysSpec.getVerificationCardSetId();

		final CcrjReturnCodesKeys ccrjReturnCodesKeys;
		try {
			ccrjReturnCodesKeys = generator.generateCcrjReturnCodesKeys(ccrjReturnCodesKeysSpec, electionSigningKeys.get());
		} catch (final KeyManagementException e) {
			final String errorGenerationKeyPairs = String.format(
					"Error generating the CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
					electionEventId, verificationCardSetId, controlComponentId);

			LOGGER.error(errorGenerationKeyPairs);
			throw e;
		}

		final String keyPairsGeneratedMessage = String.format(
				"CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair successfully generated. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
				electionEventId, verificationCardSetId, controlComponentId);
		LOGGER.info(keyPairsGeneratedMessage);

		final String keyPairsSignedMessage = String.format(
				"CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair successfully signed. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
				electionEventId, verificationCardSetId, controlComponentId);
		LOGGER.info(keyPairsSignedMessage);

		try {

			keysRepository.saveCcrjReturnCodesKeys(ccrjReturnCodesKeysSpec.getElectionEventId(), ccrjReturnCodesKeysSpec.getVerificationCardSetId(),
					ccrjReturnCodesKeys);

			final String keyPairsStoredMessage = String.format(
					"CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair successfully stored. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
					electionEventId, verificationCardSetId, controlComponentId);
			LOGGER.info(keyPairsStoredMessage);

		} catch (final KeyManagementException e) {
			final String errorStoringKeyPairsMessage = String.format(
					"Error storing the CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
					electionEventId, verificationCardSetId, controlComponentId);

			LOGGER.error(errorStoringKeyPairsMessage);
			throw e;
		}

		return ccrjReturnCodesKeys;
	}

	public CcmjElectionKeys createCcmElectionKey(final CcmjElectionKeysSpec ccmjElectionKeysSpec) throws KeyManagementException {

		checkNotNull(ccmjElectionKeysSpec);

		throwIfNodeKeysAbsent();

		final Optional<ElectionSigningKeys> electionSigningKeys = keysRepository.loadElectionSigningKeys(ccmjElectionKeysSpec.getElectionEventId());
		if (!electionSigningKeys.isPresent()) {
			throw new KeyManagementException("Cannot create a CCM election key as there are no election signing keys present");
		}
		final String electionEventId = ccmjElectionKeysSpec.getElectionEventId();
		final String electoralAuthorityId = ccmjElectionKeysSpec.getElectoralAuthorityId();

		final CcmjElectionKeys ccmjElectionKeys;
		try {
			ccmjElectionKeys = generator.generateCcmjElectionKeys(ccmjElectionKeysSpec, electionSigningKeys.get());
		} catch (final KeyManagementException e) {
			final String errorKeyPairGenerationMessage = String.format(
					"Error generating the CCM_j election key pair. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
					electionEventId, electoralAuthorityId, controlComponentId);
			LOGGER.error(errorKeyPairGenerationMessage);
			throw e;
		}

		final String keyPairGeneratedAndSignedMessage = String.format(
				"CCM_j election key pair successfully generated and signed. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
				electionEventId, electoralAuthorityId, controlComponentId);
		LOGGER.info(keyPairGeneratedAndSignedMessage);

		try {
			keysRepository.saveCcmjElectionKeys(ccmjElectionKeysSpec.getElectionEventId(), ccmjElectionKeys);
		} catch (final KeyManagementException e) {
			final String errorKeyPairStoringMessage = String.format(
					"Error storing the CCM_j election key pair. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
					electionEventId, electoralAuthorityId, controlComponentId);
			LOGGER.error(errorKeyPairStoringMessage);
			throw e;
		}

		final String keyPairStoredMessage = String.format(
				"CCM_j election key pair successfully stored. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
				electionEventId, electoralAuthorityId, controlComponentId);
		LOGGER.info(keyPairStoredMessage);

		return ccmjElectionKeys;
	}

	public ElGamalPrivateKey getCcrjChoiceReturnCodesEncryptionSecretKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(() -> new KeyManagementException(
						"Can not get CCRj ChoiceReturnCodesEncryptionSecretKey as CCRj return codes keys are not present."))
				.getCcrjChoiceReturnCodesEncryptionSecretKey();
	}

	public ElGamalPublicKey getCcrjChoiceReturnCodesEncryptionPublicKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(() -> new KeyManagementException(
						"Can not get CcrjChoiceReturnCodesEncryptionPublicKey as CCRj return codes keys are not present."))
				.getCcrjChoiceReturnCodesEncryptionPublicKey();
	}

	public byte[] getCcrjChoiceReturnCodesEncryptionPublicKeySignature(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(() -> new KeyManagementException(
						"Can not get CcrjChoiceReturnCodesEncryptionPublicKeySignature as CCRj return codes keys are not present."))
				.getCcrjChoiceReturnCodesEncryptionPublicKeySignature();
	}

	public ElGamalEncryptionParameters getEncryptionParameters(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(() -> new KeyManagementException("Can not get EncryptionParameters as CCRj return codes keys are not present."))
				.getEncryptionParameters();
	}

	public ElGamalPrivateKey getCcrjReturnCodesGenerationSecretKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(
						() -> new KeyManagementException("Can not get CcrjReturnCodesGenerationSecretKey as CCRj return codes keys are not present."))
				.getCcrjReturnCodesGenerationSecretKey();
	}

	public ElGamalPublicKey getCcrjReturnCodesGenerationPublicKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(
						() -> new KeyManagementException("Can not get CcrjReturnCodesGenerationPublicKey as CCRj return codes keys are not present."))
				.getCcrjReturnCodesGenerationPublicKey();
	}

	public byte[] getCcrjReturnCodesGenerationPublicKeySignature(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId)
				.orElseThrow(() -> new KeyManagementException(
						"Can not get CcrjReturnCodesGenerationPublicKeySignature as CCRj return codes keys are not present."))
				.getCcrjReturnCodesGenerationPublicKeySignature();
	}

	public ElGamalPrivateKey getCcmjElectionSecretKey(final String electionEventId) throws KeyManagementException {
		return getCcmjElectionKeys(electionEventId)
				.orElseThrow(() -> new KeyManagementException("Can not get CCMj election secret key as election signing keys are not present."))
				.getCcmjElectionSecretKey();
	}

	public ElGamalPublicKey getCcmjElectionPublicKey(final String electionEventId) throws KeyManagementException {
		return getCcmjElectionKeys(electionEventId)
				.orElseThrow(() -> new KeyManagementException("Can not get CCMj election public key as election signing keys are not present."))
				.getCcmjElectionPublicKey();
	}

	public byte[] getCcmjElectionPublicKeySignature(final String electionEventId) throws KeyManagementException {
		return getCcmjElectionKeys(electionEventId)
				.orElseThrow(
						() -> new KeyManagementException("Can not get CCMj election public key signature as election signing keys are not present."))
				.getCcmjElectionPublicKeySignature();
	}

	public X509Certificate getPlatformCACertificate() {
		throwIfNodeKeysAbsent();

		// The existence of a non-empty certificate chain is mandatory, as the object cannot be built otherwise.
		return nodeKeys.get().caCertificateChain()[nodeKeys.get().caCertificateChain().length - 1];
	}

	public boolean hasNodeKeys() {
		return nodeKeys != null;
	}

	public X509Certificate nodeCACertificate() {
		throwIfNodeKeysAbsent();

		return nodeKeys.get().caCertificate();
	}

	public PublicKey nodeLogEncryptionPublicKey() {
		return nodeKeys.get().logEncryptionPublicKey();
	}

	public PrivateKey nodeLogSigningPrivateKey() {
		throwIfNodeKeysAbsent();

		return nodeKeys.get().logSigningPrivateKey();
	}

	@PreDestroy
	public void shutdown() {
		cache.shutdown();
	}

	@PostConstruct
	public void startup() {
		cache.startup();
	}

	void activateNodeKeys(final NodeKeys nodeKeys) {

		final PrivateKey privateKey = nodeKeys.encryptionPrivateKey();
		final PublicKey publicKey = nodeKeys.encryptionPublicKey();
		keysRepository.setEncryptionKeys(privateKey, publicKey);

		this.nodeKeys = new AtomicReference<>(nodeKeys);
	}

	public void checkNodeCAKeysMatch(final PrivateKey nodeCAPrivateKey, final PublicKey nodeCAPublicKey) throws InvalidNodeCAException {

		final byte[] bytes = nodeCAPublicKey.getEncoded();

		try {
			final byte[] signature = asymmetricService.sign(nodeCAPrivateKey, bytes);
			if (!asymmetricService.verifySignature(signature, nodeCAPublicKey, bytes)) {
				throw new InvalidNodeCAException("CCN CA keys do not match.");
			}
		} catch (final GeneralCryptoLibException e) {
			throw new InvalidNodeCAException("CCN CA keys are invalid.", e);
		}
	}

	void throwIfNodeKeysAbsent() {
		if (!hasNodeKeys()) {
			throw new IllegalStateException("Node keys are not activated.");
		}
	}

	public Optional<CcrjReturnCodesKeys> getCcrjReturnCodesKeys(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);

		throwIfNodeKeysAbsent();

		final CcrjReturnCodesKeys cacheCCRjReturnCodesKeys = cache.getCcrjReturnCodesKeys(electionEventId, verificationCardSetId);
		if (cacheCCRjReturnCodesKeys == null) {
			final Optional<CcrjReturnCodesKeys> ccrjReturnCodesKeys = keysRepository.loadCcrjReturnCodesKeys(electionEventId, verificationCardSetId);
			ccrjReturnCodesKeys.ifPresent(keys -> cache.putCcrjReturnCodesKeys(electionEventId, verificationCardSetId, keys));
			return ccrjReturnCodesKeys;
		} else {
			return Optional.of(cacheCCRjReturnCodesKeys);
		}
	}

	public Optional<CcmjElectionKeys> getCcmjElectionKeys(final String electionEventId) throws KeyManagementException {
		checkNotNull(electionEventId);
		throwIfNodeKeysAbsent();

		final CcmjElectionKeys cachedCcmjElectionKeys = cache.getCcmjElectionKeys(electionEventId);
		if (cachedCcmjElectionKeys == null) {
			final Optional<CcmjElectionKeys> ccmjElectionKeys = keysRepository.loadCcmjElectionKeys(electionEventId);
			ccmjElectionKeys.ifPresent(electionKeys -> cache.putCcmjElectionKeys(electionEventId, electionKeys));
			return ccmjElectionKeys;
		} else {
			return Optional.of(cachedCcmjElectionKeys);
		}
	}

	public NodeKeys getNodeKeys() {
		return nodeKeys.get();
	}
}
