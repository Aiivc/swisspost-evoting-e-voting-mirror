/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("WorkflowStep getting the upload configuration step for")
class WorkflowStepTest {

	@Test
	@DisplayName("day 1 returns the first upload configuration step")
	void firstDay() {
		assertEquals(WorkflowStep.UPLOAD_CONFIGURATION_1, WorkflowStep.getUploadConfigurationStep(1));
	}

	@Test
	@DisplayName("day 2 returns the second upload configuration step")
	void secondDay() {
		assertEquals(WorkflowStep.UPLOAD_CONFIGURATION_2, WorkflowStep.getUploadConfigurationStep(2));
	}

	@ParameterizedTest(name = "day {0} throws IllegalArgumentException")
	@ValueSource(ints = { Integer.MIN_VALUE, -1, 0, 3, Integer.MAX_VALUE })
	void invalidDay(final int day) {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> WorkflowStep.getUploadConfigurationStep(day));

		assertTrue(exception.getMessage().contains("[day: %s]".formatted(day)));
	}

}
