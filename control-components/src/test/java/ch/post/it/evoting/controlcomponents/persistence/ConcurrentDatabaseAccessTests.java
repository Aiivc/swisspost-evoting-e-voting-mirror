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

import ch.post.it.evoting.controlcomponents.returncodes.domain.ComputedVerificationCard;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ComputedVerificationCardRepository;
import ch.post.it.evoting.controlcomponents.returncodes.domain.primarykey.ComputedVerificationCardPrimaryKey;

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
	ComputedVerificationCardRepository computedVerificationCardRepository;

	@AfterEach
	public void cleanUp() {
		computedVerificationCardRepository.deleteAll();
	}

	@RepeatedTest(5)
	void testPrimaryKeyViolation() throws InterruptedException {

		final int numThreads = 2;

		final String electionEventId = Strings.padEnd("", 32, '0');
		final String verificationCardSetId = Strings.padEnd("", 32, '0');

		final CountDownLatch checkLatch = new CountDownLatch(numThreads);
		final CountDownLatch saveLatch = new CountDownLatch(1);

		final ExecutorService executorService = Executors.newFixedThreadPool(numThreads, new CustomizableThreadFactory("lock-"));

		final CompletableFuture<?> saveFirst = CompletableFuture.runAsync(
				checkTogetherThenSaveFirst(checkLatch, saveLatch, electionEventId, verificationCardSetId),
				executorService);
		final CompletableFuture<?> saveSecond = CompletableFuture.runAsync(
				checkTogetherThenSaveSecond(checkLatch, saveLatch, electionEventId, verificationCardSetId),
				executorService);

		executorService.shutdown();
		final boolean normalTermination = executorService.awaitTermination(1, TimeUnit.SECONDS);
		assertTrue(normalTermination);

		assertFalse(saveFirst.isCompletedExceptionally());
		assertTrue(saveSecond.isCompletedExceptionally());

		final ComputedVerificationCardPrimaryKey id = new ComputedVerificationCardPrimaryKey(electionEventId, verificationCardSetId);
		final Optional<ComputedVerificationCard> optionalComputedVerificationCard = computedVerificationCardRepository.findById(id);
		assertTrue(optionalComputedVerificationCard.isPresent());
		assertEquals(0, optionalComputedVerificationCard.get().getConfirmationAttempts());

		final Throwable cause = getCause(saveSecond);
		assertInstanceOf(DataIntegrityViolationException.class, cause);
	}

	Runnable checkTogetherThenSaveFirst(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId, final String verificationCardSetId) {
		return () -> {
			final ComputedVerificationCardPrimaryKey primaryKey = new ComputedVerificationCardPrimaryKey(electionEventId, verificationCardSetId);

			if (!computedVerificationCardRepository.findById(primaryKey).isPresent()) {
				checkLatch.countDown();

				awaitWithRuntimeException(checkLatch, 1, TimeUnit.SECONDS);

				final ComputedVerificationCard entity = new ComputedVerificationCard(electionEventId, verificationCardSetId);
				computedVerificationCardRepository.save(entity);
				saveLatch.countDown();
			}
		};
	}

	Runnable checkTogetherThenSaveSecond(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId, final String verificationCardSetId) {
		return () -> {
			final ComputedVerificationCardPrimaryKey primaryKey = new ComputedVerificationCardPrimaryKey(electionEventId, verificationCardSetId);

			if (!computedVerificationCardRepository.findById(primaryKey).isPresent()) {
				checkLatch.countDown();

				awaitWithRuntimeException(checkLatch, 1, TimeUnit.SECONDS);
				awaitWithRuntimeException(saveLatch, 1, TimeUnit.SECONDS);

				final ComputedVerificationCard entity = new ComputedVerificationCard(electionEventId, verificationCardSetId);
				computedVerificationCardRepository.save(entity);
			}
		};
	}

	@RepeatedTest(5)
	void testOptimisticLockingException() throws InterruptedException {

		final String electionEventId = Strings.padEnd("", 32, '0');
		final String verificationCardSetId = Strings.padEnd("", 32, '0');

		final ComputedVerificationCard entity = new ComputedVerificationCard(electionEventId, verificationCardSetId);
		computedVerificationCardRepository.save(entity);

		final int numThreads = 2;
		final CountDownLatch getLatch = new CountDownLatch(numThreads);
		final CountDownLatch saveLatch = new CountDownLatch(1);

		final ExecutorService executorService = Executors.newFixedThreadPool(numThreads, new CustomizableThreadFactory("lock-"));

		final int firstUpdateValue = 1;
		final CompletableFuture<?> updateFirst = CompletableFuture.runAsync(
				getTogetherThenUpdateFirst(getLatch, saveLatch, electionEventId, verificationCardSetId, firstUpdateValue),
				executorService);
		final int secondUpdateValue = 2;
		final CompletableFuture<?> updateSecond = CompletableFuture.runAsync(
				getTogetherThenUpdateSecond(getLatch, saveLatch, electionEventId, verificationCardSetId, secondUpdateValue),
				executorService);

		executorService.shutdown();
		final boolean normalTermination = executorService.awaitTermination(1, TimeUnit.SECONDS);
		assertTrue(normalTermination);

		assertFalse(updateFirst.isCompletedExceptionally());
		assertTrue(updateSecond.isCompletedExceptionally());

		final ComputedVerificationCardPrimaryKey id = new ComputedVerificationCardPrimaryKey(electionEventId, verificationCardSetId);
		final Optional<ComputedVerificationCard> optionalComputedVerificationCard = computedVerificationCardRepository.findById(id);
		assertTrue(optionalComputedVerificationCard.isPresent());
		assertEquals(firstUpdateValue, optionalComputedVerificationCard.get().getConfirmationAttempts());

		final Throwable cause = getCause(updateSecond);
		assertInstanceOf(OptimisticLockingFailureException.class, cause);
	}

	Runnable getTogetherThenUpdateFirst(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId, final String verificationCardSetId,
			final int updateValue) {
		return () -> {
			final ComputedVerificationCardPrimaryKey primaryKey = new ComputedVerificationCardPrimaryKey(electionEventId, verificationCardSetId);
			final Optional<ComputedVerificationCard> optionalComputedVerificationCard = computedVerificationCardRepository.findById(primaryKey);
			if (optionalComputedVerificationCard.isPresent()) {
				final ComputedVerificationCard computedVerificationCard = optionalComputedVerificationCard.get();
				checkLatch.countDown();

				awaitWithRuntimeException(checkLatch, 1, TimeUnit.SECONDS);

				computedVerificationCard.setConfirmationAttempts(updateValue);
				computedVerificationCardRepository.save(computedVerificationCard);
				saveLatch.countDown();
			}
		};
	}

	Runnable getTogetherThenUpdateSecond(final CountDownLatch checkLatch, final CountDownLatch saveLatch, final String electionEventId, final String verificationCardSetId,
			final int updateValue) {
		return () -> {
			final ComputedVerificationCardPrimaryKey primaryKey = new ComputedVerificationCardPrimaryKey(electionEventId, verificationCardSetId);
			final Optional<ComputedVerificationCard> optionalComputedVerificationCard = computedVerificationCardRepository.findById(primaryKey);
			if (optionalComputedVerificationCard.isPresent()) {
				final ComputedVerificationCard computedVerificationCard = optionalComputedVerificationCard.get();
				checkLatch.countDown();

				awaitWithRuntimeException(checkLatch, 1, TimeUnit.SECONDS);
				awaitWithRuntimeException(saveLatch, 1, TimeUnit.SECONDS);

				computedVerificationCard.setConfirmationAttempts(updateValue);
				computedVerificationCardRepository.save(computedVerificationCard);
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

	void awaitWithRuntimeException(final CountDownLatch countDownLatch, final long timeout, final TimeUnit unit) {
		final boolean awaited;
		try {
			awaited = countDownLatch.await(timeout, unit);
		} catch (final InterruptedException e) {
			throw new IllegalStateException("We should not reach this state.");
		}
		if (!awaited) {
			throw new IllegalStateException("Timeout for countDownLatch.");
		}
	}

}