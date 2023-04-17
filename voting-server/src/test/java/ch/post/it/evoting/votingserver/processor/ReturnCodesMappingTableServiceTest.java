/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

@DisplayName("ReturnCodesMappingTableService")
class ReturnCodesMappingTableServiceTest {

	private static final ObjectMapper objectMapper = spy(DomainObjectMapper.getNewInstance());
	private static final VerificationCardSetService verificationCardSetService = mock(VerificationCardSetService.class);
	private static final ReturnCodesMappingTableRepository returnCodesMappingTableRepository = mock(ReturnCodesMappingTableRepository.class);

	private static ReturnCodesMappingTableService returnCodesMappingTableService;
	private static SetupComponentCMTablePayload setupComponentCMTablePayload;
	private static String electionEventId;
	private static String verificationCardSetId;

	@BeforeAll
	static void setUpAll() throws IOException {
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final URL returnCodesMappingTableUrl = ReturnCodesMappingTableServiceTest.class.getResource(
				"/processor/returnCodesMappingTableServiceTest/setupComponentCMtablePayload.json");
		setupComponentCMTablePayload = mapper.readValue(returnCodesMappingTableUrl, SetupComponentCMTablePayload.class);

		electionEventId = setupComponentCMTablePayload.getElectionEventId();
		verificationCardSetId = setupComponentCMTablePayload.getVerificationCardSetId();
		returnCodesMappingTableService = new ReturnCodesMappingTableService(objectMapper, verificationCardSetService,
				returnCodesMappingTableRepository);
	}

	@AfterEach
	void tearDown() {
		reset(objectMapper, verificationCardSetService, returnCodesMappingTableRepository);
	}

	@Test
	@DisplayName("Saving with null parameters throws NullPointerException")
	void savingNullThrows() {
		assertThrows(NullPointerException.class, () -> returnCodesMappingTableService.saveReturnCodesMappingTable(null));
	}

	@Test
	@DisplayName("Failed serialization of a return codes mapping table throws UncheckedIOException")
	void savingReturnCodesMappingTableFailedToSerializeThrows() throws JsonProcessingException {
		when(objectMapper.writeValueAsBytes(any())).thenThrow(JsonProcessingException.class);

		final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
				() -> returnCodesMappingTableService.saveReturnCodesMappingTable(setupComponentCMTablePayload));
		final String expectedMessage = String.format(
				"Failed to serialize return codes mapping table. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
				verificationCardSetId);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("Saving a valid return codes mapping table does not throw")
	void savingValidReturnCodesMappingTableDoesNotThrow() {
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity();
		when(verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId)).thenReturn(verificationCardSetEntity);

		assertDoesNotThrow(() -> returnCodesMappingTableService.saveReturnCodesMappingTable(setupComponentCMTablePayload));
		verify(returnCodesMappingTableRepository, times(1)).save(any());
	}

	@Test
	@DisplayName("Retrieving a return code mapping table with an invalid verification card set id throws")
	void retrievingInvalidVerificationCardSetThrows() {
		assertThrows(NullPointerException.class, () -> returnCodesMappingTableService.getReturnCodesMappingTable(null));
		assertThrows(FailedValidationException.class, () -> returnCodesMappingTableService.getReturnCodesMappingTable("123"));
	}

	@Test
	@DisplayName("Retrieving not saved return code mapping table throws")
	void retrievingNotSavedReturnCodesMappingTableThrows() {
		assertThrows(IllegalStateException.class,
				() -> returnCodesMappingTableService.getReturnCodesMappingTable("abcdef0123456789abcdef0123456789"));
	}

	@Test
	@DisplayName("Retrieving a saved return code mapping table does not throw")
	void retrievingSavedReturnCodesMappingTableDoesNotThrow() throws JsonProcessingException {
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity();
		final ReturnCodesMappingTableEntity returnCodesMappingTableEntity = new ReturnCodesMappingTableEntity(verificationCardSetEntity,
				objectMapper.writeValueAsBytes(setupComponentCMTablePayload.getReturnCodesMappingTable()));
		when(returnCodesMappingTableRepository.findById(verificationCardSetId)).thenReturn(Optional.of(returnCodesMappingTableEntity));

		assertDoesNotThrow(() -> returnCodesMappingTableService.getReturnCodesMappingTable(verificationCardSetId));
		verify(returnCodesMappingTableRepository, times(1)).findById(any());
	}
}
