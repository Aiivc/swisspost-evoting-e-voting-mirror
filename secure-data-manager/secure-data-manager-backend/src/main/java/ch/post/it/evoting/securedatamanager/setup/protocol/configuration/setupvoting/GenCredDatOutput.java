/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

/**
 * Regroups the output needed by the GenCredDat algorithm.
 *
 * <ul>
 *     <li>VCks, the vector of verification card keystores. Not null.</li>
 * </ul>
 */
public record GenCredDatOutput(ImmutableList<String> verificationCardKeystores) {

	public GenCredDatOutput {
		checkNotNull(verificationCardKeystores);
		checkArgument(!verificationCardKeystores.isEmpty(), "The vector of verification card keystores must not be empty.");
	}
}
