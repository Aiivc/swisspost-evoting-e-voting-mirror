/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public class FluxSplitter {

	private static final Logger LOGGER = LoggerFactory.getLogger(FluxSplitter.class);

	private FluxSplitter() {
		// Avoid instantiation.
	}

	/**
	 * Splits the given flux into batches of elements, cutting a batch as soon as its accumulated size exceeds {@code maxSize}. A batch always
	 * contains at least one element, even if this single element is bigger than {@code maxSize}.
	 *
	 * @param flux                the flux to split. Must be non-null.
	 * @param elementSizeSupplier the supplier giving the size in bytes of an element of the flux. Must be non-null.
	 * @param maxSize             the maximum accumulated size in bytes of a batch. Must be strictly positive.
	 * @param <T>                 the type of the elements of the flux.
	 * @return a flux of batches of elements.
	 * @throws NullPointerException     if {@code flux} or {@code elementSizeSupplier} is {@code null}.
	 * @throws IllegalArgumentException if {@code maxSize} is not strictly positive.
	 */
	public static <T> Flux<ImmutableList<T>> splitFluxBySize(final Flux<T> flux, final LongSupplier elementSizeSupplier, final long maxSize) {
		checkNotNull(flux);
		checkNotNull(elementSizeSupplier);
		checkArgument(maxSize > 0, "The maximum size must be strictly positive. [maxSize: %s]", maxSize);

		final AtomicLong consumedBytes = new AtomicLong(0);

		return flux.bufferUntil(_ -> {
			final long actualConsumption = consumedBytes.addAndGet(elementSizeSupplier.getAsLong());
			if (actualConsumption > maxSize) {
				LOGGER.debug("Size limit reached, cutting the flux after this element [actualConsumption: {}, limit: {}]", actualConsumption,
						maxSize);
				consumedBytes.set(0);
				return true;
			}
			return false;
		}, false).map(ImmutableList::from);
	}

}
