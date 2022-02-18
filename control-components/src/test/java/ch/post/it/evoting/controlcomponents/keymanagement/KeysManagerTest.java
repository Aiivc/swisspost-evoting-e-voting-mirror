/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import static java.util.Collections.singletonList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStore.PasswordProtection;
import java.security.KeyStore.PrivateKeyEntry;
import java.security.KeyStoreException;
import java.security.KeyStoreSpi;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Timer;

import javax.security.auth.x500.X500Principal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.integration.support.locks.LockRegistry;

import ch.post.it.evoting.controlcomponents.keymanagement.exception.KeyAlreadyExistsException;
import ch.post.it.evoting.controlcomponents.keymanagement.exception.KeyNotFoundException;
import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.stores.StoresServiceAPI;
import ch.post.it.evoting.cryptolib.api.stores.bean.KeyStoreType;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.Exponent;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpGroupElement;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpSubgroup;

class KeysManagerTest {
	private static final PasswordProtection PASSWORD_PROTECTION = new PasswordProtection("password".toCharArray());

	private static final String ELECTION_EVENT_ID = "electionEventId";

	private static final String ELECTORAL_AUTHORITY_ID = "electoralAuthorityId";

	private static final String VERIFICATION_CARD_SET_ID = "verificationCardSetId";

	private static final String ENCRYPTION_PARAMETERS_JSON = "{\"encryptionParams\":{\"p\":\"AMoJqsCm6UG4B+FGO1Vh6qJcCJcMAVyZFIbZnTIZyD3XAQSTLdxVZxrXm5ZNQMajKAmjUfb3/BV84OgDZaNMXQziV2Uw6hQ70jUcswZ6ZfHAQBy+kwSozDM1LA6ndqp0JIGmPD7LqFIhv9ly7427ksgX1LjNR1tUInVaCS26dfP5wkZyCxwa9/3TapFpFugek+WSJqozaDSd89WAuqXrbBu0FMJWvBVvJapsjfJLEOXTHzdeWef9X5M4FY4Uk+/0WaDVZXy5JhcdoxuNU6Oy0/9buDrPfzlg5a26gpV5ei7XHfykYxdBIPUQoAmraSyUp/byhSDcQu6GJxkfknfAORU=\",\"q\":\"AJT/piLUjl6zN9D/Pc4GYsAG0KAS57H7xJ/mqb+ycbIl\",\"g\":\"ALNkOUZfTDbTMsCYUAKBAAzPdl7422rYGhca6GUAwEPQMlexuIZfIoft+ww54NDqGrUb4TFyw8Yy+y+9Ryb7AXNockro4XYfUjN6eiwOrPxfWG3r9BxqReWZRp74uQ2Ec1toVBrpHaXQNETOJpPBThMKKqrgIuPeAdMRM9U9viku8X0IDmHcqoNaI2o2fvFLFaxlzt5h4kzeJ0A5Twn8wwp5Uln0KcTBJf3H904Icq1u9WTvCTa1jQkoSzkNDQ1VABNFWBa/hW/RGAG7YqTurYHQB+9sMRpOiN10X+6ihdF5VgGpCgXfquKCSqa7I44vq2Vr9+Bm34Gjy+uDOJWrilg=\"}}";

	private static final String ALIAS = "alias";

	private AsymmetricServiceAPI asymmetricService;

	private NodeKeys nodeKeys;

	private ElectionSigningKeys electionSigningKeys;

	private CcmjElectionKeys ccmjElectionKeys;

	private CcrjReturnCodesKeys ccrjReturnCodesKeys;

	private StoresServiceAPI storesService;

	private Generator generator;

	private KeysRepository keysRepository;

	private Cache cache;

	private KeysManager manager;
	private ElectionSigningKeysService electionSigningKeysService;

