/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.directtrusttool.backend.model.ComponentStorageRepository;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@Service
public class PublicKeysService {

	private final ComponentStorageRepository componentStorageRepository;
	private final SessionService sessionService;

	public PublicKeysService(final ComponentStorageRepository componentStorageRepository, final SessionService sessionService) {
		this.componentStorageRepository = componentStorageRepository;
		this.sessionService = sessionService;

	}

	public byte[] downloadPublicKeys(final String sessionId) {
		validateUUID(sessionId);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.SHARING_PUBLIC_KEYS));

		final Map<String, byte[]> filesMap = componentStorageRepository.selectedComponents(sessionId).stream()
				.flatMap(component -> {
					final ComponentStorageRepository.Key key = new ComponentStorageRepository.Key(sessionId, component,
							ComponentStorageRepository.Type.PUBLIC_KEY);
					return componentStorageRepository.getBytes(key).map(bytes -> Map.entry(component.name(), bytes)).stream();
				})
				.collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

		return Zipper.zip(filesMap);
	}

	public void importPublicKeys(final String sessionId, final Map<Alias, byte[]> componentKeys) {
		validateUUID(sessionId);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.SHARING_PUBLIC_KEYS));
		checkArgument(componentKeys.size() == Alias.values().length - 1);

		componentStorageRepository.selectedComponents(sessionId).forEach(component -> {
			final Optional<byte[]> keystore = componentStorageRepository.getBytes(
					new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE));
			final Optional<String> password = componentStorageRepository.getString(
					new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PASSWORD_FILE));

			final byte[] updatedKeystore = KeystoreKeyImporter.importPublicKeys(
					keystore.orElseThrow(() -> new NoSuchElementException("Missing keystore " + keystore)),
					password.orElseThrow(() -> new NoSuchElementException("Missing password for keystore " + keystore)),
					componentKeys);

			componentStorageRepository.putBytes(new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE),
					updatedKeystore);
		});

		componentStorageRepository.selectedComponents(sessionId)
				.forEach(component -> componentStorageRepository.remove(
						new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PUBLIC_KEY)));

		sessionService.setPhase(sessionId, Phase.DOWNLOAD_KEYSTORE);
	}
}
