/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URL;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

@DisplayName("ReturnCodesMappingTableService")
class ReturnCodesMappingTableServiceTest {

	private static final ObjectMapper objectMapper = spy(DomainObjectMapper.getNewInstance());
	private static final VerificationCardSetService verificationCardSetService = mock(VerificationCardSetService.class);
	private static final ReturnCodesMappingTableRepository returnCodesMappingTableEntryRepository = mock(
			ReturnCodesMappingTableRepository.class);

	private static ReturnCodesMappingTableService returnCodesMappingTableService;
	private static SetupComponentCMTablePayload setupComponentCMTablePayload;
	private static String verificationCardSetId;

	@BeforeAll
	static void setUpAll() throws IOException {
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final URL returnCodesMappingTableUrl = ReturnCodesMappingTableServiceTest.class.getResource(
				"/processor/returnCodesMappingTableServiceTest/setupComponentCMTablePayload.0.json");
		setupComponentCMTablePayload = mapper.readValue(returnCodesMappingTableUrl, SetupComponentCMTablePayload.class);

		verificationCardSetId = setupComponentCMTablePayload.getVerificationCardSetId();
		returnCodesMappingTableService = new ReturnCodesMappingTableService(verificationCardSetService, returnCodesMappingTableEntryRepository, 2);
	}

	@AfterEach
	void tearDown() {
		reset(objectMapper, verificationCardSetService, returnCodesMappingTableEntryRepository);
	}

	@Test
	@DisplayName("Saving with null parameters throws NullPointerException")
	void savingNullThrows() {
		assertThrows(NullPointerException.class, () -> returnCodesMappingTableService.saveReturnCodesMappingTable(null));
	}

	@Test
	@Disabled
	@DisplayName("Saving a valid return codes mapping table does not throw")
	void savingValidReturnCodesMappingTableDoesNotThrow() {
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity();
		when(verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId)).thenReturn(verificationCardSetEntity);

		assertDoesNotThrow(() -> returnCodesMappingTableService.saveReturnCodesMappingTable(setupComponentCMTablePayload));
		verify(returnCodesMappingTableEntryRepository, times(130)).saveAll(any());
	}

}
