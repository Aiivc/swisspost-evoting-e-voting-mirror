/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.generators.ControlComponentExtractedVerificationCardsPayloadGenerator;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedVerificationCardsPayload;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCard;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators.ExtractedVerificationCardGenerator;

@DisplayName("CheckVoteConsistencyService with")
class CheckVoteConsistencyServiceTest {

	private static ImmutableList<ControlComponentExtractedVerificationCardsPayload> payloads;
	private static CheckVoteConsistencyService checkVoteConsistencyService;

	@BeforeAll
	static void setUpAll() {
		final ControlComponentExtractedVerificationCardsPayloadGenerator generator = new ControlComponentExtractedVerificationCardsPayloadGenerator();

		payloads = generator.generate();

		final CheckVoteConsistencyAlgorithm checkVoteConsistencyAlgorithm = new CheckVoteConsistencyAlgorithm(BaseEncodingFactory.createBase64(),
				HashFactory.createHash());
		checkVoteConsistencyService = new CheckVoteConsistencyService(checkVoteConsistencyAlgorithm);
	}

	@Test
	@DisplayName("null payloads throws NullPointerException.")
	void nullInputThrows() {
		assertThrows(NullPointerException.class, () -> checkVoteConsistencyService.checkVoteConsistency(null));
	}

	@Test
	@DisplayName("not enough control component extracted verification cards payloads throws IllegalArgumentException.")
	void notEnoughControlComponentExtractedVerificationCardsPayloadsThrows() {
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> notEnoughPayloads = payloads.subList(0, 3);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConsistencyService.checkVoteConsistency(notEnoughPayloads));

		final String expected = "There must be as many ControlComponentExtractedVerificationCards payloads as node ids.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too many control component extracted verification cards payloads throws IllegalArgumentException.")
	void tooManyControlComponentExtractedVerificationCardsPayloadsThrows() {
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> tooManyPayloads = payloads.append(payloads.getFirst());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConsistencyService.checkVoteConsistency(tooManyPayloads));

		final String expected = "There must be as many ControlComponentExtractedVerificationCards payloads as node ids.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different encryption group throws IllegalArgumentException.")
	void differentEncryptionGroupThrows() {
		final GqGroup otherGroup = GroupTestData.getGroupP59();
		final ExtractedVerificationCard otherGroupExtractedVerificationCard = new ExtractedVerificationCardGenerator(otherGroup).generate();
		final int nodeIdToReplace = 3;
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> differentEncryptionGroupPayloads = payloads.stream()
				.map(payload -> payload.getNodeId() == nodeIdToReplace ?
						new ControlComponentExtractedVerificationCardsPayload(otherGroup, payload.getElectionEventId(),
								payload.getNodeId(), ImmutableList.of(otherGroupExtractedVerificationCard)) :
						payload
				).collect(toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConsistencyService.checkVoteConsistency(differentEncryptionGroupPayloads));

		final String expected = "All payloads must have the same encryption group.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different election event id throws IllegalArgumentException.")
	void differentElectionEventIdThrows() {
		final String otherElectionEventId = payloads.getFirst().getExtractedVerificationCards().getFirst().verificationCardId();
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> differentElectionEventIdPayloads = payloads.stream()
				.map(payload -> payload.getNodeId() == 3 ?
						new ControlComponentExtractedVerificationCardsPayload(payload.getEncryptionGroup(), otherElectionEventId, payload.getNodeId(),
								payload.getExtractedVerificationCards()) :
						payload
				).collect(toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConsistencyService.checkVoteConsistency(differentElectionEventIdPayloads));

		final String expected = "All payloads must have the same election event id.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("inconsistent encrypted votes returns false.")
	void invalidReturnsFalse() {
		final ExtractedVerificationCard otherExtractedVerificationCard = new ExtractedVerificationCardGenerator().generate();
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> inconsistentVote = payloads.stream()
				.map(payload -> payload.getNodeId() == 3 ?
						new ControlComponentExtractedVerificationCardsPayload(payload.getEncryptionGroup(), payload.getElectionEventId(),
								payload.getNodeId(), ImmutableList.of(otherExtractedVerificationCard)) :
						payload
				).collect(toImmutableList());

		assertFalse(() -> checkVoteConsistencyService.checkVoteConsistency(inconsistentVote));
	}

	@Test
	@DisplayName("consistent encrypted votes returns true.")
	void validReturnsTrue() {
		assertTrue(() -> checkVoteConsistencyService.checkVoteConsistency(payloads));
	}
}