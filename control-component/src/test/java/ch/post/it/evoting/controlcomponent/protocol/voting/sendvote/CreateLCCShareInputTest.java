/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Construct CreateLCCShareInput with")
class CreateLCCShareInputTest extends TestGroupSetup {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private String verificationCardId;
	private GroupVector<GqElement, GqGroup> partialChoiceReturnCodes;
	private ZqElement ccrjReturnCodesGenerationSecretKey;

	@BeforeEach
	void setup() {
		verificationCardId = RANDOM.genRandomString(Constants.ID_LENGTH, base16Alphabet);
		partialChoiceReturnCodes = gqGroupGenerator.genRandomGqElementVector(10);
		ccrjReturnCodesGenerationSecretKey = zqGroupGenerator.genRandomZqElementMember();
	}

	@Test
	@DisplayName("any null parameters throws NullPointerException")
	void constructWithNullParametersThrows() {
		assertThrows(NullPointerException.class, () -> new CreateLCCShareInput(null, ccrjReturnCodesGenerationSecretKey, verificationCardId));
		assertThrows(NullPointerException.class, () -> new CreateLCCShareInput(partialChoiceReturnCodes, null, verificationCardId));
		assertThrows(NullPointerException.class, () -> new CreateLCCShareInput(partialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKey, null));
	}

	@Test
	@DisplayName("verificationCardId not a UUID throws FailedValidationException")
	void constructWithNonUuidVerificationCardIdThrows() {
		assertThrows(FailedValidationException.class,
				() -> new CreateLCCShareInput(partialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKey, verificationCardId + "bad"));
	}

	@Test
	@DisplayName("partial choice return codes different group order than CCRj return codes generation secret key throws IllegalArgumentException")
	void constructWithGroupsOfDifferentOrderThrows() {
		final ZqElement ccrjReturnCodesGenerationSecretKeyDifferentGroup = otherZqGroupGenerator.genRandomZqElementMember();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareInput(partialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKeyDifferentGroup, verificationCardId));
		assertEquals("The partial choice return codes and return codes generation secret key must have the same group order.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("duplicate partial choice return codes throws IllegalArgumentException")
	void constructWithDuplicatePartialChoiceReturnCodesThrows() {
		final GroupVector<GqElement, GqGroup> partialChoiceReturnCodesWithDuplicate = partialChoiceReturnCodes.append(
				partialChoiceReturnCodes.get(0));
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareInput(partialChoiceReturnCodesWithDuplicate, ccrjReturnCodesGenerationSecretKey, verificationCardId));
		assertEquals("All pCC must be distinct.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("wrong number of partial choice return codes throws IllegalArgumentException")
	void wrongNumberOfLongVoteCastReturnCodeSharesThrows() {
		// Too few.
		final GroupVector<GqElement, GqGroup> emptyPartialChoiceReturnCodes = GroupVector.of();
		assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareInput(emptyPartialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKey, verificationCardId));

		// Too many.
		final GroupVector<GqElement, GqGroup> tooManyPartialChoiceReturnCodes = gqGroupGenerator.genRandomGqElementVector(
				MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareInput(tooManyPartialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKey, verificationCardId));
	}

}
