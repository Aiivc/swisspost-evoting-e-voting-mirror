/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.web.dto;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.time.LocalDate;
import java.util.Set;

import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public record KeyStoreProperties(LocalDate validUntil, String commonName, String country, String state, String locality,
								 String organisation, Set<Alias> wantedComponents) {

	public KeyStoreProperties {
		checkNotNull(validUntil);
		checkNotNull(commonName);
		checkNotNull(country);
		checkNotNull(state);
		checkNotNull(locality);
		checkNotNull(organisation);
		checkNotNull(wantedComponents);
		checkState(!commonName.isBlank());
		checkState(!country.isBlank());
		checkState(!state.isBlank());
		checkState(!locality.isBlank());
		checkState(!organisation.isBlank());
		checkState(!wantedComponents.isEmpty());
	}
}
