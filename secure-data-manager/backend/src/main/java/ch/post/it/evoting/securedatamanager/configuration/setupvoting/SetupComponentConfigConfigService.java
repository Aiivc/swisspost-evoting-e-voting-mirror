/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;

@Service
@ConditionalOnProperty("role.isConfig")
public class SetupComponentConfigConfigService {

	private final SetupComponentConfigConfigFileRepository setupComponentConfigConfigFileRepository;

	public SetupComponentConfigConfigService(final SetupComponentConfigConfigFileRepository setupComponentConfigConfigFileRepository) {
		this.setupComponentConfigConfigFileRepository = setupComponentConfigConfigFileRepository;
	}

	/**
	 * Loads the setup component config for the given election event id and validates its signature.
	 * <p>
	 * The result of this method is cached.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the setup component config.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	@Cacheable("setupComponentConfigConfigs")
	public Configuration load(final String electionEventId) {
		validateUUID(electionEventId);

		return setupComponentConfigConfigFileRepository.load(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Could not find the requested setup component config file. [electionEventId: %s]", electionEventId)));
	}
}
