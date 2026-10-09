/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;
import static ch.post.it.evoting.securedatamanager.setup.process.generateprintfile.JsonSchemaConstants.BALLOT_BOXES_REPORT_SCHEMA;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class BallotBoxesReportDeserializer extends ValueDeserializer<BallotBoxesReport> {

	@Override
	public BallotBoxesReport deserialize(final JsonParser jsonParser, final DeserializationContext deserializationContext) {

		final JsonNode node = validate(jsonParser.readValueAsTree(), BALLOT_BOXES_REPORT_SCHEMA);

		final String electionEventId = node.get("electionEventId").stringValue();

		final ImmutableList<BallotBoxInformation> ballotBoxesInformation = ImmutableList.of(
				deserializationContext.readTreeAsValue(node.get("ballotBoxesInformation"), BallotBoxInformation[].class)
		);

		return new BallotBoxesReport(electionEventId, ballotBoxesInformation);
	}

}
