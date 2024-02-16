/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContextPayloadUtils.genVerificationCardSetContext;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class VerificationCardSetServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final GqGroup GQ_GROUP = GroupTestData.getGroupP59();

	private static ElectionEventRepository electionEventRepository;
	private static VerificationCardSetRepository verificationCardSetRepository;
	private static VerificationCardSetService verificationCardSetService;

	private String electionEventId;
	private List<VerificationCardSetContext> verificationCardSetContexts;

	@BeforeAll
	static void setupAll() {
		electionEventRepository = mock(ElectionEventRepository.class);
		final ElectionEventService electionEventService = new ElectionEventService(electionEventRepository);
		verificationCardSetRepository = mock(VerificationCardSetRepository.class);
		verificationCardSetService = new VerificationCardSetService(electionEventService, verificationCardSetRepository);
	}

	@BeforeEach
	void setup() {
		electionEventId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
		final VerificationCardSetContext verificationCardSetContext = genVerificationCardSetContext();
		verificationCardSetContexts = List.of(verificationCardSetContext);
	}

	@Test
	void saveAllFromContextWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> verificationCardSetService.saveAllFromContext(null, verificationCardSetContexts));
		assertThrows(NullPointerException.class, () -> verificationCardSetService.saveAllFromContext(electionEventId, null));
	}

	@Test
	void saveAllFromContextWithNonUuidThrows() {
		assertThrows(FailedValidationException.class, () -> verificationCardSetService.saveAllFromContext("nonUUID", verificationCardSetContexts));
	}

	@Test
	void saveAllFromContextWithValidArgumentsThrows() {
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, GQ_GROUP);
		doReturn(Optional.of(electionEventEntity)).when(electionEventRepository).findById(electionEventId);
		assertDoesNotThrow(() -> verificationCardSetService.saveAllFromContext(electionEventId, verificationCardSetContexts));
	}

	@Test
	void getVerificationCardSetEntityWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> verificationCardSetService.getVerificationCardSetEntity(null));
	}

	@Test
	void getVerificationCardSetEntityWithNonUuidThrows() {
		assertThrows(FailedValidationException.class, () -> verificationCardSetService.getVerificationCardSetEntity("nonUUID"));
	}

	@Test
	void getVerificationCardSetEntityWhenEntityPresentReturns() {
		final VerificationCardSetContext verificationCardSetContext = verificationCardSetContexts.get(0);
		final String verificationCardSetId = verificationCardSetContext.getVerificationCardSetId();
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity.Builder()
				.setVerificationCardSetId(verificationCardSetId)
				.setElectionEventEntity(new ElectionEventEntity(electionEventId, GQ_GROUP))
				.setBallotBoxId(verificationCardSetContext.getBallotBoxId())
				.setGracePeriod(verificationCardSetContext.getGracePeriod())
				.setPrimesMappingTable(verificationCardSetContext.getPrimesMappingTable())
				.setBallotBoxStartTime(verificationCardSetContext.getBallotBoxStartTime())
				.setBallotBoxFinishTime(verificationCardSetContext.getBallotBoxFinishTime())
				.setTestBallotBox(verificationCardSetContext.isTestBallotBox())
				.build();

		doReturn(Optional.of(verificationCardSetEntity)).when(verificationCardSetRepository).findById(verificationCardSetId);
		final VerificationCardSetEntity returnedVerificationCardSetEntity = assertDoesNotThrow(
				() -> verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId));
		assertEquals(verificationCardSetEntity, returnedVerificationCardSetEntity);
	}

	@Test
	void getVerificationCardSetEntityWhenEntityNotPresentThrows() {
		final VerificationCardSetContext verificationCardSetContext = verificationCardSetContexts.get(0);
		final String verificationCardSetId = verificationCardSetContext.getVerificationCardSetId();
		doReturn(Optional.empty()).when(verificationCardSetRepository).findById(verificationCardSetId);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId));
		final String expectedErrorMessage = String.format("Verification card set not found. [verificationCardSetId: %s]", verificationCardSetId);
		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}
}
