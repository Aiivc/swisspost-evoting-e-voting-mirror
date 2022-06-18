/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@JsonPropertyOrder({ "electionEventId", "encryptionParameters" })
public record ControlComponentKeyGenerationRequestPayload(@JsonProperty String electionEventId, @JsonProperty GqGroup encryptionParameters) {

	@JsonCreator
	public ControlComponentKeyGenerationRequestPayload(
			@JsonProperty("electionEventId")
			final String electionEventId,
			@JsonProperty("encryptionParameters")
			final GqGroup encryptionParameters) {

		this.electionEventId = validateUUID(electionEventId);
		this.encryptionParameters = checkNotNull(encryptionParameters);
	}
}
