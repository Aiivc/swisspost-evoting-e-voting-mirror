/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Optional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;

@Service
public class ConfigureVoterPortalService {
	private final ImageDetectionService imageDetectionService;
	private final VoterPortalConfigurationRepository voterPortalConfigurationRepository;
	private final DummyVoterPortalConfigPayloadFileRepository dummyVoterPortalConfigPayloadFileRepository;

	// We define a dummy election event ID to test the proper deployment of the voter portal without setting up an actual election event.
	public static final String DUMMY_ELECTION_EVENT_ID = "00000000000000000000000000000000";

	public ConfigureVoterPortalService(
			final ImageDetectionService imageDetectionService,
			final VoterPortalConfigurationRepository voterPortalConfigurationRepository,
			final DummyVoterPortalConfigPayloadFileRepository dummyVoterPortalConfigPayloadFileRepository) {
		this.imageDetectionService = imageDetectionService;
		this.voterPortalConfigurationRepository = voterPortalConfigurationRepository;
		this.dummyVoterPortalConfigPayloadFileRepository = dummyVoterPortalConfigPayloadFileRepository;
	}

	@Transactional
	@CacheEvict(value = "voterPortalConfiguration", key = "#electionEventId")
	public void saveVoterPortalConfiguration(final String electionEventId, final VoterPortalConfigPayload voterPortalConfigPayload) {
		validateUUID(electionEventId);
		checkNotNull(voterPortalConfigPayload);
		checkArgument(!DUMMY_ELECTION_EVENT_ID.equals(electionEventId), "The election event id must be different than %s", DUMMY_ELECTION_EVENT_ID);
		checkArgument(voterPortalConfigPayload.config() != null, "Config is required");
		checkArgument(imageDetectionService.isAnIcon(voterPortalConfigPayload.favicon()), "Favicon is not an icon. [electionEventId: %s]",
				electionEventId);
		checkArgument(imageDetectionService.isAnImage(voterPortalConfigPayload.logo()), "Logo is not an image. [electionEventId: %s]",
				electionEventId);

		final VoterPortalConfiguration voterPortalConfiguration = voterPortalConfigurationRepository.findById(electionEventId)
				.orElse(new VoterPortalConfiguration(electionEventId));

		voterPortalConfiguration.setConfig(voterPortalConfigPayload.config());
		voterPortalConfiguration.setFavicon(voterPortalConfigPayload.favicon());
		voterPortalConfiguration.setLogo(voterPortalConfigPayload.logo());

		voterPortalConfigurationRepository.save(voterPortalConfiguration);
	}

	@Cacheable(value = "voterPortalConfiguration")
	public Optional<VoterPortalConfigPayload> getVoterPortalConfiguration(final String electionEventId) {
		validateUUID(electionEventId);
		if (DUMMY_ELECTION_EVENT_ID.equals(electionEventId)) {
			return Optional.of(dummyVoterPortalConfigPayloadFileRepository.getDummyPayload());
		}
		return voterPortalConfigurationRepository.findById(electionEventId)
				.map(vpc -> new VoterPortalConfigPayload(vpc.getElectionEventId(), vpc.getConfig(), vpc.getFavicon(), vpc.getLogo()));
	}
}
