/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("TaskProgressTracker")
class TaskProgressStateTrackerTest {

	private static final Random random = new Random();

	@Nested
	@DisplayName("constructor with")
	class Constructor {

		@Test
		@DisplayName("valid total items does not throw")
		void validTotalItems() {
			final int totalItems = random.nextInt(100) + 1;
			assertDoesNotThrow(() -> new TaskProgressTracker(totalItems));
		}

		@Test
		@DisplayName("zero total items throws IllegalArgumentException")
		void zeroTotalItems() {
			assertThrows(IllegalArgumentException.class, () -> new TaskProgressTracker(0));
		}

		@Test
		@DisplayName("negative total items throws IllegalArgumentException")
		void negativeTotalItems() {
			assertThrows(IllegalArgumentException.class, () -> new TaskProgressTracker(-1));
		}
	}

	@Nested
	@DisplayName("getProgress")
	class GetProgress {

		@Test
		@DisplayName("initially returns zero percent and no ETA")
		void initialProgress() {
			final int totalItems = 10;
			final TaskProgressTracker tracker = new TaskProgressTracker(totalItems);

			final TaskProgressState progress = tracker.getProgress();

			assertEquals(0, progress.percentComplete());
			assertEquals(-1, progress.estimatedRemainingMillis());
			assertEquals(0, progress.completedItems());
			assertEquals(totalItems, progress.totalItems());
		}

		@Test
		@DisplayName("returns correct percentage after increments")
		void percentageAfterIncrements() {
			final int totalItems = 20;
			final TaskProgressTracker tracker = new TaskProgressTracker(totalItems);

			for (int i = 0; i < 10; i++) {
				tracker.incrementCompleted();
			}

			final TaskProgressState progress = tracker.getProgress();

			assertEquals(50, progress.percentComplete());
			assertEquals(10, progress.completedItems());
			assertEquals(totalItems, progress.totalItems());
		}

		@Test
		@DisplayName("returns 100 percent when all items completed")
		void allCompleted() {
			final int totalItems = 5;
			final TaskProgressTracker tracker = new TaskProgressTracker(totalItems);

			for (int i = 0; i < totalItems; i++) {
				tracker.incrementCompleted();
			}

			final TaskProgressState progress = tracker.getProgress();

			assertEquals(100, progress.percentComplete());
			assertEquals(totalItems, progress.completedItems());
			assertEquals(totalItems, progress.totalItems());
		}

		@Test
		@DisplayName("estimated remaining millis is non-negative after first increment")
		void estimatedRemainingAfterIncrement() {
			final int totalItems = 10;
			final TaskProgressTracker tracker = new TaskProgressTracker(totalItems);

			tracker.incrementCompleted();

			final TaskProgressState progress = tracker.getProgress();

			assertTrue(progress.estimatedRemainingMillis() >= 0);
		}
	}
}
