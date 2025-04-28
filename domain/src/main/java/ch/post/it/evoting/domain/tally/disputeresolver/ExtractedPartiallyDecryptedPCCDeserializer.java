/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;

import java.io.IOException;
import java.util.Arrays;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;

public class ExtractedPartiallyDecryptedPCCDeserializer extends JsonDeserializer<ExtractedPartiallyDecryptedPCC> {

	private static final String GROUP_ATTRIBUTE = "group";

	@Override
	public ExtractedPartiallyDecryptedPCC deserialize(final JsonParser parser, final DeserializationContext deserializationContext)
			throws IOException {

		final GqGroup gqGroup = (GqGroup) deserializationContext.getAttribute(GROUP_ATTRIBUTE);
		final ObjectMapper mapper = (ObjectMapper) parser.getCodec();

		final JsonNode node = mapper.readTree(parser);

		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> exponentiatedGammas = Arrays.stream(mapper.reader()
						.withAttribute(GROUP_ATTRIBUTE, gqGroup)
						.readValue(node.get("exponentiatedGammas").traverse(), GqElement[][].class))
				.map(exponentiatedGamma -> Arrays.stream(exponentiatedGamma).collect(toGroupVector()))
				.collect(toGroupVector());

		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> exponentiationProofs = Arrays.stream(mapper.reader()
						.withAttribute(GROUP_ATTRIBUTE, gqGroup)
						.readValue(node.get("exponentiationProofs").traverse(), ExponentiationProof[][].class))
				.map(exponentiationProof -> Arrays.stream(exponentiationProof).collect(toGroupVector()))
				.collect(toGroupVector());

		return new ExtractedPartiallyDecryptedPCC(exponentiatedGammas, exponentiationProofs);
	}
}
