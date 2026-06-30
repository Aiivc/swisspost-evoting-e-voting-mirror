/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;

@Converter
public class VoterAuthenticationDataConverter implements AttributeConverter<SetupComponentVoterAuthenticationData, byte[]> {

	private final JsonMapper jsonMapper;

	public VoterAuthenticationDataConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final SetupComponentVoterAuthenticationData setupComponentVoterAuthenticationData) {
		checkNotNull(setupComponentVoterAuthenticationData);

		return jsonMapper.writeValueAsBytes(setupComponentVoterAuthenticationData);
	}

	@Override
	public SetupComponentVoterAuthenticationData convertToEntityAttribute(final byte[] bytes) {
		checkNotNull(bytes);

		return jsonMapper.readValue(bytes, SetupComponentVoterAuthenticationData.class);
	}
}
