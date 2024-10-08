/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process.keystoresgeneration;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet.toImmutableSet;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@Service
public class PropertiesService {
	private final String defaultCountry;
	private final State defaultState;
	private final String defaultLocality;
	private final String defaultOrganization;
	private final ImmutableSet<Alias> availableComponents;
	private final ImmutableSet<String> availableStates;

	public PropertiesService(
			@Value("${app.certificate.country:}")
			final String defaultCountry,
			@Value("${app.certificate.state:AARGAU}")
			final String defaultState,
			@Value("${app.certificate.locality:}")
			final String defaultLocality,
			@Value("${app.certificate.organization:}")
			final String defaultOrganization,
			@Value("${app.component.available:#{null}}")
			final List<String> availableComponents) {

		this.defaultCountry = defaultCountry;
		this.defaultState = State.valueOf(defaultState);
		this.defaultLocality = defaultLocality;
		this.defaultOrganization = defaultOrganization;

		if (availableComponents == null || availableComponents.isEmpty()) {
			this.availableComponents = ImmutableSet.of(Alias.values());
		} else {
			this.availableComponents = availableComponents.stream()
					.map(Alias::getByComponentName)
					.collect(toImmutableSet());
		}

		this.availableStates = State.getLabels();
	}

	public ImmutableSet<Alias> getAvailableComponents() {
		return availableComponents;
	}

	public ImmutableSet<String> getAvailableStates() {
		return availableStates;
	}

	public CertificateDefaultValueDto getCertificateDefaultValue() {
		return new CertificateDefaultValueDto(
				defaultCountry,
				defaultState.getLabel(),
				defaultLocality,
				defaultOrganization
		);
	}
}
