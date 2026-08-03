/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;

@Converter
public class EncryptionGroupConverter implements AttributeConverter<GqGroup, byte[]> {

	private final JsonMapper jsonMapper;

	public EncryptionGroupConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	@SuppressWarnings("java:S1168")
	public byte[] convertToDatabaseColumn(final GqGroup encryptionGroup) {
		if (encryptionGroup == null) {
			return null;
		}

		return jsonMapper.writeValueAsBytes(encryptionGroup);
	}

	@Override
	public GqGroup convertToEntityAttribute(final byte[] bytes) {
		if (bytes == null) {
			return null;
		}

		// Use object mapper cache to avoid deserializing too many times the GqGroups.
		final JsonNode encryptionGroupNode = jsonMapper.readTree(bytes);

		return GqGroupCache.getInstance().getGqGroupFromContext(jsonMapper._deserializationContext(), encryptionGroupNode);
	}

}
