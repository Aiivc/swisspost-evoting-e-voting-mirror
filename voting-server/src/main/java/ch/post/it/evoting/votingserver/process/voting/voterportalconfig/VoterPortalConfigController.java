/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.voterportalconfig;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.votingserver.process.ImageDetectionService;
import ch.post.it.evoting.votingserver.process.VoterPortalConfigurationService;

@RestController
@RequestMapping("api/v1/processor/voting/voterportalconfig")
public class VoterPortalConfigController {

	private final VoterPortalConfigurationService voterPortalConfigurationService;
	private final ImageDetectionService imageDetectionService;

	public VoterPortalConfigController(final VoterPortalConfigurationService voterPortalConfigurationService,
			final ImageDetectionService imageDetectionService) {
		this.voterPortalConfigurationService = voterPortalConfigurationService;
		this.imageDetectionService = imageDetectionService;
	}

	@GetMapping(value = "/electionevent/{electionEventId}/config", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> getConfig(
			@PathVariable
			final String electionEventId) {
		validateUUID(electionEventId);

		final ImmutableByteArray config = voterPortalConfigurationService.getConfig(electionEventId);
		if (config == null || config.isEmpty()) {
			return ResponseEntity.notFound().build();
		} else {
			return ResponseEntity.ok(new String(config.elements(), StandardCharsets.UTF_8));
		}
	}

	@GetMapping("/electionevent/{electionEventId}/favicon")
	public ResponseEntity<byte[]> getFavicon(
			@PathVariable
			final String electionEventId) {
		validateUUID(electionEventId);
		final ImmutableByteArray favicon = voterPortalConfigurationService.getFavicon(electionEventId);
		return getImageResponseEntity(favicon);
	}

	@GetMapping("/electionevent/{electionEventId}/logo")
	public ResponseEntity<byte[]> getLogo(
			@PathVariable
			final String electionEventId) {
		validateUUID(electionEventId);
		final ImmutableByteArray logo = voterPortalConfigurationService.getLogo(electionEventId);
		return getImageResponseEntity(logo);
	}

	private ResponseEntity<byte[]> getImageResponseEntity(final ImmutableByteArray image) {
		if (image == null || image.isEmpty()) {
			return ResponseEntity.notFound().build();
		} else {
			final Optional<MediaType> mediaType = imageDetectionService.determineMediaType(image);
			return ResponseEntity
					.ok()
					.contentType(mediaType.orElseThrow(() -> new IllegalArgumentException("The favicon or logo is not an image")))
					.body(image.elements());
		}
	}

}
