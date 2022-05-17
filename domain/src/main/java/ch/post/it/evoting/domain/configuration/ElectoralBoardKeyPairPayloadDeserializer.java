/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

public class ElectoralBoardKeyPairPayloadDeserializer extends JsonDeserializer<ElectoralBoardKeyPairPayload> {

	@Override
	public ElectoralBoardKeyPairPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext)
			throws IOException {

		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final JsonNode node = mapper.readTree(parser);

		final GqGroup encryptionGroup = mapper.readValue(node.get("encryptionGroup").toString(), GqGroup.class);
		final String electionEventId = mapper.readValue(node.get("electionEventId").toString(), String.class);
		final ElGamalMultiRecipientKeyPair electoralBoardKeyPair = mapper.reader().withAttribute("group", encryptionGroup)
				.readValue(node.get("electoralBoardKeyPair"), ElGamalMultiRecipientKeyPair.class);
		final CryptoPrimitivesPayloadSignature signature = mapper.readValue(node.get("signature").toString(), CryptoPrimitivesPayloadSignature.class);

		return new ElectoralBoardKeyPairPayload(encryptionGroup, electionEventId, electoralBoardKeyPair, signature);
	}
}
