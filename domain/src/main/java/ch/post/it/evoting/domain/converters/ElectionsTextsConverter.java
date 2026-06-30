/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class ElectionsTextsConverter implements AttributeConverter<ImmutableList<ElectionTexts>, byte[]> {

	private final JsonMapper jsonMapper;

	public ElectionsTextsConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final ImmutableList<ElectionTexts> electionsTexts) {
		checkNotNull(electionsTexts);

		return jsonMapper.writeValueAsBytes(electionsTexts);
	}

	@Override
	public ImmutableList<ElectionTexts> convertToEntityAttribute(final byte[] electionsTexts) {
		checkNotNull(electionsTexts);

		return jsonMapper.readValue(electionsTexts, new TypeReference<>() {});
	}

}
