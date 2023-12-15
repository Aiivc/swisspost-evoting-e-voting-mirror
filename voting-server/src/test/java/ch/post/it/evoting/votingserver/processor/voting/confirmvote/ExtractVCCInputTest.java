/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTable;

@DisplayName("ExtractVCCInput constructed with")
class ExtractVCCInputTest extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private String verificationCardId;
	private ReturnCodesMappingTable returnCodesMappingTable;
	private GroupVector<GqElement, GqGroup> longVoteCastReturnCodeShares;

	@BeforeEach
	void setup() {
		longVoteCastReturnCodeShares = gqGroupGenerator.genRandomGqElementVector(Constants.NUMBER_OF_CONTROL_COMPONENTS);
		verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		returnCodesMappingTable = Optional::of;
	}

	@Test
	@DisplayName("any null parameter throws NullPointerException")
	void nullParamsThrows() {
		assertThrows(NullPointerException.class, () -> new ExtractVCCInput(null, verificationCardId, returnCodesMappingTable));
		assertThrows(NullPointerException.class, () -> new ExtractVCCInput(longVoteCastReturnCodeShares, null, returnCodesMappingTable));
		assertThrows(NullPointerException.class, () -> new ExtractVCCInput(longVoteCastReturnCodeShares, verificationCardId, null));
	}

	@Test
	@DisplayName("invalid verification card id throws FailedValidationException")
	void invalidVerificationCardIdThrows() {
		assertThrows(FailedValidationException.class, () -> new ExtractVCCInput(longVoteCastReturnCodeShares, "invalid", returnCodesMappingTable));
	}

	@Test
	@DisplayName("wrong number of long Vote Cast Return Code shares throws IllegalArgumentException")
	void wrongNumberOfLongVoteCastReturnCodeSharesThrows() {
		// Too few.
		final GroupVector<GqElement, GqGroup> emptyShares = GroupVector.of();
		assertThrows(IllegalArgumentException.class, () -> new ExtractVCCInput(emptyShares, verificationCardId, returnCodesMappingTable));

		// Too many.
		final GroupVector<GqElement, GqGroup> tooManyShares = longVoteCastReturnCodeShares.append(gqGroupGenerator.genMember());
		assertThrows(IllegalArgumentException.class, () -> new ExtractVCCInput(tooManyShares, verificationCardId, returnCodesMappingTable));
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParamsDoesNotThrow() {
		final ExtractVCCInput extractVCCInput = assertDoesNotThrow(
				() -> new ExtractVCCInput(longVoteCastReturnCodeShares, verificationCardId, returnCodesMappingTable));
		assertEquals(longVoteCastReturnCodeShares, extractVCCInput.longVoteCastReturnCodeShares());
		assertEquals(verificationCardId, extractVCCInput.verificationCardId());
		assertEquals(returnCodesMappingTable, extractVCCInput.returnCodesMappingTable());
	}

}
