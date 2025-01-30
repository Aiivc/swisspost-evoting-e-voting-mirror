/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process.keystoresgeneration;

import static ch.post.it.evoting.directtrusttool.backend.RouteConstants.BASE_PATH;
import static ch.post.it.evoting.directtrusttool.backend.process.session.SessionIdValidator.validateSessionId;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@RestController
@RequestMapping(BASE_PATH + "/key-store-generation")
public class KeystoresGenerationController {

	private final KeystoresGenerationService keystoresGenerationService;
	private final PropertiesService propertiesService;

	public KeystoresGenerationController(final KeystoresGenerationService keystoresGenerationService, final PropertiesService propertiesService) {
		this.keystoresGenerationService = keystoresGenerationService;
		this.propertiesService = propertiesService;
	}

	@PostMapping(value = "{sessionId}", consumes = "application/json")
	public void generateKeystores(
			@PathVariable
			final String sessionId,
			@RequestBody
			final KeystorePropertiesDto properties) {
		validateSessionId(sessionId);
		checkNotNull(properties);
		keystoresGenerationService.generateKeystores(sessionId, properties);
	}

	@GetMapping(value = "available/components", produces = "application/json")
	public ImmutableSet<Alias> getAvailableComponents() {
		return propertiesService.getAvailableComponents();
	}

	@GetMapping(value = "available/states", produces = "application/json")
	public ImmutableSet<String> getAvailableStates() {
		return propertiesService.getAvailableStates();
	}

	@GetMapping(value = "default/certificate", produces = "application/json")
	public CertificateDefaultValueDto getCertificateDefaultValue() {
		return propertiesService.getCertificateDefaultValue();
	}
}
