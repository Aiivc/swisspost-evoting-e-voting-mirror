/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class ImmutableListConverter implements AttributeConverter<ImmutableList<String>, byte[]> {

	private final JsonMapper jsonMapper;

	public ImmutableListConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final ImmutableList<String> list) {
		checkNotNull(list);

		return jsonMapper.writeValueAsBytes(list);
	}

	@Override
	public ImmutableList<String> convertToEntityAttribute(final byte[] bytes) {
		checkNotNull(bytes);

		return jsonMapper.readValue(bytes, new TypeReference<>() {});
	}

}
