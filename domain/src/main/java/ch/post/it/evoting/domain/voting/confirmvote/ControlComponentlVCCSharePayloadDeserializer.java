/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.CONTROL_COMPONENT_LVCC_SHARE_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentlVCCSharePayloadDeserializer extends ValueDeserializer<ControlComponentlVCCSharePayload> {

	@Override
	public ControlComponentlVCCSharePayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {
		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_LVCC_SHARE_PAYLOAD_SCHEMA);

		final String electionEventId = node.get("electionEventId").asString();
		final String verificationCardSetId = node.get("verificationCardSetId").asString();
		final String verificationCardId = node.get("verificationCardId").asString();
		final int nodeId = node.get("nodeId").asInt();

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(deserializationContext, encryptionGroupNode);

		final ConfirmationKey confirmationKey = deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("confirmationKey"), ConfirmationKey.class);

		final boolean hasSignature = node.get("signature") != null;

		final CryptoPrimitivesSignature signature = hasSignature ?
				deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class) : null;

		final boolean isVerified = node.get("isVerified").asBoolean();
		final LongVoteCastReturnCodeShare share = isVerified ?
				deserializationContext.setAttribute("group", encryptionGroup)
						.readTreeAsValue(node.get("longVoteCastReturnCodeShare"), LongVoteCastReturnCodeShare.class) :
				null;

		if (hasSignature) {
			return new ControlComponentlVCCSharePayload(electionEventId, verificationCardSetId,
					verificationCardId, nodeId, encryptionGroup, share, confirmationKey, isVerified, signature);
		} else {
			return new ControlComponentlVCCSharePayload(electionEventId, verificationCardSetId,
					verificationCardId, nodeId, encryptionGroup, share, confirmationKey, isVerified);
		}
	}
}
