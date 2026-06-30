/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messaging;

import org.springframework.stereotype.Service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;

@Service
public class Serializer {

	private final JsonMapper jsonMapper;

	public Serializer(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public <T> T deserialize(final ImmutableByteArray bytes, final Class<T> clazz) {
		return jsonMapper.readValue(bytes.elements(), clazz);
	}

	public <T> T deserialize(final ImmutableByteArray bytes, final TypeReference<T> typeRef) {
		return jsonMapper.readValue(bytes.elements(), typeRef);
	}

	public <T> ImmutableByteArray serialize(final T payload) {
		return new ImmutableByteArray(jsonMapper.writeValueAsBytes(payload));
	}
}
