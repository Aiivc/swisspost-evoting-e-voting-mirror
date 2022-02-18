/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import java.time.Duration;

import org.awaitility.Awaitility;
import org.awaitility.Durations;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class KeysContainerTest {
	private static final Object KEYS = new Object();

	@Test
	void testIsExpired() {
		KeysContainer container = new KeysContainer(KEYS, Duration.ofMillis(500));
		Assertions.assertFalse(container.isExpired());

		Awaitility.await().atMost(Durations.ONE_SECOND).untilAsserted(() -> Assertions.assertTrue(container.isExpired()));

		container.getKeys();
		Assertions.assertFalse(container.isExpired());

		Awaitility.await().atMost(Durations.ONE_SECOND).untilAsserted(() -> Assertions.assertTrue(container.isExpired()));
	}

	@Test
	void testGetKeys() {
		KeysContainer container = new KeysContainer(KEYS, Duration.ofSeconds(1));
		Assertions.assertEquals(KEYS, container.getKeys());
	}
}
