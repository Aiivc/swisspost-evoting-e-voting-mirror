/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.dialect.Dialects;

public final class JsonSchemaConstants {

	private static final SchemaRegistry registry = SchemaRegistry.withDialect(Dialects.getDraft202012(), builder ->
			builder.schemaIdResolvers(schemaIdResolvers -> schemaIdResolvers.mapPrefix("https://evoting.ch/votingserver/",
							"classpath:json-schema/ch/post/it/evoting/votingserver/process/voting/")
					.mapPrefix("https://evoting.ch/evotinglibraries/",
							"classpath:json-schema/ch/post/it/evoting/evotinglibraries/domain/"))
	);

	public static final Schema AUTHENTICATE_VOTER_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/votingserver/authenticatevoter/AuthenticateVoterPayload.schema.json"));
	public static final Schema CONFIRM_VOTE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/votingserver/confirmvote/ConfirmVotePayload.schema.json"));
	public static final Schema SEND_VOTE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/votingserver/sendvote/SendVotePayload.schema.json"));

	private JsonSchemaConstants() {
		// Intentionally left blank.
	}
}
