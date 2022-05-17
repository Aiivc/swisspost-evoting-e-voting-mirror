/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.domain.ContextIds;

class LongVoteCastReturnCodesShareHashResponsePayloadTest {

	private static final String electionEventId = "e3e3c2fd8a16489291c5c24e7b74b26e";
	private static final String verificationCardSetId = "e77dbe3c70874ea584c490a0c6ac0ca4";
	private static final String verificationCardId = "dd4063884c144446a6dfb63c42eb9e86";

	@Test
	void serialisationDeserialisationCycleWorks() throws IOException {
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final int nodeId = 1;
		final LongVoteCastReturnCodesShareHashResponsePayload responsePayload = new LongVoteCastReturnCodesShareHashResponsePayload(contextIds,
				nodeId, "randomHash");
		ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final LongVoteCastReturnCodesShareHashResponsePayload responsePayloadCycled = objectMapper.readValue(
				objectMapper.writeValueAsBytes(responsePayload), LongVoteCastReturnCodesShareHashResponsePayload.class);
		assertEquals(responsePayload, responsePayloadCycled);

	}

}