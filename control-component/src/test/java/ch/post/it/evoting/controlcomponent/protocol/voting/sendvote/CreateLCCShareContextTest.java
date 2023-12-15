/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.spy;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponent.domain.PartialChoiceReturnCodeAllowList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.domain.ElectionSetupUtils;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Construct CreateLCCShareContextTest with")
class CreateLCCShareContextTest {
	private static final Hash hash = spy(HashFactory.createHash());
	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final Base64 base64 = BaseEncodingFactory.createBase64();

	private GqGroup encryptionGroup;
	private String electionEventId;
	private String verificationCardSetId;
	private PartialChoiceReturnCodeAllowList pCCAllowList;
	private List<String> blankCorrectnessInformation;

	@BeforeEach
	void setup() {
		final SecureRandom secureRandom = new SecureRandom();
		final int psi = secureRandom.nextInt(1, 5);

		encryptionGroup = GroupTestData.getLargeGqGroup();

		electionEventId = RANDOM.genRandomString(Constants.ID_LENGTH, base16Alphabet);
		verificationCardSetId = RANDOM.genRandomString(Constants.ID_LENGTH, base16Alphabet);

		blankCorrectnessInformation = ElectionSetupUtils.genBlankCorrectnessInformation(psi);

		// pCCAllowList
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		boolean allDistinct;
		GroupVector<GqElement, GqGroup> partialChoiceReturnCodes;
		do {
			partialChoiceReturnCodes = gqGroupGenerator.genRandomGqElementVector(psi);
			allDistinct = partialChoiceReturnCodes.stream()
					.allMatch(ConcurrentHashMap.newKeySet()::add);
		}
		while (!allDistinct);
		final List<String> allowList = partialChoiceReturnCodes.stream()
				.map(pCC_id_i -> hash.hashAndSquare(pCC_id_i.getValue(), encryptionGroup))
				.map(hpCC_id_i -> hash.recursiveHash(hpCC_id_i, HashableString.from(RANDOM.genRandomString(Constants.ID_LENGTH, base16Alphabet)),
						HashableString.from(electionEventId)))
				.map(base64::base64Encode)
				.toList();
		pCCAllowList = allowList::contains;
	}

	@Test
	@DisplayName("Happy path")
	void happyPath() {
		final CreateLCCShareContext createLCCShareContext = assertDoesNotThrow(
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId,
						blankCorrectnessInformation, pCCAllowList));
		final List<String> resultBlankCorrectnessInformation = createLCCShareContext.blankCorrectnessInformation();
		assertEquals(blankCorrectnessInformation.size(), resultBlankCorrectnessInformation.size());
	}

	@Test
	@DisplayName("any null parameters throws NullPointerException")
	void constructWithNullParametersThrows() {
		assertThrows(NullPointerException.class,
				() -> new CreateLCCShareContext(null, 1, electionEventId, verificationCardSetId, blankCorrectnessInformation, pCCAllowList));
		assertThrows(NullPointerException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, null, verificationCardSetId, blankCorrectnessInformation, pCCAllowList));
		assertThrows(NullPointerException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, null, blankCorrectnessInformation, pCCAllowList));
		assertThrows(NullPointerException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId, blankCorrectnessInformation, null));
		assertThrows(NullPointerException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId, null, pCCAllowList));
		final List<String> blankCorrectnessInformationWithNull = Collections.singletonList(null);
		assertThrows(NullPointerException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId, blankCorrectnessInformationWithNull,
						pCCAllowList
				));
	}

	@Test
	@DisplayName("any id not a UUID throws FailedValidationException")
	void constructWithNonUuidThrows() {
		assertThrows(FailedValidationException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId + "bad", verificationCardSetId, blankCorrectnessInformation,
						pCCAllowList
				));
		assertThrows(FailedValidationException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId + "bad", blankCorrectnessInformation,
						pCCAllowList
				));
	}

	@Test
	@DisplayName("node id not a valid id throws IllegalArgumentException")
	void constructWithNonValidNodeIdThrows() {
		assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 0, electionEventId, verificationCardSetId, blankCorrectnessInformation, pCCAllowList
				));
		final int tooHighNodeId = NODE_IDS.size() + 1;
		assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareContext(encryptionGroup, tooHighNodeId, electionEventId, verificationCardSetId,
						blankCorrectnessInformation, pCCAllowList
				));
	}

	@Test
	@DisplayName("wrong number of blank correctness information throws IllegalArgumentException")
	void constructWithWrongNumberOfBlankCorrectnessInformationThrows() {
		// Too few.
		final List<String> emptyBlankCorrectnessInformation = List.of();
		assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId, emptyBlankCorrectnessInformation,
						pCCAllowList
				));
		// Too many.
		// Too many.
		final List<String> tooManyBlankCorrectnessInformation = ElectionSetupUtils.genBlankCorrectnessInformation(
				MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		assertThrows(IllegalArgumentException.class,
				() -> new CreateLCCShareContext(encryptionGroup, 1, electionEventId, verificationCardSetId, tooManyBlankCorrectnessInformation,
						pCCAllowList
				));
	}

}
