/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.api.v1;

import static ch.post.it.evoting.directtrusttool.backend.api.v1.RouteConstants.BASE_PATH;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.directtrusttool.backend.process.configurefrontend.CertificateDefaultValueDto;
import ch.post.it.evoting.directtrusttool.backend.process.configurefrontend.FrontendConfigurationService;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@RestController
@RequestMapping(BASE_PATH + "/configuration")
public class FrontendConfigurationController {

    private final FrontendConfigurationService frontendConfigurationService;

	public FrontendConfigurationController(final FrontendConfigurationService frontendConfigurationService) {
		this.frontendConfigurationService = frontendConfigurationService;
	}

	@GetMapping(value = "available/components", produces = "application/json")
    public ImmutableSet<Alias> getAvailableComponents() {
        return frontendConfigurationService.getAvailableComponents();
    }

    @GetMapping(value = "available/states", produces = "application/json")
    public ImmutableSet<String> getAvailableStates() {
        return frontendConfigurationService.getAvailableStates();
    }

    @GetMapping(value = "default/certificate", produces = "application/json")
    public CertificateDefaultValueDto getCertificateDefaultValue() {
        return frontendConfigurationService.getCertificateDefaultValue();
    }
}
