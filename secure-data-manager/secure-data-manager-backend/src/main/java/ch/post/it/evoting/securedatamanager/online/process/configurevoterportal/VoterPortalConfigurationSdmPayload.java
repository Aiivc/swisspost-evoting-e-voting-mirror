/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.configurevoterportal;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;

@JsonPropertyOrder({ "config", "favicon", "logo" })
public record VoterPortalConfigurationSdmPayload(ImmutableByteArray config, ImmutableByteArray favicon, ImmutableByteArray logo) {
}
