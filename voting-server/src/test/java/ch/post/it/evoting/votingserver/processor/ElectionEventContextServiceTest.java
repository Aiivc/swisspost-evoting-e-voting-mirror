package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;

class ElectionEventContextServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final GqGroup GQ_GROUP = GroupTestData.getGroupP59();

	private static ElectionEventContextService electionEventContextService;
	private ContextIds contextIds;

	@BeforeAll
	static void beforeAll() {
		final ElectionEventService electionEventService = mock(ElectionEventService.class);
		final VerificationCardSetService verificationCardSetService = mock(VerificationCardSetService.class);
		final ElectionEventContextRepository electionEventContextRepository = mock(ElectionEventContextRepository.class);

		electionEventContextService = new ElectionEventContextService(electionEventService, verificationCardSetService,
				electionEventContextRepository);
	}

	@BeforeEach
	void setup() {
		final String electionEventId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
		contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
	}

	@DisplayName("uploadElectionEventContext with null arguments throws a NullPointerException")
	@Test
	void uploadElectionEventContextWithNullArgumentsThrows() {
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final LocalDateTime startTime = LocalDateTime.now();
		final LocalDateTime finishTime = startTime.plusDays(10);
		final ElectionEventContext electionEventContext = new ElectionEventContext(electionEventId, "alias", "description",
				List.of(generatedVerificationCardSetContext(verificationCardSetId)), startTime, finishTime);
		final ElectionEventContextPayload electionEventContextPayload = new ElectionEventContextPayload(GQ_GROUP, electionEventContext);
		assertThrows(NullPointerException.class, () -> electionEventContextService.saveElectionEventContext(electionEventContextPayload));
	}

	private VerificationCardSetContext generatedVerificationCardSetContext(final String verificationCardSetId) {
		final Random random = RandomFactory.createRandom();
		final String verificationCardSetAlias = random.genRandomString(100, base64Alphabet);
		final String verificationCardSetDescription = random.genRandomString(100, base64Alphabet);
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final LocalDateTime ballotBoxStartTime = LocalDateTime.now();
		final LocalDateTime ballotBoxFinishTime = ballotBoxStartTime.plusDays(5);
		final boolean testBallotBox = Math.random() < 0.5;
		final int numberOfVotingCards = 10;
		final int gracePeriod = 900;

		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(GQ_GROUP,
				2);
		final PrimesMappingTable primesMappingTable = genPrimesMappingTable(smallPrimeGroupMembers);

		final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions = GroupVector.of(smallPrimeGroupMembers.get(0));

		return new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardSetAlias(verificationCardSetAlias)
				.setVerificationCardSetDescription(verificationCardSetDescription)
				.setBallotBoxId(ballotBoxId)
				.setBallotBoxStartTime(ballotBoxStartTime)
				.setBallotBoxFinishTime(ballotBoxFinishTime)
				.setTestBallotBox(testBallotBox)
				.setNumberOfVotingCards(numberOfVotingCards)
				.setGracePeriod(gracePeriod)
				.setPrimesMappingTable(primesMappingTable)
				.setListOfWriteInOptions(listOfWriteInOptions).build();

	}
}