/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process.publickeyssharing;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.directtrusttool.backend.CertificateHashCalculator.calculateFingerprintForCertificate;
import static ch.post.it.evoting.directtrusttool.backend.process.ComponentStorageRepository.Type.PUBLIC_KEY;
import static ch.post.it.evoting.directtrusttool.backend.process.session.SessionIdValidator.validateSessionId;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.cert.Certificate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.directtrusttool.backend.process.ComponentStorageRepository;
import ch.post.it.evoting.directtrusttool.backend.process.ComponentStorageRepository.Key;
import ch.post.it.evoting.directtrusttool.backend.process.NameService;
import ch.post.it.evoting.directtrusttool.backend.process.PemConverterService;
import ch.post.it.evoting.directtrusttool.backend.process.Zipper;
import ch.post.it.evoting.directtrusttool.backend.process.session.Phase;
import ch.post.it.evoting.directtrusttool.backend.process.session.SessionService;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@Service
public class PublicKeysSharingService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PublicKeysSharingService.class);

	private final ComponentStorageRepository componentStorageRepository;
	private final SessionService sessionService;
	private final PemConverterService pemConverterService;
	private final NameService nameService;

	public PublicKeysSharingService(final ComponentStorageRepository componentStorageRepository, final SessionService sessionService,
			final PemConverterService pemConverterService, final NameService nameService) {
		this.componentStorageRepository = componentStorageRepository;
		this.sessionService = sessionService;
		this.pemConverterService = pemConverterService;
		this.nameService = nameService;
	}

	public ImmutableByteArray downloadPublicKeys(final String sessionId) {
		validateSessionId(sessionId);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.PUBLIC_KEYS_SHARING));

		final ImmutableMap<String, ImmutableByteArray> filesMap = componentStorageRepository.selectedComponents(sessionId).stream()
				.flatMap(component -> {
					final Key key = new Key(sessionId, component, PUBLIC_KEY);
					final String fileName = nameService.getFileName(sessionId, component, PUBLIC_KEY);
					return componentStorageRepository.getBytes(key).map(bytes -> ImmutableMap.entry(fileName, bytes)).stream();
				})
				.collect(toImmutableMap());

		LOGGER.info("Files created successfully. Ready to create zip and download public keys. [sessionId: {}]", sessionId);

		return Zipper.zip(filesMap);
	}

	public void importPublicKeys(final String sessionId, final ImmutableMap<String, String> componentKeysAsPem) {
		validateSessionId(sessionId);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.PUBLIC_KEYS_SHARING));
		checkNotNull(componentKeysAsPem);
		checkArgument(componentKeysAsPem.size() == Alias.values().length - 1);

		// Convert the PEM map to X509 map
		final ImmutableMap<Alias, Certificate> componentKeys = componentKeysAsPem.entrySet().stream()
				.collect(toImmutableMap(
						e -> nameService.getAliasFromFileName(e.key()),
						e -> pemConverterService.fromPem(e.value())));

		// Print received value for audit
		componentKeys.entrySet().stream()
				.sorted(Comparator.comparing(ImmutableMap.Entry::key))
				.forEach(entry -> LOGGER.info("Received public key. [component: {} fingerprint: {}]", entry.key(), calculateFingerprintForCertificate(entry.value())));

		// Import public keys into the keystores of the owned components
		final ImmutableSet<Alias> selectedComponents = componentStorageRepository.selectedComponents(sessionId);
		selectedComponents.forEach(component -> {
			final ImmutableByteArray keystore = componentStorageRepository.getBytes(
							new Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE))
					.orElseThrow(() -> new NoSuchElementException("Missing keystore."));
			final char[] password = componentStorageRepository.getCharArray(
							new Key(sessionId, component, ComponentStorageRepository.Type.PASSWORD))
					.orElseThrow(() -> new NoSuchElementException("Missing password for keystore."));

			final ImmutableByteArray updatedKeystore;
			try {
				updatedKeystore = KeystoreKeysImporter.importPublicKeys(keystore, password.clone(), component, componentKeys);
			} finally {
				Arrays.fill(password, '0');
			}

			componentStorageRepository.putBytes(new Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE),
					updatedKeystore);
		});

		// Import public keys into the keystores the foreign components
		Arrays.stream(Alias.values())
				.filter(component -> !selectedComponents.contains(component))
				.filter(Alias::hasPrivateKey)
				.forEach(component -> componentStorageRepository.putCharArray(new Key(sessionId, component, PUBLIC_KEY),
						pemConverterService.toPem(componentKeys.get(component)).toCharArray()));

		LOGGER.info("Imported public keys successfully. [sessionId: {}]", sessionId);

		sessionService.setPhase(sessionId, Phase.KEYSTORES_DOWNLOAD);
	}
}
