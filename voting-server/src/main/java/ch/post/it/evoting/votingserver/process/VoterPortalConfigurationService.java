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

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;

@Service
public class VoterPortalConfigurationService {
	private final VoterPortalConfigurationRepository voterPortalConfigurationRepository;
	private final ImageDetectionService imageDetectionService;

	public VoterPortalConfigurationService(
			final VoterPortalConfigurationRepository voterPortalConfigurationRepository,
			final ImageDetectionService imageDetectionService) {
		this.voterPortalConfigurationRepository = voterPortalConfigurationRepository;
		this.imageDetectionService = imageDetectionService;
	}

	@Transactional
	@CacheEvict(cacheNames = { "voterPortalConfiguration.logo", "voterPortalConfiguration.favicon",
			"voterPortalConfiguration.config" }, key = "#electionEventId")
	public void saveVoterPortalConfiguration(final String electionEventId, final VoterPortalConfigPayload voterPortalConfigPayload) {
		validateUUID(electionEventId);
		checkNotNull(voterPortalConfigPayload);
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

	public Optional<VoterPortalConfigPayload> getVoterPortalConfiguration(final String electionEventId) {
		validateUUID(electionEventId);
		return voterPortalConfigurationRepository.findById(electionEventId)
				.map(vpc -> new VoterPortalConfigPayload(vpc.getElectionEventId(), vpc.getConfig(), vpc.getFavicon(), vpc.getLogo()));
	}

	@Cacheable("voterPortalConfiguration.logo")
	public ImmutableByteArray getLogo(final String electionEventId) {
		validateUUID(electionEventId);

		return voterPortalConfigurationRepository.findById(electionEventId).map(VoterPortalConfiguration::getLogo).orElse(null);
	}

	@Cacheable("voterPortalConfiguration.favicon")
	public ImmutableByteArray getFavicon(final String electionEventId) {
		validateUUID(electionEventId);

		return voterPortalConfigurationRepository.findById(electionEventId).map(VoterPortalConfiguration::getFavicon).orElse(null);
	}

	@Cacheable("voterPortalConfiguration.config")
	public ImmutableByteArray getConfig(final String electionEventId) {
		validateUUID(electionEventId);

		return voterPortalConfigurationRepository.findById(electionEventId).map(VoterPortalConfiguration::getConfig).orElse(null);
	}
}
