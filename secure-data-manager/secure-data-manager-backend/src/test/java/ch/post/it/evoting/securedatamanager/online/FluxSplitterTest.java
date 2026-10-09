/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.LongSupplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import reactor.core.publisher.Flux;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@DisplayName("FluxSplitter splitting a flux with")
class FluxSplitterTest {

	private static final long MAX_SIZE = 25L;

	@ParameterizedTest(name = "{0} elements of {1} bytes and a maximum size of {2} bytes gives batches of {3} elements")
	@CsvSource({
			"7, 10, 25, '3,3,1'",
			"6, 10, 25, '3,3'",
			"5, 30, 25, '1,1,1,1,1'",
			"4, 10, 100, '4'",
			"1, 10, 25, '1'"
	})
	void elementsGivesExpectedBatches(final int elementCount, final long elementSize, final long maxSize, final String expectedBatchSizes) {
		final List<ImmutableList<Integer>> batches = FluxSplitter.splitFluxBySize(Flux.range(0, elementCount), () -> elementSize, maxSize)
				.collectList()
				.block();

		final List<Integer> expectedSizes = Arrays.stream(expectedBatchSizes.split(",")).map(Integer::parseInt).toList();

		int nextElement = 0;
		final List<List<Integer>> expectedBatches = new ArrayList<>();
		for (final int batchSize : expectedSizes) {
			final List<Integer> batch = new ArrayList<>();
			for (int i = 0; i < batchSize; i++) {
				batch.add(nextElement++);
			}
			expectedBatches.add(batch);
		}

		assertEquals(expectedBatches, batches.stream().map(batch -> batch.stream().toList()).toList());
	}

	@Test
	@DisplayName("no element gives no batch")
	void noElementGivesNoBatch() {
		final List<ImmutableList<Integer>> batches = FluxSplitter.splitFluxBySize(Flux.<Integer>empty(), () -> 10L, MAX_SIZE)
				.collectList()
				.block();

		assertEquals(List.of(), batches);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void nullParams() {
		assertAll(
				() -> assertThrowsExactly(NullPointerException.class, () -> FluxSplitter.splitFluxBySize(null, () -> 10L, MAX_SIZE)),
				() -> assertThrowsExactly(NullPointerException.class, () -> FluxSplitter.splitFluxBySize(Flux.range(0, 1), null, MAX_SIZE))
		);
	}

	@ParameterizedTest(name = "a maximum size of {0} bytes throws IllegalArgumentException")
	@CsvSource({ "0", "-1" })
	void nonPositiveMaxSizeThrows(final long maxSize) {
		final Flux<Integer> flux = Flux.range(0, 1);
		final LongSupplier elementSizeSupplier = () -> 10L;

		final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
				() -> FluxSplitter.splitFluxBySize(flux, elementSizeSupplier, maxSize));

		assertEquals("The maximum size must be strictly positive. [maxSize: %s]".formatted(maxSize), exception.getMessage());
	}

}
