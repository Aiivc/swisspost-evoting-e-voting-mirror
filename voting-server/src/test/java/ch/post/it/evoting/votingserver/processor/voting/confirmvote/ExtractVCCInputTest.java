/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTable;

class ExtractVCCInputTest {

	private static final Random RANDOM = RandomFactory.createRandom();

	private GroupVector<GqElement, GqGroup> longVoteCastReturnCodeShares;
	private String verificationCardId;
	private ReturnCodesMappingTable returnCodesMappingTable;

	@BeforeEach
	void setup() {
		final GqGroup gqGroup = GroupTestData.getGqGroup();
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
		longVoteCastReturnCodeShares = gqGroupGenerator.genRandomGqElementVector(4);
		verificationCardId = RANDOM.genRandomBase16String(32);
		returnCodesMappingTable = Optional::of;
	}

	@Test
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> new ExtractVCCInput(null, verificationCardId, returnCodesMappingTable));
		assertThrows(NullPointerException.class, () -> new ExtractVCCInput(longVoteCastReturnCodeShares, null, returnCodesMappingTable));
		assertThrows(NullPointerException.class, () -> new ExtractVCCInput(longVoteCastReturnCodeShares, verificationCardId, null));
	}

	@Test
	void constructWithVerificationCardIdNotUuidThrows() {
		assertThrows(FailedValidationException.class, () -> new ExtractVCCInput(longVoteCastReturnCodeShares, "badId", returnCodesMappingTable));
	}

	@Test
	void constructWithValidArgumentsDoesNotThrow() {
		final ExtractVCCInput extractVCCInput = assertDoesNotThrow(
				() -> new ExtractVCCInput(longVoteCastReturnCodeShares, verificationCardId, returnCodesMappingTable));
		assertEquals(longVoteCastReturnCodeShares, extractVCCInput.longVoteCastReturnCodeShares());
		assertEquals(verificationCardId, extractVCCInput.verificationCardId());
		assertEquals(returnCodesMappingTable, extractVCCInput.returnCodesMappingTable());
	}
}
