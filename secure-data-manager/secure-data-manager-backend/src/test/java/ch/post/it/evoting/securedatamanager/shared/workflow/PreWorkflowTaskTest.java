/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("PreWorkflowTask")
class PreWorkflowTaskTest {

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new PreWorkflowTask<>(null));
			assertThrows(NullPointerException.class, () -> new PreWorkflowTask<>(null, _ -> {}));
			assertThrows(NullPointerException.class, () -> new PreWorkflowTask<>(() -> null, null));
		}
	}

	@Nested
	@DisplayName("failureAction")
	class FailureActionTest {

		@Test
		@DisplayName("returns a no-op action by default")
		void returnsNoOpByDefault() {
			final PreWorkflowTask<String> preWorkflowTask = new PreWorkflowTask<>(() -> "result");

			assertDoesNotThrow(() -> preWorkflowTask.failureAction().accept(new IllegalStateException()));
		}

		@Test
		@DisplayName("returns the provided action")
		void returnsProvidedAction() {
			final AtomicBoolean invoked = new AtomicBoolean(false);
			final PreWorkflowTask<String> preWorkflowTask = new PreWorkflowTask<>(() -> "result", _ -> invoked.set(true));

			preWorkflowTask.failureAction().accept(new IllegalStateException());

			assertTrue(invoked.get());
		}
	}

	@Test
	@DisplayName("run executes the pre-task and get returns its result")
	void runStoresResultReturnedByGet() {
		final PreWorkflowTask<String> preWorkflowTask = new PreWorkflowTask<>(() -> "result");

		preWorkflowTask.run();

		assertEquals("result", preWorkflowTask.get());
	}

	@Test
	@DisplayName("get before run throws IllegalStateException")
	void getBeforeRunThrows() {
		final PreWorkflowTask<String> preWorkflowTask = new PreWorkflowTask<>(() -> "result");

		assertThrows(IllegalStateException.class, preWorkflowTask::get);
	}
}
