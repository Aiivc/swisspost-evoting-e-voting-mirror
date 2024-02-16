/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.directtrusttool.backend.model.ComponentStorageRepository;
import ch.post.it.evoting.directtrusttool.backend.web.dto.KeyStoreProperties;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@Service
public class KeyStoreService {
	private static final String KEYSTORE_PREFIX = "signing_keystore_";
	private static final String KEYSTORE_SUFFIX = ".p12";
	private static final String PASSWORD_PREFIX = "signing_pw_";
	private static final String PASSWORD_SUFFIX = ".txt";
	private final ComponentStorageRepository componentStorageRepository;
	private final SessionService sessionService;

	public KeyStoreService(final ComponentStorageRepository componentStorageRepository, final SessionService sessionService) {
		this.componentStorageRepository = componentStorageRepository;
		this.sessionService = sessionService;
	}

	public void generateKeyStores(final String sessionId, final KeyStoreProperties properties) {
		validateUUID(sessionId);
		checkNotNull(properties);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.GENERATE_KEYSTORE));

		componentStorageRepository.createNewStorage(sessionId, properties.wantedComponents());

		final KeystoreCreator keystoreCreator = new KeystoreCreator(properties.validUntil(),
				AuthorityInformation.builder()
						.setCommonName(properties.commonName())
						.setCountry(properties.country())
						.setState(properties.state())
						.setLocality(properties.locality())
						.setOrganisation(properties.organisation())
						.build());

		componentStorageRepository.selectedComponents(sessionId).forEach(component -> {
			final KeystoreCreator.Output output = keystoreCreator.generateKeyStore(component);
			componentStorageRepository.putString(
					new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PASSWORD_FILE), output.password());
			componentStorageRepository.putBytes(new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE),
					output.keyStore());
			Optional.ofNullable(output.publicKey())
					.ifPresent(bytes -> componentStorageRepository.putBytes(
							new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PUBLIC_KEY), bytes));
		});

		sessionService.setPhase(sessionId, Phase.SHARING_PUBLIC_KEYS);
	}

	public byte[] downloadKeyStores(final String sessionId) {
		validateUUID(sessionId);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.DOWNLOAD_KEYSTORE));

		final Map<String, byte[]> filesMap = componentStorageRepository.selectedComponents(sessionId).stream()
				.flatMap(component -> {
					final byte[] keystore = componentStorageRepository.getBytes(
									new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE))
							.orElseThrow();
					final byte[] password = componentStorageRepository.getBytes(
									new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PASSWORD_FILE))
							.orElseThrow();
					return Stream.of(
							Map.entry(KEYSTORE_PREFIX + component.get() + KEYSTORE_SUFFIX, keystore),
							Map.entry(PASSWORD_PREFIX + component.get() + PASSWORD_SUFFIX, password));
				})
				.collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
		return Zipper.zip(filesMap);
	}

	public Set<Alias> getKeystoreNames(final String sessionId) {
		return componentStorageRepository.selectedComponents(sessionId);
	}
}
