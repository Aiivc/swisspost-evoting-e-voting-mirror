/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_MISSING_MESSAGE;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;

@Service
public class EvotingConfigService {

	private final ElectionEventService electionEventService;
	private final EvotingConfigFileRepository evotingConfigFileRepository;

	public EvotingConfigService(
			final ElectionEventService electionEventService,
			final EvotingConfigFileRepository evotingConfigFileRepository) {
		this.electionEventService = electionEventService;
		this.evotingConfigFileRepository = evotingConfigFileRepository;
	}

	public void copy(final Path from, final Path to) {
		checkNotNull(from);
		checkNotNull(to);

		if (!Files.exists(from)) {
			throw new IllegalArgumentException(CONFIG_FILE_MISSING_MESSAGE);
		}

		evotingConfigFileRepository.copy(from, to);
	}

	/**
	 * Loads the evoting-config.
	 * <p>
	 * The result of this method is stored in a synchronized cache.
	 *
	 * @return the evoting-config.
	 */
	@Cacheable(value = "evotingConfig", sync = true)
	public Configuration load() {
		final String electionEventId = electionEventService.findElectionEventId();

		return evotingConfigFileRepository.load()
				.orElseThrow(() -> new IllegalStateException(String.format(CONFIG_FILE_MISSING_MESSAGE + "[electionEventId: %s]", electionEventId)));
	}

	public boolean isSignatureValid(final Path configurationPath) {
		return evotingConfigFileRepository.isSignatureValid(configurationPath);
	}
}
