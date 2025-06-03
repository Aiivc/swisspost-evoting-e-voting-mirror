/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCard;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCardSet;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators.ExtractedElectionEventGenerator;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.disputeresolver.ConfirmVoteAgreementAlgorithm;

@DisplayName("CheckVoteConfirmationConsistencyService with")
class CheckVoteConfirmationConsistencyServiceTest {

	private static ExtractedElectionEvent extractedElectionEvent;
	private static ImmutableList<ControlComponentExtractedVerificationCardsPayload> payloads;
	private static CheckVoteConfirmationConsistencyService checkVoteConfirmationConsistencyService;

	@BeforeAll
	static void setUpAll() {
		final ExtractedElectionEventGenerator extractedElectionEventGenerator = new ExtractedElectionEventGenerator();
		extractedElectionEvent = extractedElectionEventGenerator.generate();
		final ImmutableList<String> verificationCardSetIds = extractedElectionEvent.extractedVerificationCardSets().stream()
				.map(ExtractedVerificationCardSet::verificationCardSetId)
				.collect(toImmutableList());

		final ControlComponentExtractedVerificationCardsPayloadGenerator payloadGenerator = new ControlComponentExtractedVerificationCardsPayloadGenerator(
				extractedElectionEvent.encryptionGroup());
		payloads = payloadGenerator.generate(extractedElectionEvent.electionEventId(), verificationCardSetIds);

		final ConfirmVoteAgreementAlgorithm confirmVoteAgreementAlgorithm = new ConfirmVoteAgreementAlgorithm(HashFactory.createHash(),
				BaseEncodingFactory.createBase64());
		final CheckVoteConfirmationConsistencyAlgorithm checkVoteConfirmationConsistencyAlgorithm = new CheckVoteConfirmationConsistencyAlgorithm(
				confirmVoteAgreementAlgorithm);
		checkVoteConfirmationConsistencyService = new CheckVoteConfirmationConsistencyService(checkVoteConfirmationConsistencyAlgorithm);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertThrows(NullPointerException.class, () -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(null, payloads));
		assertThrows(NullPointerException.class,
				() -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(extractedElectionEvent, null));
	}

	@Test
	@DisplayName("not enough control component extracted verification cards payloads throws IllegalArgumentException.")
	void notEnoughControlComponentExtractedVerificationCardsPayloadsThrows() {
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> notEnoughPayloads = payloads.subList(0, 3);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(extractedElectionEvent, notEnoughPayloads));

		final String expected = "There must be as many ControlComponentExtractedVerificationCards payloads as node ids.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too many control component extracted verification cards payloads throws IllegalArgumentException.")
	void tooManyControlComponentExtractedVerificationCardsPayloadsThrows() {
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> tooManyPayloads = payloads.append(payloads.getFirst());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(extractedElectionEvent, tooManyPayloads));

		final String expected = "There must be as many ControlComponentExtractedVerificationCards payloads as node ids.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different encryption group throws IllegalArgumentException.")
	void differentEncryptionGroupThrows() {
		final GqGroup otherGroup = GroupTestData.getGroupP59();
		final ExtractedElectionEventGenerator otherGroupGenerator = new ExtractedElectionEventGenerator(otherGroup);
		final ExtractedElectionEvent otherGroupExtractedElectionEvent = otherGroupGenerator.generate();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(otherGroupExtractedElectionEvent, payloads));

		final String expected = "The ControlComponentExtractedVerificationCards payloads must have the same encryption group as the extracted election event.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different election event id throws IllegalArgumentException.")
	void differentElectionEventIdThrows() {
		final String otherElectionEventId = extractedElectionEvent.extractedVerificationCardSets().getFirst().verificationCardSetId();
		final ExtractedElectionEvent otherElectionEventIdExtractedElectionEvent = new ExtractedElectionEvent(
				extractedElectionEvent.hashElectionEventContext(), extractedElectionEvent.encryptionGroup(), otherElectionEventId,
				extractedElectionEvent.extractedVerificationCardSets());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(otherElectionEventIdExtractedElectionEvent, payloads));

		final String expected = "The ControlComponentExtractedVerificationCards payloads must have the same election event id as the extracted election event.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("unknown verification card set ids throws IllegalArgumentException.")
	void unknownVerificationCardSetIdsThrows() {
		final ImmutableList<ControlComponentExtractedVerificationCardsPayload> unknownVerificationCardSetIdsPayloads = payloads.stream()
				.map(payload -> new ControlComponentExtractedVerificationCardsPayload(payload.getEncryptionGroup(), payload.getElectionEventId(),
						payload.getNodeId(),
						payload.getExtractedVerificationCards().stream()
								.map(extractedVerificationCard -> new ExtractedVerificationCard(
										extractedVerificationCard.verificationCardId(),
										extractedElectionEvent.electionEventId(),
										extractedVerificationCard.encryptedVote(),
										extractedVerificationCard.hashedLongVoteCastReturnCodeShares())
								).collect(toImmutableList()))
				).collect(toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> checkVoteConfirmationConsistencyService.checkVoteConfirmationConsistency(extractedElectionEvent,
						unknownVerificationCardSetIdsPayloads));

		final String expected = "All verification card set ids in the ControlComponentExtractedVerificationCards payloads must be in the extracted election event.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}