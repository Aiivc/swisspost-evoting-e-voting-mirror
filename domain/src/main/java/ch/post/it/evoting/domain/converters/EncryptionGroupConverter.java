/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class EncryptionGroupConverter implements AttributeConverter<GqGroup, byte[]> {

	private final JsonMapper jsonMapper;

	public EncryptionGroupConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final GqGroup encryptionGroup) {
		return jsonMapper.writeValueAsBytes(encryptionGroup);
	}

	@Override
	public GqGroup convertToEntityAttribute(final byte[] bytes) {
		// Use object mapper cache to avoid deserializing too many times the GqGroups.
		final JsonNode encryptionGroupNode = jsonMapper.readTree(bytes);

		return EncryptionGroupUtils.getEncryptionGroup(jsonMapper._deserializationContext(), encryptionGroupNode);
	}

}
