/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process.keystoresgeneration;

import static ch.post.it.evoting.directtrusttool.backend.process.session.SessionIdValidator.validateSessionId;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.directtrusttool.backend.process.ComponentStorageRepository;
import ch.post.it.evoting.directtrusttool.backend.process.PemConverterService;
import ch.post.it.evoting.directtrusttool.backend.process.session.Phase;
import ch.post.it.evoting.directtrusttool.backend.process.session.SessionService;

@Service
public class KeystoresGenerationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeystoresGenerationService.class);
	private final ComponentStorageRepository componentStorageRepository;
	private final SessionService sessionService;
	private final PemConverterService pemConverterService;

	public KeystoresGenerationService(
			final ComponentStorageRepository componentStorageRepository,
			final SessionService sessionService,
			final PemConverterService pemConverterService) {
		this.componentStorageRepository = componentStorageRepository;
		this.sessionService = sessionService;
		this.pemConverterService = pemConverterService;
	}

	public void generateKeystores(final String sessionId, final KeystorePropertiesDto properties) {
		validateSessionId(sessionId);
		checkNotNull(properties);
		checkState(sessionService.getSessionPhase(sessionId).equals(Phase.KEYSTORES_GENERATION));

		componentStorageRepository.createNewStorage(sessionId, properties.wantedComponents());

		LOGGER.info("Storage created successfully. [sessionId: {}]", sessionId);

		final KeystoreCreator keystoreCreator = new KeystoreCreator(properties.validUntil(),
				AuthorityInformation.builder()
						.setCommonName("") // the name will be overwritten with component name
						.setCountry(properties.country())
						.setState(properties.state())
						.setLocality(properties.locality())
						.setOrganisation(properties.organisation())
						.build());

		componentStorageRepository.putGlobalStorageKey(sessionId, "platform", properties.platform());
		componentStorageRepository.putGlobalStorageKey(sessionId, "seed", properties.organisation());

		componentStorageRepository.selectedComponents(sessionId).stream().parallel()
				.forEach(component -> {
					final KeystoreCreator.Output output = keystoreCreator.generateKeystore(component);
					componentStorageRepository.putCharArray(
							new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PASSWORD), output.password());
					componentStorageRepository.putBytes(
							new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.KEYSTORE),
							output.keyStore());
					Optional.ofNullable(output.publicKey())
							.ifPresent(bytes -> componentStorageRepository.putBytes(
									new ComponentStorageRepository.Key(sessionId, component, ComponentStorageRepository.Type.PUBLIC_KEY),
									new ImmutableByteArray(pemConverterService.toPem(bytes).getBytes(StandardCharsets.UTF_8))));
					LOGGER.info("component {} end saving", component);
				});

		LOGGER.info("Generated keystore successfully. [sessionId: {}]", sessionId);

		sessionService.setPhase(sessionId, Phase.PUBLIC_KEYS_SHARING);
	}
}
