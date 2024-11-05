/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;

public class ExtractedBallotBoxesPayloadDeserializer extends JsonDeserializer<ExtractedBallotBoxes> {

	private static final String GROUP_ATTRIBUTE = "group";

	@Override
	public ExtractedBallotBoxes deserialize(final JsonParser parser, final DeserializationContext deserializationContext)
			throws IOException {

		final ObjectMapper mapper = (ObjectMapper) parser.getCodec();

		final JsonNode node = mapper.readTree(parser);
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(mapper, encryptionGroupNode);

		final String electionEventId = node.get("electionEventId").asText();

		final ElGamalMultiRecipientPublicKey electionPublicKey = mapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("electionPublicKey").toString(), ElGamalMultiRecipientPublicKey.class);

		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey = mapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("choiceReturnCodesEncryptionPublicKey").toString(), ElGamalMultiRecipientPublicKey.class);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> choiceReturnCodesEncryptionPublicKeys = mapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("choiceReturnCodesEncryptionPublicKeys").traverse(), new TypeReference<>() {});

		final ImmutableList<ExtractedVerificationCardSet> verificationCardSets = mapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("verificationCardSets").traverse(), new TypeReference<>() {});

		return new ExtractedBallotBoxes(encryptionGroup, electionEventId, electionPublicKey, choiceReturnCodesEncryptionPublicKey,
				choiceReturnCodesEncryptionPublicKeys, verificationCardSets);
	}
}
