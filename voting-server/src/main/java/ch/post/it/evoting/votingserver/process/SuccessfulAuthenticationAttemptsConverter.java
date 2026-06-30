/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import tools.jackson.databind.json.JsonMapper;

@Converter
public class SuccessfulAuthenticationAttemptsConverter implements AttributeConverter<SuccessfulAuthenticationAttempts, byte[]> {

	private final JsonMapper jsonMapper;

	public SuccessfulAuthenticationAttemptsConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final SuccessfulAuthenticationAttempts successfulAuthenticationAttempts) {
		checkNotNull(successfulAuthenticationAttempts);

		return jsonMapper.writeValueAsBytes(successfulAuthenticationAttempts);
	}

	@Override
	public SuccessfulAuthenticationAttempts convertToEntityAttribute(final byte[] bytes) {
		checkNotNull(bytes);

		return jsonMapper.readValue(bytes, SuccessfulAuthenticationAttempts.class);
	}
}
