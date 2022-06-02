/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedStatic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.google.common.base.Throwables;

import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.securitylevel.SecurityLevel;
import ch.post.it.evoting.cryptoprimitives.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;

@DisplayName("ElectionContextServiceTest")
class ElectionContextServiceTest {

	private static final ObjectMapper objectMapper = mock(ObjectMapper.class);
	private static final ElectionContextRepository electionContextRepository = mock(ElectionContextRepository.class);
	private static final ElectionEventService electionEventService = mock(ElectionEventService.class);
	private static final BallotBoxService ballotBoxService = mock(BallotBoxService.class);

	private static ElectionContextService electionContextService;
	private static ElectionEventContext electionEventContext;
	private static String electionEventId;

	@BeforeAll
	static void setUpAll() throws IOException {
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final URL electionContextPayloadUrl = ElectionContextServiceTest.class.getResource(
				"/configuration/electioncontext/election-event-context-payload.json");
		final GqGroup encryptionParameters;
		try (MockedStatic<SecurityLevelConfig> mockedSecurityLevel = mockStatic(SecurityLevelConfig.class)) {
			mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(SecurityLevel.TESTING_ONLY);
			final ElectionEventContextPayload electionEventContextPayload = mapper.readValue(electionContextPayloadUrl,
					ElectionEventContextPayload.class);
			electionEventContext = electionEventContextPayload.getElectionEventContext();
			encryptionParameters = electionEventContextPayload.getEncryptionGroup();
		}
		electionEventId = electionEventContext.getElectionEventId();
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionParameters);

		final ElectionContextEntity electionContextEntity = new ElectionContextEntity.Builder()
				.setElectionEventEntity(electionEventEntity)
				.setCombinedControlComponentPublicKey(mapper.writeValueAsBytes(electionEventContext.getCombinedControlComponentPublicKeys()))
				.setElectoralBoardPublicKey(mapper.writeValueAsBytes(electionEventContext.getElectoralBoardPublicKey()))
				.setElectionPublicKey(mapper.writeValueAsBytes(electionEventContext.getElectionPublicKey()))
				.setChoiceReturnCodesEncryptionPublicKey(mapper.writeValueAsBytes(electionEventContext.getChoiceReturnCodesEncryptionPublicKey()))
				.setStartTime(electionEventContext.getStartTime())
				.setFinishTime(electionEventContext.getFinishTime()).build();

		when(electionContextRepository.save(any())).thenReturn(new ElectionContextEntity());
		when(electionContextRepository.findByElectionEventId(electionEventContext.getElectionEventId())).thenReturn(
				Optional.ofNullable(electionContextEntity));
		when(electionEventService.getElectionEventEntity(electionEventId)).thenReturn(electionEventEntity);
		when(ballotBoxService.saveFromContexts(any())).thenReturn(Collections.emptyList());
		when(electionEventService.getEncryptionGroup(any())).thenReturn(encryptionParameters);

