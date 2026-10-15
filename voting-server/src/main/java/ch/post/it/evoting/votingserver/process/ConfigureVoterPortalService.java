/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.votingserver.process.Constants.DUMMY_ELECTION_EVENT_ID;

import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;
import ch.post.it.evoting.domain.voting.JsonSchemaConstants;
import ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation;

@Service
@EnableConfigurationProperties(VoterPortalConfigurationProperties.class)
public class ConfigureVoterPortalService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigureVoterPortalService.class);
	private static final String ALREADY_CONFIGURED_TEMPLATE = "The election event is already configured and its voter portal configuration can no longer be changed. [electionEventId: %s]";

	private final ImageDetectionService imageDetectionService;
	private final VoterPortalConfigurationRepository voterPortalConfigurationRepository;
	private final DummyVoterPortalConfigurationFileRepository dummyVoterPortalConfigPayloadFileRepository;
	private final ElectionEventStateService electionEventStateService;
	private final JsonMapper mapper;
	private final boolean modificationAllowed;

	public ConfigureVoterPortalService(
			final ImageDetectionService imageDetectionService,
			final VoterPortalConfigurationRepository voterPortalConfigurationRepository,
			final DummyVoterPortalConfigurationFileRepository dummyVoterPortalConfigPayloadFileRepository,
			final ElectionEventStateService electionEventStateService,
			final JsonMapper mapper,
			final VoterPortalConfigurationProperties voterPortalConfigurationProperties) {
		this.imageDetectionService = imageDetectionService;
		this.voterPortalConfigurationRepository = voterPortalConfigurationRepository;
		this.dummyVoterPortalConfigPayloadFileRepository = dummyVoterPortalConfigPayloadFileRepository;
		this.electionEventStateService = electionEventStateService;
		this.mapper = mapper;
		this.modificationAllowed = voterPortalConfigurationProperties.modificationAllowed();
	}

	@Transactional
	public void saveVoterPortalConfiguration(final String electionEventId, final VoterPortalConfigPayload voterPortalConfigPayload) {
		validateUUID(electionEventId);
		checkNotNull(voterPortalConfigPayload);
		checkArgument(!DUMMY_ELECTION_EVENT_ID.equals(electionEventId), "The election event id must be different than %s", DUMMY_ELECTION_EVENT_ID);

		final boolean alreadyConfigured = electionEventStateService.isConfigured(electionEventId);
		if (alreadyConfigured) {
			if (isIdenticalToStoredConfiguration(electionEventId, voterPortalConfigPayload)) {
				LOGGER.info("Voter portal configuration already stored and identical to the submitted one, nothing to do. [electionEventId: {}]",
						electionEventId);
				return;
			}

			checkModificationAllowed(electionEventId);
		} else {
			electionEventStateService.checkInSetupPhase(electionEventId);
		}

		validatePayload(voterPortalConfigPayload, electionEventId);

		LOGGER.debug("Saving voter portal configuration for election event. [electionEventId: {}]", electionEventId);

		final VoterPortalConfiguration voterPortalConfiguration = voterPortalConfigurationRepository.findById(electionEventId)
				.orElse(new VoterPortalConfiguration(electionEventId));

		voterPortalConfiguration.setConfig(voterPortalConfigPayload.config());
		voterPortalConfiguration.setFavicon(voterPortalConfigPayload.favicon());
		voterPortalConfiguration.setLogo(voterPortalConfigPayload.logo());

		voterPortalConfigurationRepository.save(voterPortalConfiguration);

		if (!alreadyConfigured) {
			electionEventStateService.updateElectionEventState(electionEventId, ElectionEventState.CONFIGURED);
		}

		LOGGER.info("Voter portal configuration saved for election event. [electionEventId: {}]", electionEventId);
	}

	public boolean isUploadAllowed(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventState state = electionEventStateService.getElectionEventState(electionEventId);

		return ElectionEventState.INITIAL.equals(state) || (ElectionEventState.CONFIGURED.equals(state) && modificationAllowed);
	}

	public Optional<VoterPortalConfiguration> getVoterPortalConfiguration(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Getting voter portal configuration for election event. [electionEventId: {}]", electionEventId);

		if (DUMMY_ELECTION_EVENT_ID.equals(electionEventId)) {
			LOGGER.info("Returning dummy voter portal configuration for election event. [electionEventId: {}]", electionEventId);
			return Optional.of(dummyVoterPortalConfigPayloadFileRepository.getDummyVoterPortalConfiguration());
		}

		LOGGER.info("Returning voter portal configuration for election event. [electionEventId: {}]", electionEventId);
		return voterPortalConfigurationRepository.findById(electionEventId);
	}

	private boolean isIdenticalToStoredConfiguration(final String electionEventId, final VoterPortalConfigPayload voterPortalConfigPayload) {
		return voterPortalConfigurationRepository.findById(electionEventId)
				.map(storedConfiguration -> Objects.equals(storedConfiguration.getConfig(), voterPortalConfigPayload.config())
						&& Objects.equals(storedConfiguration.getFavicon(), voterPortalConfigPayload.favicon())
						&& Objects.equals(storedConfiguration.getLogo(), voterPortalConfigPayload.logo()))
				.orElse(false);
	}

	private void checkModificationAllowed(final String electionEventId) {
		if (!modificationAllowed) {
			throw new ElectionEventAlreadyConfiguredException(String.format(ALREADY_CONFIGURED_TEMPLATE, electionEventId));
		}

		LOGGER.warn("Replacing the voter portal configuration of an already configured election event, as the deployment allows its "
				+ "modification. [electionEventId: {}]", electionEventId);
	}

	private void validatePayload(final VoterPortalConfigPayload voterPortalConfigPayload, final String electionEventId) {
		checkArgument(voterPortalConfigPayload.config() != null, "Config is required. [electionEventId: %s]", electionEventId);
		checkArgument(imageDetectionService.isAnIcon(voterPortalConfigPayload.favicon()), "Favicon is not an icon. [electionEventId: %s]",
				electionEventId);
		checkArgument(imageDetectionService.isAnImage(voterPortalConfigPayload.logo()), "Logo is not an image. [electionEventId: %s]",
				electionEventId);
		final JsonNode jsonNode = mapper.readTree(voterPortalConfigPayload.config().elements());
		JsonSchemaValidation.validate(jsonNode, JsonSchemaConstants.VOTER_PORTAL_CONFIG_SCHEMA);
	}
}
