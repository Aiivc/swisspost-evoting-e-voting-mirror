/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.CONTROL_COMPONENT_HLVCC_SHARE_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ControlComponenthlVCCSharePayloadDeserializer extends ValueDeserializer<ControlComponenthlVCCSharePayload> {

	@Override
	public ControlComponenthlVCCSharePayload deserialize(final JsonParser parser, final DeserializationContext context) {
		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_HLVCC_SHARE_PAYLOAD_SCHEMA);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(context, encryptionGroupNode);

		final String hashLongVoteCastReturnCodeShare = node.get("hashLongVoteCastReturnCodeShare").asString();

		final ConfirmationKey confirmationKey = context.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("confirmationKey"), ConfirmationKey.class);

		final int confirmationAttemptId = node.get("confirmationAttemptId").asInt();

		final int nodeId = node.get("nodeId").asInt();

		final CryptoPrimitivesSignature signature = context.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ControlComponenthlVCCSharePayload(encryptionGroup, nodeId, hashLongVoteCastReturnCodeShare, confirmationKey, confirmationAttemptId,
				signature);
	}
}
