/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@DisplayName("UploadController uploading")
class UploadControllerTest {

	private static final UUIDGenerator UUID_GENERATOR = UUIDGenerator.getInstance();

	private static UploadService uploadService;
	private static ElectionEventService electionEventService;
	private static UploadController uploadController;

	private String electionEventId;

	@BeforeAll
	static void setUpAll() {
		uploadService = mock(UploadService.class);
		electionEventService = mock(ElectionEventService.class);
		uploadController = new UploadController(uploadService, electionEventService);
	}

	@BeforeEach
	void setUp() {
		reset(uploadService, electionEventService);
		electionEventId = UUID_GENERATOR.generate();
	}

	@ParameterizedTest(name = "day {0} starts the {1} step")
	@CsvSource({
			"1, UPLOAD_CONFIGURATION_1",
			"2, UPLOAD_CONFIGURATION_2"
	})
	void validDay(final int day, final WorkflowStep expectedWorkflowStep) {
		when(electionEventService.findElectionEventId()).thenReturn(electionEventId);

		uploadController.upload(day);

		verify(uploadService).upload(electionEventId, expectedWorkflowStep);
	}

	@ParameterizedTest(name = "day {0} throws IllegalArgumentException")
	@ValueSource(ints = { Integer.MIN_VALUE, -1, 0, 3, Integer.MAX_VALUE })
	void invalidDay(final int day) {
		assertThrows(IllegalArgumentException.class, () -> uploadController.upload(day));

		verifyNoInteractions(uploadService, electionEventService);
	}

}
