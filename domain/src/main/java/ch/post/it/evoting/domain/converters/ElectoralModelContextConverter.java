/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;

@Converter
public class ElectoralModelContextConverter implements AttributeConverter<ElectoralModelContext, byte[]> {

	private final JsonMapper jsonMapper;

	public ElectoralModelContextConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final ElectoralModelContext electoralModelContext) {
		checkNotNull(electoralModelContext);

		return jsonMapper.writeValueAsBytes(electoralModelContext);
	}

	@Override
	public ElectoralModelContext convertToEntityAttribute(final byte[] electoralModelContext) {
		checkNotNull(electoralModelContext);

		return jsonMapper.readValue(electoralModelContext, new TypeReference<>() {});
	}

}
