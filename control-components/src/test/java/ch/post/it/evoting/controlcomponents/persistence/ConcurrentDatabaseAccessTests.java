/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.test.context.ActiveProfiles;

import com.google.common.base.Strings;

import ch.post.it.evoting.controlcomponents.voting.VerificationCardStateEntity;
import ch.post.it.evoting.controlcomponents.voting.VerificationCardStateEntityRepository;
import ch.post.it.evoting.controlcomponents.voting.VerificationCardStatePrimaryKey;

/**
 * These test are here to simulate multiple JVMs accessing the same shared resources on the database. This is the case when the control components are
 * replicated over multiple machines with the same service logic. The first tests whether two simultaneous insert leads to the second one overwriting
 * the first. Without optimistic locking JPA save becomes an insert or update so the second transaction to go through overwrites the first. We saw
 * this bug in testing. The second test is to make sure that two simultaneous updates to the same record are atomic, ie doesn't lead to an
 * inconsistent state. Optimistic locking put in place guarantees that.
 */
@SpringBootTest
@ActiveProfiles("test")
class ConcurrentDatabaseAccessTests {

	@Autowired
	VerificationCardStateEntityRepository verificationCardStateEntityRepository;

	@AfterEach
	public void cleanUp() {
		verificationCardStateEntityRepository.deleteAll();
	}

	@RepeatedTest(5)
	void testPrimaryKeyViolation() throws InterruptedException {

		final int numThreads = 2;

		final String electionEventId = Strings.padEnd("", 32, '0');
		final String verificationCardSetId = Strings.padEnd("", 32, '0');
		final String verificationCardId = Strings.padEnd("", 32, '0');

		final CountDownLatch checkLatch = new CountDownLatch(numThreads);
		final CountDownLatch saveLatch = new CountDownLatch(1);

		final ExecutorService executorService = Executors.newFixedThreadPool(numThreads, new CustomizableThreadFactory("lock-"));

		final CompletableFuture<?> saveFirst = CompletableFuture.runAsync(
				checkTogetherThenSaveFirst(checkLatch, saveLatch, electionEventId, verificationCardSetId, verificationCardId),
				executorService);
		final CompletableFuture<?> saveSecond = CompletableFuture.runAsync(
				checkTogetherThenSaveSecond(checkLatch, saveLatch, electionEventId, verificationCardSetId, verificationCardId),
				executorService);

		executorService.shutdown();
		final boolean normalTermination = executorService.awaitTermination(1, TimeUnit.SECONDS);
		assertTrue(normalTermination);

		assertFalse(saveFirst.isCompletedExceptionally());
		assertTrue(saveSecond.isCompletedExceptionally());

		final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId, verificationCardId);
		final Optional<VerificationCardStateEntity> optionalVerificationCardState = verificationCardStateEntityRepository.findById(id);
		assertTrue(optionalVerificationCardState.isPresent());
		assertEquals(0, optionalVerificationCardState.get().getConfirmationAttempts());

