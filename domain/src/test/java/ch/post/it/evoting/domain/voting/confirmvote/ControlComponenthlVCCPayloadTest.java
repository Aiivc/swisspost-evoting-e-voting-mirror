/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.domain.ContextIds;

class ControlComponenthlVCCPayloadTest {

	private static final int LENGTH = 32;
	private static final Random random = RandomFactory.createRandom();

	private final String electionEventId = random.genRandomBase16String(LENGTH).toLowerCase();
	private final String verificationCardSetId = random.genRandomBase16String(LENGTH).toLowerCase();
	private final String verificationCardId = random.genRandomBase16String(LENGTH).toLowerCase();
	private final String hashLongVoteCastCodeShare = random.genRandomBase64String(LENGTH);
	private final String requestId = random.genRandomBase16String(5).toLowerCase();

	@Nested
	@DisplayName("Check constructor validation")
	class CheckConstructor {

		private final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		private final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature("signature".getBytes(StandardCharsets.UTF_8));
		private final Integer nodeId = 1;

		private final GqGroup encryptionGroup =  GroupTestData.getGqGroup();

		private final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, new GqGroupGenerator(encryptionGroup).genMember());

		@Test
		@DisplayName("Check null arguments")
		void nullArgs() {

			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponenthlVCCPayload(null, nodeId, hashLongVoteCastCodeShare, requestId, confirmationKey, signature)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, null, requestId, confirmationKey, signature)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, hashLongVoteCastCodeShare, null, confirmationKey, signature)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, hashLongVoteCastCodeShare, requestId, null, signature)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, hashLongVoteCastCodeShare, requestId, confirmationKey, null))
			);
		}

		@Test
		@DisplayName("Check hashLongVoteCastCodeShare in format Base64")
		void formatBase64() {
			final String validBase64Value = "Ax/6" + "A+2w"; // Valid Base64 2 groups of 4 char in [A-Za-z0-9+/]

			assertAll(
					// We have valid chars and in multiple of 4! OK
					() -> assertDoesNotThrow(
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, validBase64Value, requestId, confirmationKey, signature)),

					// Add one char [0-9] -> not multiple of 4! NOK
					() -> assertThrows(IllegalArgumentException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, validBase64Value + "1", requestId, confirmationKey, signature)),

					// Add 2 chars: a char [0-9] and one [a-z] -> not multiple of 4! NOK
					() -> assertThrows(IllegalArgumentException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, validBase64Value + "1a", requestId, confirmationKey,signature)),

					// Add 3 chars: a char [0-9], one [a-z], and one [A-Z] -> not multiple of 4! NOK
					() -> assertThrows(IllegalArgumentException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, validBase64Value + "1ab", requestId, confirmationKey, signature)),

					// Add 2 chars in [0-9] and 2 == as filling -> Is a multiple of 4! OK
					() -> assertDoesNotThrow(
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, validBase64Value + "12==", requestId, confirmationKey, signature)),

					// Add 3 chars in [0-9] and 1 = as filling -> Is a multiple of 4! OK
					() -> assertDoesNotThrow(
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, validBase64Value + "123=", requestId, confirmationKey, signature)),

					// A genRandomBase64String is OK
					() -> assertDoesNotThrow(
							() -> new ControlComponenthlVCCPayload(encryptionGroup, nodeId, hashLongVoteCastCodeShare, requestId, confirmationKey, signature))
			);
		}

		@Test
		@DisplayName("Check nodeIds")
		void nodeIdArgs() {

			assertAll(
					() -> assertThrows(IllegalArgumentException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, 0, hashLongVoteCastCodeShare, requestId, confirmationKey, signature)),
					() -> assertDoesNotThrow(() -> new ControlComponenthlVCCPayload(encryptionGroup, 1, hashLongVoteCastCodeShare, requestId, confirmationKey, signature)),
					() -> assertDoesNotThrow(() -> new ControlComponenthlVCCPayload(encryptionGroup, 2, hashLongVoteCastCodeShare, requestId, confirmationKey, signature)),
					() -> assertDoesNotThrow(() -> new ControlComponenthlVCCPayload(encryptionGroup, 3, hashLongVoteCastCodeShare, requestId, confirmationKey, signature)),
					() -> assertDoesNotThrow(() -> new ControlComponenthlVCCPayload(encryptionGroup, 4, hashLongVoteCastCodeShare, requestId,confirmationKey, signature)),
					() -> assertThrows(IllegalArgumentException.class,
							() -> new ControlComponenthlVCCPayload(encryptionGroup, 5, hashLongVoteCastCodeShare, requestId, confirmationKey, signature))
			);
		}
	}

	@Test
	void serialisationDeserialisationCycleWorks() throws IOException {
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final int nodeId = 1;
		final GqGroup encryptionGroup = GroupTestData.getGqGroup();
		GqElement gqElement = new GqGroupGenerator(encryptionGroup).genMember();
		final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, gqElement);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature("randomSignatureContents".getBytes(StandardCharsets.UTF_8));
		final ControlComponenthlVCCPayload responsePayload = new ControlComponenthlVCCPayload(encryptionGroup,
				nodeId, hashLongVoteCastCodeShare, requestId, confirmationKey, signature);
		ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final ControlComponenthlVCCPayload responsePayloadCycled = objectMapper.readValue(
				objectMapper.writeValueAsBytes(responsePayload), ControlComponenthlVCCPayload.class);
		assertEquals(responsePayload, responsePayloadCycled);

	}

}
