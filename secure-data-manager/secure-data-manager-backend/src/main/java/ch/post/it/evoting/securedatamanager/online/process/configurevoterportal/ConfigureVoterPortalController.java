/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.configurevoterportal;

import static com.google.common.base.Preconditions.checkNotNull;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@RestController
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
@RequestMapping("/sdm-online/configure-voter-portal")
public class ConfigureVoterPortalController {

	private final ElectionEventService electionEventService;
	private final ConfigureVoterPortalService configureVoterPortalService;
	private final String voterPortalUrl;

	public ConfigureVoterPortalController(
			final ElectionEventService electionEventService,
			final ConfigureVoterPortalService configureVoterPortalService,
			@Value("${voter-portal.url}")
			final String voterPortalUrl
			) {
		this.electionEventService = electionEventService;
		this.configureVoterPortalService = configureVoterPortalService;
		this.voterPortalUrl = checkNotNull(voterPortalUrl);
	}

	@PostMapping
	public void configureVoterPortal(
			@RequestBody
			final VoterPortalConfigurationSdmPayload configureVoterPortalSdmPayload) {
		checkNotNull(configureVoterPortalSdmPayload);
		final String electionEventId = electionEventService.findElectionEventId();

		final VoterPortalConfigPayload voterPortalConfigPayload = new VoterPortalConfigPayload(electionEventId, configureVoterPortalSdmPayload.config(),
				configureVoterPortalSdmPayload.favicon(), configureVoterPortalSdmPayload.logo());

		configureVoterPortalService.setVoterPortalConfiguration(electionEventId, voterPortalConfigPayload);
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<VoterPortalConfigurationSdmPayload> getConfig() {
		final String electionEventId = electionEventService.findElectionEventId();
		final VoterPortalConfigPayload voterPortalConfiguration = configureVoterPortalService.getVoterPortalConfiguration(electionEventId);

		if (voterPortalConfiguration == null) {
			return ResponseEntity.notFound().build();
		} else {
			return ResponseEntity.ok(new VoterPortalConfigurationSdmPayload(voterPortalConfiguration.config(), voterPortalConfiguration.favicon(),
					voterPortalConfiguration.logo()));
		}
	}

	/**
	 * Returns the voter portal URL after upload of day 2.
	 */
	@GetMapping(value = "voter-portal-url", produces = "application/json")
	public URI getVoterPortalUrl() throws URISyntaxException {
		final String electionEventId = electionEventService.findElectionEventId();

		return new URI(voterPortalUrl + electionEventId);
	}
}
