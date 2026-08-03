/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class PresentationGroupsConverter implements AttributeConverter<ImmutableList<PresentationGroup>, byte[]> {

	private final JsonMapper jsonMapper;

	public PresentationGroupsConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final ImmutableList<PresentationGroup> presentationGroup) {
		checkNotNull(presentationGroup);

		return jsonMapper.writeValueAsBytes(presentationGroup);
	}

	@Override
	public ImmutableList<PresentationGroup> convertToEntityAttribute(final byte[] presentationGroup) {
		checkNotNull(presentationGroup);

		return jsonMapper.readValue(presentationGroup, new TypeReference<>() {});
	}

}
