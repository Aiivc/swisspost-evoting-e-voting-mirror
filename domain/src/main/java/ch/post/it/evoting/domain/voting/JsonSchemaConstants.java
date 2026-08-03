/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.dialect.Dialects;

public final class JsonSchemaConstants {

	private static final SchemaRegistry registry = SchemaRegistry.withDialect(Dialects.getDraft202012(), builder ->
			builder.schemaIdResolvers(schemaIdResolvers -> schemaIdResolvers.mapPrefix("https://evoting.ch/domain/",
							"classpath:json-schema/ch/post/it/evoting/domain/")
					.mapPrefix("https://evoting.ch/evotinglibraries/",
							"classpath:json-schema/ch/post/it/evoting/evotinglibraries/domain/"))
	);

	public static final Schema CONTROL_COMPONENT_EXTRACTED_ELECTION_EVENT_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/domain/tally/disputeresolver/ControlComponentExtractedElectionEventPayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_EXTRACTED_VERIFICATION_CARDS_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of(
					"https://evoting.ch/domain/tally/disputeresolver/ControlComponentExtractedVerificationCardsPayload.schema.json"));
	public static final Schema DISPUTE_RESOLVER_RESOLVED_CONFIRMED_VOTES_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/domain/tally/disputeresolver/DisputeResolverResolvedConfirmedVotesPayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_HLVCC_SHARE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/domain/voting/confirmvote/ControlComponenthlVCCSharePayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_LVCC_SHARE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/domain/voting/confirmvote/ControlComponentlVCCSharePayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_LCC_SHARE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/domain/voting/sendvote/ControlComponentlCCSharePayload.schema.json"));
	public static final Schema VOTER_PORTAL_CONFIG_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/domain/setup/voter-portal-configuration.schema.json"));

	private JsonSchemaConstants() {
		// Intentionally left blank.
	}
}