		final Throwable cause = getCause(saveSecond);
		assertInstanceOf(DataIntegrityViolationException.class, cause);
	}

	Runnable checkTogetherThenSaveFirst(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId,
			final String verificationCardSetId, final String verificationCardId) {
		return () -> {
			final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId,
					verificationCardId);

			if (!verificationCardStateEntityRepository.findById(id).isPresent()) {
				checkLatch.countDown();

				awaitOneSecondWithRuntimeException(checkLatch);

				final VerificationCardStateEntity entity = new VerificationCardStateEntity(electionEventId, verificationCardSetId,
						verificationCardId);
				verificationCardStateEntityRepository.save(entity);
				saveLatch.countDown();
			}
		};
	}

	Runnable checkTogetherThenSaveSecond(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId,
			final String verificationCardSetId, final String verificationCardId) {
		return () -> {
			final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId,
					verificationCardId);

			if (!verificationCardStateEntityRepository.findById(id).isPresent()) {
				checkLatch.countDown();

				awaitOneSecondWithRuntimeException(checkLatch);
				awaitOneSecondWithRuntimeException(saveLatch);

				final VerificationCardStateEntity entity = new VerificationCardStateEntity(electionEventId, verificationCardSetId,
						verificationCardId);
				verificationCardStateEntityRepository.save(entity);
			}
		};
	}

	@RepeatedTest(5)
	void testOptimisticLockingException() throws InterruptedException {

		final String electionEventId = Strings.padEnd("", 32, '0');
		final String verificationCardSetId = Strings.padEnd("", 32, '0');
		final String verificationCardId = Strings.padEnd("", 32, '0');

		final VerificationCardStateEntity entity = new VerificationCardStateEntity(electionEventId, verificationCardSetId, verificationCardId);
		verificationCardStateEntityRepository.save(entity);

		final int numThreads = 2;
		final CountDownLatch getLatch = new CountDownLatch(numThreads);
		final CountDownLatch saveLatch = new CountDownLatch(1);

		final ExecutorService executorService = Executors.newFixedThreadPool(numThreads, new CustomizableThreadFactory("lock-"));

		final int firstUpdateValue = 1;
		final CompletableFuture<?> updateFirst = CompletableFuture.runAsync(
				getTogetherThenUpdateFirst(getLatch, saveLatch, electionEventId, verificationCardSetId, verificationCardId),
				executorService);
		final CompletableFuture<?> updateSecond = CompletableFuture.runAsync(
				getTogetherThenUpdateSecond(getLatch, saveLatch, electionEventId, verificationCardSetId, verificationCardId),
				executorService);

		executorService.shutdown();
		final boolean normalTermination = executorService.awaitTermination(1, TimeUnit.SECONDS);
		assertTrue(normalTermination);

		assertFalse(updateFirst.isCompletedExceptionally());
		assertTrue(updateSecond.isCompletedExceptionally());

		final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId, verificationCardId);
		final Optional<VerificationCardStateEntity> optionalVerificationCardState = verificationCardStateEntityRepository.findById(id);
		assertTrue(optionalVerificationCardState.isPresent());
		assertEquals(firstUpdateValue, optionalVerificationCardState.get().getConfirmationAttempts());

		final Throwable cause = getCause(updateSecond);
		assertInstanceOf(OptimisticLockingFailureException.class, cause);
	}

	Runnable getTogetherThenUpdateFirst(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId,
			final String verificationCardSetId, final String verificationCardId) {

		return () -> {
			final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId,
					verificationCardId);
			final Optional<VerificationCardStateEntity> optionalVerificationCardState = verificationCardStateEntityRepository.findById(id);
			if (optionalVerificationCardState.isPresent()) {
				final VerificationCardStateEntity verificationCardState = optionalVerificationCardState.get();
				checkLatch.countDown();

				awaitOneSecondWithRuntimeException(checkLatch);

				verificationCardState.setConfirmationAttempts(1);
				verificationCardStateEntityRepository.save(verificationCardState);
				saveLatch.countDown();
			}
		};
	}

	Runnable getTogetherThenUpdateSecond(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId,
			final String verificationCardSetId, final String verificationCardId) {

		return () -> {
			final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId,
					verificationCardId);
			final Optional<VerificationCardStateEntity> optionalVerificationCardState = verificationCardStateEntityRepository.findById(id);
			if (optionalVerificationCardState.isPresent()) {
				final VerificationCardStateEntity verificationCardState = optionalVerificationCardState.get();
				checkLatch.countDown();

				awaitOneSecondWithRuntimeException(checkLatch);
				awaitOneSecondWithRuntimeException(saveLatch);

				verificationCardState.setConfirmationAttempts(2);
				verificationCardStateEntityRepository.save(verificationCardState);
			}
		};
	}

	private Throwable getCause(final CompletableFuture<?> future) throws InterruptedException {
		assert (future.isCompletedExceptionally());
		try {
			future.get();
		} catch (final ExecutionException e) {
			return e.getCause();
		}
		throw new IllegalStateException("Shouldn't reach this state.");
	}

	void awaitOneSecondWithRuntimeException(final CountDownLatch countDownLatch) {
		awaitWithRuntimeException(countDownLatch, 1);
	}

	void awaitWithRuntimeException(final CountDownLatch countDownLatch, int timeout) {
		final boolean awaited;
		try {
			awaited = countDownLatch.await(timeout, TimeUnit.SECONDS);
		} catch (final InterruptedException e) {
			throw new IllegalStateException("We should not reach this state.");
		}
		if (!awaited) {
			throw new IllegalStateException("Timeout for countDownLatch.");
		}
	}

}