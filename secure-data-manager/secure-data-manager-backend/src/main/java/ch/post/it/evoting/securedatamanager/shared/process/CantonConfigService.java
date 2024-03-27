/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_MISSING_MESSAGE;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;

@Service
public class CantonConfigService {

	private final CantonConfigFileRepository cantonConfigFileRepository;

	public CantonConfigService(final CantonConfigFileRepository cantonConfigFileRepository) {
		this.cantonConfigFileRepository = cantonConfigFileRepository;
	}

	/**
	 * Loads the canton config for the given election event id.
	 * <p>
	 * The result of this method is stored in a synchronized cache.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the canton config.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	@Cacheable(value = "cantonConfigs", sync = true)
	public Configuration load(final String electionEventId) {
		validateUUID(electionEventId);

		return cantonConfigFileRepository.load(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format(CONFIG_FILE_MISSING_MESSAGE + "[electionEventId: %s]", electionEventId)));
	}
}
