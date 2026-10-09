/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting;

import static ch.post.it.evoting.evotinglibraries.domain.ConversionUtils.bigIntegerToBase64;

import java.math.BigInteger;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

class BigIntegerSerializer extends ValueSerializer<BigInteger> {

	@Override
	public void serialize(final BigInteger bigInteger, final JsonGenerator jsonGenerator, final SerializationContext ctxt) {
		jsonGenerator.writeString(bigIntegerToBase64(bigInteger));
	}
}
