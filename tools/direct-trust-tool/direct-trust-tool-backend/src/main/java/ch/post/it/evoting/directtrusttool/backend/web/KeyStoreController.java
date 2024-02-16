/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.web;

import static ch.post.it.evoting.directtrusttool.backend.RouteConstants.BASE_PATH;

import java.util.Base64;
import java.util.Set;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.directtrusttool.backend.process.KeyStoreService;
import ch.post.it.evoting.directtrusttool.backend.web.dto.KeyStoreProperties;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@RestController
@RequestMapping(BASE_PATH + "/key-store")
public class KeyStoreController {

	private final KeyStoreService keyStoreService;

	public KeyStoreController(final KeyStoreService keyStoreService) {
		this.keyStoreService = keyStoreService;
	}

	@PostMapping(value = "{sessionId}", consumes = "application/json", produces = "application/json")
	public void generateKeyStores(
			@PathVariable
			final String sessionId,
			@RequestBody
			final KeyStoreProperties properties) {
		keyStoreService.generateKeyStores(sessionId, properties);
	}

	@GetMapping(value = "{sessionId}", produces = "application/json")
	public String downloadKeyStores(
			@PathVariable
			final String sessionId) {
		return new String(Base64.getEncoder().encode(keyStoreService.downloadKeyStores(sessionId)));
	}

	@GetMapping(value = "{sessionId}/names", produces = "application/json")
	public Set<Alias> getPresentKeystoreName(
			@PathVariable
			final String sessionId) {
		return keyStoreService.getKeystoreNames(sessionId);
	}
}
