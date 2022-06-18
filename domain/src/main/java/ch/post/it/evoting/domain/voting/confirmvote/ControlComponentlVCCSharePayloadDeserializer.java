/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

public class ControlComponentlVCCSharePayloadDeserializer extends JsonDeserializer<ControlComponentlVCCSharePayload> {

	@Override
	public ControlComponentlVCCSharePayload deserialize(final JsonParser parser, final DeserializationContext context)
			throws IOException {
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

		final JsonNode node = mapper.readTree(parser);

		final boolean isVerified = node.get("isVerified").asBoolean();
		final String requestId = node.get("requestId").asText();
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = mapper.readValue(encryptionGroupNode.toString(), GqGroup.class);
		final ConfirmationKey confirmationKey = mapper.reader().withAttribute("group", encryptionGroup)
				.readValue(node.get("confirmationKey"), ConfirmationKey.class);

		if (isVerified) {
			final LongVoteCastReturnCodesShare share = mapper.reader().withAttribute("group", encryptionGroup)
					.readValue(node.get("longVoteCastReturnCodesShare"), LongVoteCastReturnCodesShare.class);

			final CryptoPrimitivesSignature signature = mapper.readValue(node.get("signature").toString(), CryptoPrimitivesSignature.class);

			final String electionEventId = mapper.readValue(node.get("electionEventId").toString(), String.class);
			final String verificationCardSetId = mapper.readValue(node.get("verificationCardSetId").toString(), String.class);
			final String verificationCardId = mapper.readValue(node.get("verificationCardId").toString(), String.class);
			final int nodeId = mapper.readValue(node.get("nodeId").toString(), Integer.class);

			return new ControlComponentlVCCSharePayload(electionEventId, verificationCardSetId,
					verificationCardId, nodeId, encryptionGroup, share, requestId, isVerified, confirmationKey, signature);
		} else {
			final CryptoPrimitivesSignature signature = mapper.readValue(node.get("signature").toString(), CryptoPrimitivesSignature.class);

			final String electionEventId = mapper.readValue(node.get("electionEventId").toString(), String.class);
			final String verificationCardSetId = mapper.readValue(node.get("verificationCardSetId").toString(), String.class);
			final String verificationCardId = mapper.readValue(node.get("verificationCardId").toString(), String.class);
			final int nodeId = mapper.readValue(node.get("nodeId").toString(), Integer.class);

			final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload = new ControlComponentlVCCSharePayload(encryptionGroup, electionEventId,
					verificationCardSetId, verificationCardId, nodeId, requestId, confirmationKey, isVerified);
			controlComponentlVCCSharePayload.setSignature(signature);
			return controlComponentlVCCSharePayload;
		}
	}
}
