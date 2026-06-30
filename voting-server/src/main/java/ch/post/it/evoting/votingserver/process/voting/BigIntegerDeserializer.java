/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting;

import static ch.post.it.evoting.evotinglibraries.domain.ConversionUtils.base64ToBigInteger;

import java.math.BigInteger;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class BigIntegerDeserializer extends ValueDeserializer<BigInteger> {

	@Override
	public BigInteger deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = parser.readValueAsTree();
		final String value = node.asString();

		return base64ToBigInteger(value);
	}
}