	@BeforeEach
	public void setUp()
			throws GeneralCryptoLibException, NoSuchAlgorithmException, UnrecoverableEntryException, KeyStoreException, KeyManagementException,
			CertificateException, IOException {
		PrivateKey caPrivateKey = mock(PrivateKey.class);
		when(caPrivateKey.getAlgorithm()).thenReturn("RSA");
		PublicKey caPublicKey = mock(PublicKey.class);
		when(caPublicKey.getAlgorithm()).thenReturn("RSA");
		when(caPublicKey.getEncoded()).thenReturn(new byte[0]);
		X509Certificate caCertificate = mock(X509Certificate.class);
		when(caCertificate.getPublicKey()).thenReturn(caPublicKey);
		X509Certificate[] caCertificateChain = new X509Certificate[] { caCertificate };

		PrivateKey encryptionPrivateKey = mock(PrivateKey.class);
		PublicKey encryptionPublicKey = mock(PublicKey.class);
		X509Certificate encryptionCertificate = mock(X509Certificate.class);
		when(encryptionCertificate.getPublicKey()).thenReturn(encryptionPublicKey);
		X509Certificate[] encryptionCertificateChain = { encryptionCertificate, caCertificate };

		PrivateKey logSigningPrivateKey = mock(PrivateKey.class);
		PublicKey logSigningPublicKey = mock(PublicKey.class);
		X509Certificate logSigningCertificate = mock(X509Certificate.class);
		when(logSigningCertificate.getPublicKey()).thenReturn(logSigningPublicKey);
		X509Certificate[] logSigningCertificateChain = { logSigningCertificate, caCertificate };

		PrivateKey logEncryptionPrivateKey = mock(PrivateKey.class);
		PublicKey logEncryptionPublicKey = mock(PublicKey.class);
		X509Certificate logEncryptionCertificate = mock(X509Certificate.class);
		when(logEncryptionCertificate.getPublicKey()).thenReturn(logEncryptionPublicKey);
		X509Certificate[] logEncryptionCertificateChain = { logEncryptionCertificate, caCertificate };

		nodeKeys = new ch.post.it.evoting.controlcomponents.keymanagement.NodeKeys.Builder().setCAKeys(caPrivateKey, caCertificateChain)
				.setEncryptionKeys(encryptionPrivateKey, encryptionCertificateChain)
				.setLogSigningKeys(logSigningPrivateKey, logSigningCertificateChain)
				.setLogEncryptionKeys(logEncryptionPrivateKey, logEncryptionCertificateChain).build();

		PrivateKey electionSigingPrivateKey = mock(PrivateKey.class);
		PublicKey electionSigingPublicKey = mock(PublicKey.class);
		X509Certificate electionSigningCertificate = mock(X509Certificate.class);
		when(electionSigningCertificate.getPublicKey()).thenReturn(electionSigingPublicKey);
		X500Principal subjectPrincipal = new X500Principal("");
		when(electionSigningCertificate.getSubjectX500Principal()).thenReturn(subjectPrincipal);
		X500Principal issuerPrincipal = new X500Principal("");
		when(electionSigningCertificate.getIssuerX500Principal()).thenReturn(issuerPrincipal);
		when(electionSigningCertificate.getIssuerDN()).thenReturn(issuerPrincipal);
		when(electionSigningCertificate.getSerialNumber()).thenReturn(BigInteger.ONE);
		when(electionSigningCertificate.getEncoded()).thenReturn("encoded".getBytes(StandardCharsets.UTF_8));

		X509Certificate[] electionSigningCertificateChain = { electionSigningCertificate, caCertificate };
		electionSigningKeys = new ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeys(electionSigingPrivateKey, electionSigningCertificateChain);

		ZpSubgroup group = new ZpSubgroup(BigInteger.valueOf(2), BigInteger.valueOf(7), BigInteger.valueOf(3));

		List<Exponent> electionExponents = singletonList(new Exponent(group.getQ(), BigInteger.valueOf(2)));
		ElGamalPrivateKey electionPrivateKey = new ElGamalPrivateKey(electionExponents, group);
		List<ZpGroupElement> electionElements = singletonList(new ZpGroupElement(BigInteger.valueOf(2), group));
		ElGamalPublicKey electionPublicKey = new ElGamalPublicKey(electionElements, group);
		byte[] electionPublicKeySignature = { 1, 2, 3 };
		ccmjElectionKeys = new ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeys(electionPrivateKey, electionPublicKey, electionPublicKeySignature);

		List<Exponent> generationExponents = singletonList(new Exponent(group.getQ(), BigInteger.valueOf(3)));
		ElGamalPrivateKey generationPrivateKey = new ElGamalPrivateKey(generationExponents, group);
		List<ZpGroupElement> generationElements = singletonList(new ZpGroupElement(BigInteger.valueOf(3), group));
		ElGamalPublicKey generationPublicKey = new ElGamalPublicKey(generationElements, group);
		byte[] generationPublicKeySignature = { 4, 5, 6 };
		List<Exponent> decryptionExponents = singletonList(new Exponent(group.getQ(), BigInteger.valueOf(4)));
		ElGamalPrivateKey decryptionPrivateKey = new ElGamalPrivateKey(decryptionExponents, group);
		List<ZpGroupElement> decryptionElements = singletonList(new ZpGroupElement(BigInteger.valueOf(4), group));
		ElGamalPublicKey decryptionPublicKey = new ElGamalPublicKey(decryptionElements, group);
		byte[] decryptionPublicKeySignature = { 7, 8, 9 };
		ccrjReturnCodesKeys = new CcrjReturnCodesKeys.Builder()
				.setCcrjReturnCodesGenerationKeys(generationPrivateKey, generationPublicKey, generationPublicKeySignature)
				.setCcrjChoiceReturnCodesEncryptionKeys(decryptionPrivateKey, decryptionPublicKey, decryptionPublicKeySignature).build();

		asymmetricService = mock(AsymmetricServiceAPI.class);
		when(asymmetricService.sign(eq(caPrivateKey), any(byte[].class))).thenReturn(new byte[0]);
		when(asymmetricService.verifySignature(any(byte[].class), eq(caPublicKey), any(byte[].class))).thenReturn(true);

		KeyStoreSpi keyStoreSpi = mock(KeyStoreSpi.class);
		doReturn(new PrivateKeyEntry(caPrivateKey, caCertificateChain)).when(keyStoreSpi).engineGetEntry(ALIAS, PASSWORD_PROTECTION);
		doReturn(true).when(keyStoreSpi).engineEntryInstanceOf(ALIAS, PrivateKeyEntry.class);

		KeyStoreDouble store = new KeyStoreDouble(keyStoreSpi);
		store.load(null, null);

		storesService = mock(StoresServiceAPI.class);
		when(storesService.loadKeyStore(eq(KeyStoreType.PKCS12), any(InputStream.class), eq(PASSWORD_PROTECTION.getPassword()))).thenReturn(store);

		generator = mock(Generator.class);
		when(generator.generateNodeKeys(caPrivateKey, caCertificateChain)).thenReturn(nodeKeys);
		when(generator.generateElectionSigningKeys(eq(ELECTION_EVENT_ID), any(Date.class), any(Date.class), eq(nodeKeys)))
				.thenReturn(electionSigningKeys);
		when(generator.generateCcmjElectionKeys(any(ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec.class), eq(electionSigningKeys))).thenReturn(ccmjElectionKeys);
		when(generator.generateCcrjReturnCodesKeys(any(ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec.class), eq(electionSigningKeys))).thenReturn(ccrjReturnCodesKeys);

		keysRepository = mock(KeysRepository.class);
		when(keysRepository.loadNodeKeys(PASSWORD_PROTECTION)).thenReturn(nodeKeys);
		when(keysRepository.loadElectionSigningKeys(ELECTION_EVENT_ID)).thenReturn(Optional.of(electionSigningKeys));
		when(keysRepository.loadCcmjElectionKeys(ELECTION_EVENT_ID)).thenReturn(Optional.ofNullable(ccmjElectionKeys));
		when(keysRepository.loadCcrjReturnCodesKeys(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)).thenReturn(Optional.of(ccrjReturnCodesKeys));

		cache = new ch.post.it.evoting.controlcomponents.keymanagement.Cache(new Timer(), Duration.ofHours(1));

		manager = new ch.post.it.evoting.controlcomponents.keymanagement.KeysManager(asymmetricService, storesService, generator, keysRepository, cache, "nodeId");
		LockRegistry nodeLockRegistry = mock(LockRegistry.class);
		electionSigningKeysService = new ElectionSigningKeysService(manager, generator, keysRepository, cache, "nodeId", nodeLockRegistry);
	}

