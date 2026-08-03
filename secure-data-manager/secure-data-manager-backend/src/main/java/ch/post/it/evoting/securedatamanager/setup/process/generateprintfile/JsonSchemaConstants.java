/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.dialect.Dialects;

public final class JsonSchemaConstants {

	private static final SchemaRegistry factory = SchemaRegistry.withDialect(Dialects.getDraft202012(), builder ->
			builder.schemaIdResolvers(schemaIdResolvers -> schemaIdResolvers.mapPrefix("https://evoting.ch/securedatamanager/",
					"classpath:json-schema/ch/post/it/evoting/securedatamanager/setup/process/generateprintfile/"))
	);

	public static final Schema BALLOT_BOXES_REPORT_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/securedatamanager/BallotBoxesReport.schema.json"));

	private JsonSchemaConstants() {
		// Intentionally left blank.
	}
}