		electionContextService = new ElectionContextService(mapper, ballotBoxService, electionEventService, electionContextRepository);
	}

	@Test
	@DisplayName("saving with failed serialization of ElectionEventContext throws UncheckedIOException")
	void failedToSerializeElectionEventContextThrows() throws JsonProcessingException {
		when(objectMapper.writeValueAsBytes(any())).thenThrow(JsonProcessingException.class);
		electionContextService = new ElectionContextService(objectMapper, ballotBoxService, electionEventService, electionContextRepository);
		final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> electionContextService.save(electionEventContext));
		assertEquals("Failed to serialize election event context.", exception.getMessage());
	}

	@Test
	@DisplayName("saving with valid ElectionEventContext does not throw")
	void savingValidElectionEventContextDoesNotThrow() {
		electionContextService.save(electionEventContext);
		verify(electionContextRepository, times(1)).save(any());
		assertEquals(electionEventContext.getCombinedControlComponentPublicKeys(),
				electionContextService.getCombinedControlComponentPublicKeys(electionEventId));
		assertEquals(electionEventContext.getElectoralBoardPublicKey(),
				electionContextService.getElectoralBoardPublicKey(electionEventId));
		assertEquals(electionEventContext.getElectionPublicKey(),
				electionContextService.getElectionPublicKey(electionEventId));
		assertEquals(electionEventContext.getChoiceReturnCodesEncryptionPublicKey(),
				electionContextService.getChoiceReturnCodesEncryptionPublicKey(electionEventId));

	}

	@Test
	@DisplayName("loading with failed deserialization throws UncheckedIOException")
	void failedToDeserializeThrows() throws IOException {
		final ObjectReader objectReader = mock(ObjectReader.class);
		when(objectReader.withAttribute(any(), any())).thenReturn(objectReader);
		when(objectReader.readValue(ArgumentMatchers.<byte[]>any(), any())).thenThrow(IOException.class);
		when(objectMapper.reader()).thenReturn(objectReader);
		electionContextService = new ElectionContextService(objectMapper, ballotBoxService, electionEventService, electionContextRepository);

		final UncheckedIOException exceptionCcm = assertThrows(UncheckedIOException.class,
				() -> electionContextService.getCcmElectionPublicKeys(electionEventId));
		assertEquals(String.format("Failed to deserialize combined control component public keys. [electionEventId: %s]", electionEventId),
				exceptionCcm.getMessage());

		final UncheckedIOException exceptionCombined = assertThrows(UncheckedIOException.class,
				() -> electionContextService.getCombinedControlComponentPublicKeys(electionEventId));
		assertEquals(String.format("Failed to deserialize combined control component public keys. [electionEventId: %s]", electionEventId),
				exceptionCombined.getMessage());

		final UncheckedIOException exceptionEb = assertThrows(UncheckedIOException.class,
				() -> electionContextService.getElectoralBoardPublicKey(electionEventId));
		assertEquals(String.format("Failed to deserialize electoral board public key. [electionEventId: %s]", electionEventId),
				exceptionEb.getMessage());

		final UncheckedIOException exceptionEpk = assertThrows(UncheckedIOException.class,
				() -> electionContextService.getElectionPublicKey(electionEventId));
		assertEquals(String.format("Failed to deserialize election public key. [electionEventId: %s]", electionEventId),
				exceptionEpk.getMessage());

		final UncheckedIOException exceptionCcr = assertThrows(UncheckedIOException.class,
				() -> electionContextService.getChoiceReturnCodesEncryptionPublicKey(electionEventId));
		assertEquals(String.format("Failed to deserialize choice return codes encryption public key. [electionEventId: %s]", electionEventId),
				exceptionCcr.getMessage());
	}

	@Test
	@DisplayName("loading non existing ElectionEventContext throws IllegalStateException")
	void loadNonExistingThrows() {
		final String nonExistingElectionId = "e77dbe3c70874ea584c490a0c6ac0ca4";
		final IllegalStateException exceptionCcm = assertThrows(IllegalStateException.class,
				() -> electionContextService.getCcmElectionPublicKeys(nonExistingElectionId));
		assertEquals(String.format("Election context entity not found. [electionEventId: %s]", nonExistingElectionId),
				Throwables.getRootCause(exceptionCcm).getMessage());

		final IllegalStateException exceptionCombined = assertThrows(IllegalStateException.class,
				() -> electionContextService.getCombinedControlComponentPublicKeys(nonExistingElectionId));
		assertEquals(String.format("Election context entity not found. [electionEventId: %s]", nonExistingElectionId),
				Throwables.getRootCause(exceptionCombined).getMessage());

		final IllegalStateException exceptionEb = assertThrows(IllegalStateException.class,
				() -> electionContextService.getElectoralBoardPublicKey(nonExistingElectionId));
		assertEquals(String.format("Election context entity not found. [electionEventId: %s]", nonExistingElectionId),
				Throwables.getRootCause(exceptionEb).getMessage());

		final IllegalStateException exceptionEpk = assertThrows(IllegalStateException.class,
				() -> electionContextService.getElectionPublicKey(nonExistingElectionId));
		assertEquals(String.format("Election context entity not found. [electionEventId: %s]", nonExistingElectionId),
				Throwables.getRootCause(exceptionEpk).getMessage());

		final IllegalStateException exceptionCcr = assertThrows(IllegalStateException.class,
				() -> electionContextService.getChoiceReturnCodesEncryptionPublicKey(nonExistingElectionId));
		assertEquals(String.format("Election context entity not found. [electionEventId: %s]", nonExistingElectionId),
				Throwables.getRootCause(exceptionCcr).getMessage());
	}
}