	@AfterEach
	public void tearDown() {
		cache.shutdown();
	}
	

	@Test
	void testCcrjReturnCodesKeysCaching() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionSecretKey(),
				manager.getCcrjChoiceReturnCodesEncryptionSecretKey(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));

		Assertions.assertEquals(ccrjReturnCodesKeys, cache.getCcrjReturnCodesKeys(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));

		Assertions.assertEquals(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionSecretKey(),
				manager.getCcrjChoiceReturnCodesEncryptionSecretKey(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));

		verify(keysRepository, times(1)).loadCcrjReturnCodesKeys(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);
	}

	@Test
	void testCreateCcrjReturnCodesKeys() throws KeyManagementException, GeneralCryptoLibException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = ElGamalEncryptionParameters.fromJson(ENCRYPTION_PARAMETERS_JSON);
		ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setVerificationCardSetId(VERIFICATION_CARD_SET_ID).setParameters(parameters).setCcrjReturnCodesGenerationKeyLength(1)
				.setCcrjChoiceReturnCodesEncryptionKeyLength(1).build();
		manager.createCcrjReturnCodesKeys(spec);
		verify(keysRepository).loadElectionSigningKeys(ELECTION_EVENT_ID);
		verify(generator).generateCcrjReturnCodesKeys(spec, electionSigningKeys);
		verify(keysRepository).saveCcrjReturnCodesKeys(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, ccrjReturnCodesKeys);
	}

	@Test
	void testCreateCcrjReturnCodesKeysElectionSigningKeysAlreadyExist() throws KeyManagementException, GeneralCryptoLibException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = ElGamalEncryptionParameters.fromJson(ENCRYPTION_PARAMETERS_JSON);
		ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setVerificationCardSetId(VERIFICATION_CARD_SET_ID).setParameters(parameters).setCcrjReturnCodesGenerationKeyLength(1)
				.setCcrjChoiceReturnCodesEncryptionKeyLength(1).build();
		doThrow(new KeyAlreadyExistsException("test")).when(keysRepository)
				.saveCcrjReturnCodesKeys(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, ccrjReturnCodesKeys);
		Assertions.assertThrows(KeyAlreadyExistsException.class, () -> manager.createCcrjReturnCodesKeys(spec));
	}

	@Test
	void testCreateCcrjReturnCodesKeysElectionSigningKeysDatabaseError() throws KeyManagementException, GeneralCryptoLibException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = ElGamalEncryptionParameters.fromJson(ENCRYPTION_PARAMETERS_JSON);
		ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setVerificationCardSetId(VERIFICATION_CARD_SET_ID).setParameters(parameters).setCcrjReturnCodesGenerationKeyLength(1)
				.setCcrjChoiceReturnCodesEncryptionKeyLength(1).build();
		doThrow(new KeyManagementException("test")).when(keysRepository)
				.saveCcrjReturnCodesKeys(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, ccrjReturnCodesKeys);
		Assertions.assertThrows(KeyManagementException.class, () -> manager.createCcrjReturnCodesKeys(spec));
	}

	@Test
	void testCreateCcrjReturnCodesKeysElectionSigningKeysGeneratorError() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setVerificationCardSetId(VERIFICATION_CARD_SET_ID).setParameters(parameters).setCcrjReturnCodesGenerationKeyLength(1)
				.setCcrjChoiceReturnCodesEncryptionKeyLength(1).build();
		when(generator.generateCcrjReturnCodesKeys(spec, electionSigningKeys)).thenThrow(new KeyManagementException("test"));
		Assertions.assertThrows(KeyManagementException.class, () -> manager.createCcrjReturnCodesKeys(spec));
	}

	@Test
	void testCreateCcrjReturnCodesKeysElectionSigningKeysNotFound() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcrjReturnCodesKeysSpec spec = new CcrjReturnCodesKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setVerificationCardSetId(VERIFICATION_CARD_SET_ID).setParameters(parameters).setCcrjReturnCodesGenerationKeyLength(1)
				.setCcrjChoiceReturnCodesEncryptionKeyLength(1).build();
		when(keysRepository.loadElectionSigningKeys(ELECTION_EVENT_ID)).thenThrow(new KeyNotFoundException("test"));
		Assertions.assertThrows(KeyNotFoundException.class, () -> manager.createCcrjReturnCodesKeys(spec));
	}

	@Test
	void testCreateElectionSigningKeysStringDateDate() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Date validFrom = new Date();
		Date validTo = new Date(validFrom.getTime() + 1000);
		electionSigningKeysService.createElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo);
		verify(generator).generateElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo, nodeKeys);
		verify(keysRepository).saveElectionSigningKeys(ELECTION_EVENT_ID, electionSigningKeys);
	}

	@Test
	void testCreateElectionSigningKeysStringDateDateAlreadyExist() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		doThrow(new KeyAlreadyExistsException("test")).when(keysRepository).saveElectionSigningKeys(ELECTION_EVENT_ID, electionSigningKeys);
		Date validFrom = new Date();
		Date validTo = new Date(validFrom.getTime() + 1000);
		Assertions.assertThrows(KeyAlreadyExistsException.class, () -> electionSigningKeysService.createElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo));
	}

	@Test
	void testCreateElectionSigningKeysStringDateDateDatabaseError() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		doThrow(new KeyManagementException("test")).when(keysRepository).saveElectionSigningKeys(ELECTION_EVENT_ID, electionSigningKeys);
		Date validFrom = new Date();
		Date validTo = new Date(validFrom.getTime() + 1000);
		Assertions.assertThrows(KeyManagementException.class, () -> electionSigningKeysService.createElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo));
	}

	@Test
	void testCreateElectionSigningKeysStringDateDateGeneratorError() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Date validFrom = new Date();
		Date validTo = new Date(validFrom.getTime() + 1000);
		when(generator.generateElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo, nodeKeys)).thenThrow(new KeyManagementException("test"));
		Assertions.assertThrows(KeyManagementException.class, () -> electionSigningKeysService.createElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo));
	}

	@Test
	void testCreateElectionSigningKeysStringZonedDateTimeZonedDateTime() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ZonedDateTime validFrom = ZonedDateTime.now();
		ZonedDateTime validTo = validFrom.plusSeconds(1);
		electionSigningKeysService.createElectionSigningKeys(ELECTION_EVENT_ID, validFrom, validTo);
		verify(generator).generateElectionSigningKeys(ELECTION_EVENT_ID, Date.from(validFrom.toInstant()), Date.from(validTo.toInstant()), nodeKeys);
	}

	@Test
	void testCreateCcmjElectionKeys() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setElectoralAuthorityId(ELECTORAL_AUTHORITY_ID).setParameters(parameters).setLength(1).build();
		manager.createCcmElectionKey(spec);
		verify(keysRepository).loadElectionSigningKeys(ELECTION_EVENT_ID);
		verify(generator).generateCcmjElectionKeys(spec, electionSigningKeys);
		verify(keysRepository).saveCcmjElectionKeys(ELECTION_EVENT_ID, ccmjElectionKeys);
	}

	@Test
	void testCreateCcmjElectionKeysAlreadyElectionSigningKeysNotFound() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setElectoralAuthorityId(ELECTORAL_AUTHORITY_ID).setParameters(parameters).setLength(1).build();
		when(keysRepository.loadElectionSigningKeys(ELECTION_EVENT_ID)).thenThrow(new KeyNotFoundException("test"));
		Assertions.assertThrows(KeyNotFoundException.class, () -> manager.createCcmElectionKey(spec));
	}

	@Test
	void testCreateCcmjElectionKeysAlreadyExist() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setElectoralAuthorityId(ELECTORAL_AUTHORITY_ID).setParameters(parameters).setLength(1).build();
		doThrow(new KeyAlreadyExistsException("test")).when(keysRepository).saveCcmjElectionKeys(ELECTION_EVENT_ID, ccmjElectionKeys);
		Assertions.assertThrows(KeyAlreadyExistsException.class, () -> manager.createCcmElectionKey(spec));
	}

	@Test
	void testCreateCcmjElectionKeysDatabaseError() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec spec = new ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setElectoralAuthorityId(ELECTORAL_AUTHORITY_ID).setParameters(parameters).setLength(1).build();
		doThrow(new KeyManagementException("test")).when(keysRepository).saveCcmjElectionKeys(ELECTION_EVENT_ID, ccmjElectionKeys);
		Assertions.assertThrows(KeyManagementException.class, () -> manager.createCcmElectionKey(spec));
	}

	@Test
	void testCreateCcmjElectionKeysGeneratorError() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		ElGamalEncryptionParameters parameters = mock(ElGamalEncryptionParameters.class);
		ch.post.it.evoting.controlcomponents.keymanagement.CcmjElectionKeysSpec spec = new CcmjElectionKeysSpec.Builder().setElectionEventId(ELECTION_EVENT_ID)
				.setElectoralAuthorityId(ELECTORAL_AUTHORITY_ID).setParameters(parameters).setLength(1).build();
		when(generator.generateCcmjElectionKeys(spec, electionSigningKeys)).thenThrow(new KeyNotFoundException("test"));
		Assertions.assertThrows(KeyManagementException.class, () -> manager.createCcmElectionKey(spec));
	}

	@Test
	void testElectionSigningKeysCaching() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(electionSigningKeys.privateKey(), electionSigningKeysService.getElectionSigningPrivateKey(ELECTION_EVENT_ID));

		Assertions.assertEquals(electionSigningKeys, cache.getElectionSigningKeys(ELECTION_EVENT_ID));

		Assertions.assertEquals(electionSigningKeys.privateKey(), electionSigningKeysService.getElectionSigningPrivateKey(ELECTION_EVENT_ID));

		verify(keysRepository, times(1)).loadElectionSigningKeys(ELECTION_EVENT_ID);
	}

	@Test
	void testGetCcrjChoiceReturnCodesEncryptionSecretKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionSecretKey(),
				manager.getCcrjChoiceReturnCodesEncryptionSecretKey(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetCcrjChoiceReturnCodesEncryptionPublicKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionPublicKey(),
				manager.getCcrjChoiceReturnCodesEncryptionPublicKey(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetCcrjChoiceReturnCodesEncryptionPublicKeySignature() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertArrayEquals(ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionPublicKeySignature(),
				manager.getCcrjChoiceReturnCodesEncryptionPublicKeySignature(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetEncryptionParameters() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccrjReturnCodesKeys.getEncryptionParameters(), manager.getEncryptionParameters(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetCcrjReturnCodesGenerationSecretKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccrjReturnCodesKeys.getCcrjReturnCodesGenerationSecretKey(),
				manager.getCcrjReturnCodesGenerationSecretKey(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetCcrjReturnCodesGenerationPublicKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccrjReturnCodesKeys.getCcrjReturnCodesGenerationPublicKey(),
				manager.getCcrjReturnCodesGenerationPublicKey(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetCcrjReturnCodesGenerationPublicKeySignature() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertArrayEquals(ccrjReturnCodesKeys.getCcrjReturnCodesGenerationPublicKeySignature(),
				manager.getCcrjReturnCodesGenerationPublicKeySignature(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetElectionSigningCertificate() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(electionSigningKeys.certificate(), electionSigningKeysService.getElectionSigningCertificate(ELECTION_EVENT_ID));
	}

	@Test
	void testGetElectionSigningPrivateKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(electionSigningKeys.privateKey(), electionSigningKeysService.getElectionSigningPrivateKey(ELECTION_EVENT_ID));
	}

	@Test
	void testGetElectionSigningPublicKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(electionSigningKeys.publicKey(), electionSigningKeysService.getElectionSigningKeys(ELECTION_EVENT_ID).get().publicKey());
	}

	@Test
	void testGetCcmjElectionSecretKey() throws KeyManagementException {
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccmjElectionKeys.getCcmjElectionSecretKey(), manager.getCcmjElectionSecretKey(ELECTION_EVENT_ID));
	}

	@Test
	void testGetCcmjElectionPublicKey() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccmjElectionKeys.getCcmjElectionPublicKey(), manager.getCcmjElectionPublicKey(ELECTION_EVENT_ID));
	}

	@Test
	void testGetCcmjElectionPublicKeySignature() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertArrayEquals(ccmjElectionKeys.getCcmjElectionPublicKeySignature(), manager.getCcmjElectionPublicKeySignature(ELECTION_EVENT_ID));
	}

	@Test
	void testGetPlatformCACertificate() {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		X509Certificate platformCACertificate = nodeKeys.caCertificateChain()[nodeKeys.caCertificateChain().length - 1];
		Assertions.assertEquals(platformCACertificate, manager.getPlatformCACertificate());
	}

	@Test
	void testIsValidElectionSigningKeysStringDateDate() {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Date notBefore = new Date();
		Date notAfter = new Date(notBefore.getTime() + 1000);
		X509Certificate certificate = electionSigningKeys.certificate();
		when(certificate.getNotBefore()).thenReturn(notBefore);
		when(certificate.getNotAfter()).thenReturn(notAfter);

		Date validFrom = notBefore;
		Date validTo = notAfter;
		Assertions.assertTrue(electionSigningKeysService.isValidInPeriod(electionSigningKeys, validFrom, validTo));

		validFrom = new Date(notBefore.getTime() - 1);
		// validTo = notAfter;
		Assertions.assertFalse(electionSigningKeysService.isValidInPeriod(electionSigningKeys, validFrom, validTo));

		validFrom = notBefore;
		validTo = new Date(notAfter.getTime() + 1);
		Assertions.assertFalse(electionSigningKeysService.isValidInPeriod(electionSigningKeys, validFrom, validTo));
	}

	@Test
	void testCcmjElectionKeysCaching() throws KeyManagementException {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(ccmjElectionKeys.getCcmjElectionSecretKey(), manager.getCcmjElectionSecretKey(ELECTION_EVENT_ID));

		Assertions.assertEquals(ccmjElectionKeys, cache.getCcmjElectionKeys(ELECTION_EVENT_ID));

		Assertions.assertEquals(ccmjElectionKeys.getCcmjElectionSecretKey(), manager.getCcmjElectionSecretKey(ELECTION_EVENT_ID));

		verify(keysRepository, times(1)).loadCcmjElectionKeys(ELECTION_EVENT_ID);
	}

	@Test
	void testNodeCACertificate() {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(nodeKeys.caCertificate(), manager.nodeCACertificate());
	}

	@Test
	void testNodeLogEncryptionPublicKey() {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(nodeKeys.logEncryptionPublicKey(), manager.nodeLogEncryptionPublicKey());
	}

	@Test
	void testNodeLogSigningPrivateKey() {
		manager.startup();
		manager.activateNodeKeys(nodeKeys);
		Assertions.assertEquals(nodeKeys.logSigningPrivateKey(), manager.nodeLogSigningPrivateKey());
	}

	@Test
	void testShutdown() {
		cache.shutdown();
		cache = mock(ch.post.it.evoting.controlcomponents.keymanagement.Cache.class);
		manager = new ch.post.it.evoting.controlcomponents.keymanagement.KeysManager(asymmetricService, storesService, generator, keysRepository, cache, "nodeId");
		manager.startup();
		manager.shutdown();
		verify(cache).shutdown();
	}

	@Test
	void testStartup() {
		cache.shutdown();
		cache = mock(Cache.class);
		manager = new KeysManager(asymmetricService, storesService, generator, keysRepository, cache, "nodeId");
		manager.startup();
		verify(cache).startup();
	}

	private static class KeyStoreDouble extends KeyStore {
		public KeyStoreDouble(KeyStoreSpi keyStoreSpi) {
			super(keyStoreSpi, null, "PkCSS12");
		}
	}
}
