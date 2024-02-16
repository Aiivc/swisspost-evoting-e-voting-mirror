/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.web;

import static ch.post.it.evoting.directtrusttool.backend.RouteConstants.BASE_PATH;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartRequest;

import ch.post.it.evoting.directtrusttool.backend.process.PublicKeysService;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@RestController
@RequestMapping(BASE_PATH + "/public-keys")
public class PublicKeysController {

	private static final Logger LOGGER = LoggerFactory.getLogger(PublicKeysController.class);
	private final PublicKeysService publicKeysService;

	public PublicKeysController(final PublicKeysService publicKeysService) {
		this.publicKeysService = publicKeysService;
	}

	@GetMapping(value = "{sessionId}")
	public String downloadPublicKeys(
			@PathVariable
			final String sessionId) {
		return new String(Base64.getEncoder().encode(publicKeysService.downloadPublicKeys(sessionId)));
	}

	@PostMapping(value = "{sessionId}", consumes = "multipart/form-data")
	public void importPublicKeys(
			@PathVariable
			final String sessionId,
			final MultipartRequest multipartRequest) {

		final Map<Alias, byte[]> componentKeys = multipartRequest.getFileMap().entrySet().stream()
				.collect(Collectors.toUnmodifiableMap(kv -> Alias.valueOf(kv.getKey()), kv -> {
					try {
						return kv.getValue().getBytes();
					} catch (final IOException e) {
						throw new UncheckedIOException(e);
					}
				}));

		publicKeysService.importPublicKeys(sessionId, componentKeys);
	}
}
