/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;

@DisplayName("CCRExponentiationProofsVerificationResultPayload")
class CCRExponentiationProofsVerificationResultPayloadTest {

	private static ControlComponentCodeSharesPayloadGenerator payloadGenerator;

	@BeforeAll
	static void setUpAll() {
		payloadGenerator = new ControlComponentCodeSharesPayloadGenerator();
	}

	private static ImmutableList<ControlComponentCodeSharesPayload> generatePayloads() {
		return payloadGenerator.generate();
	}

	@Nested
	@DisplayName("constructor with")
	class Constructor {

		@Test
		@DisplayName("valid parameters does not throw")
		void validParams() {
			final ImmutableList<ControlComponentCodeSharesPayload> payloads = generatePayloads();
			assertDoesNotThrow(() -> new CCRExponentiationProofsVerificationResultPayload(true, payloads));
		}

		@Test
		@DisplayName("null payloads throws NullPointerException")
		void nullPayloads() {
			assertThrows(NullPointerException.class, () -> new CCRExponentiationProofsVerificationResultPayload(true, null));
		}

		@Test
		@DisplayName("empty payloads throws IllegalArgumentException")
		void emptyPayloads() {
			final ImmutableList<ControlComponentCodeSharesPayload> emptyList = ImmutableList.emptyList();
			assertThrows(IllegalArgumentException.class,
					() -> new CCRExponentiationProofsVerificationResultPayload(true, emptyList));
		}
	}

	@Nested
	@DisplayName("toHashableForm")
	class ToHashableForm {

		@Test
		@DisplayName("returns expected number of elements")
		void returnsExpectedSize() {
			final ImmutableList<ControlComponentCodeSharesPayload> payloads = generatePayloads();
			final CCRExponentiationProofsVerificationResultPayload payload =
					new CCRExponentiationProofsVerificationResultPayload(true, payloads);

			final ImmutableList<Hashable> hashableForm = payload.toHashableForm();

			// result + controlComponentCodeSharesPayloads
			assertEquals(2, hashableForm.size());
		}

		@Test
		@DisplayName("is deterministic for same input")
		void isDeterministic() {
			final ImmutableList<ControlComponentCodeSharesPayload> payloads = generatePayloads();
			final CCRExponentiationProofsVerificationResultPayload payload1 =
					new CCRExponentiationProofsVerificationResultPayload(true, payloads);
			final CCRExponentiationProofsVerificationResultPayload payload2 =
					new CCRExponentiationProofsVerificationResultPayload(true, payloads);

			assertEquals(payload1.toHashableForm(), payload2.toHashableForm());
		}

		@Test
		@DisplayName("differs for different result values")
		void differsForDifferentResult() {
			final ImmutableList<ControlComponentCodeSharesPayload> payloads = generatePayloads();
			final CCRExponentiationProofsVerificationResultPayload payloadTrue =
					new CCRExponentiationProofsVerificationResultPayload(true, payloads);
			final CCRExponentiationProofsVerificationResultPayload payloadFalse =
					new CCRExponentiationProofsVerificationResultPayload(false, payloads);

			assertNotNull(payloadTrue.toHashableForm());
			assertNotNull(payloadFalse.toHashableForm());
			// The hashable forms should differ because the result value is different.
			assertNotEquals(payloadTrue.toHashableForm(), payloadFalse.toHashableForm());
		}
	}

}
