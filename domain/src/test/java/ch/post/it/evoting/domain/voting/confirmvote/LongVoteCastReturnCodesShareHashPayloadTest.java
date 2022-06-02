/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.domain.ContextIds;

class LongVoteCastReturnCodesShareHashPayloadTest {

	private static final String electionEventId = "e3e3c2fd8a16489291c5c24e7b74b26e";
	private static final String verificationCardSetId = "e77dbe3c70874ea584c490a0c6ac0ca4";
	private static final String verificationCardId = "dd4063884c144446a6dfb63c42eb9e86";
	private static final String requestId = "random";

	@Test
	void serialisationDeserialisationCycleWorks() throws IOException {
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final int nodeId = 1;
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(
				"randomSignatureContents".getBytes(StandardCharsets.UTF_8), null);
		final LongVoteCastReturnCodesShareHashPayload responsePayload = new LongVoteCastReturnCodesShareHashPayload(contextIds,
				nodeId, "randomHash", requestId, signature);
		ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final LongVoteCastReturnCodesShareHashPayload responsePayloadCycled = objectMapper.readValue(
				objectMapper.writeValueAsBytes(responsePayload), LongVoteCastReturnCodesShareHashPayload.class);
		assertEquals(responsePayload, responsePayloadCycled);

	}

}
