/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

class AdminBoardHashesPayloadTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Base64 BASE_64 = BaseEncodingFactory.createBase64();
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private String adminBoardId;
	private List<byte[]> adminBoardHashes;
	private int threshold;
	private CryptoPrimitivesSignature signature;

	@BeforeEach
	void setup() {
		adminBoardId = RANDOM.genRandomString(ID_LENGTH, Base16Alphabet.getInstance());
		final int numberOfAdminBoardMembers = SECURE_RANDOM.nextInt(2, 5);
		final Alphabet base64Alphabet = Base64Alphabet.getInstance();
		adminBoardHashes = Stream.generate(() -> BASE_64.base64Decode(RANDOM.genRandomString(24, base64Alphabet))).limit(numberOfAdminBoardMembers)
				.toList();
		threshold = SECURE_RANDOM.nextInt(numberOfAdminBoardMembers) + 1;
		signature = new CryptoPrimitivesSignature(BASE_64.base64Decode(RANDOM.genRandomString(100, base64Alphabet)));
	}

	@Test
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> new AdminBoardHashesPayload(null, adminBoardHashes, threshold));
		assertThrows(NullPointerException.class, () -> new AdminBoardHashesPayload(adminBoardId, null, threshold));

		assertThrows(NullPointerException.class, () -> new AdminBoardHashesPayload(null, adminBoardHashes, threshold, signature));
		assertThrows(NullPointerException.class, () -> new AdminBoardHashesPayload(adminBoardId, null, threshold, signature));
		assertThrows(NullPointerException.class, () -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, threshold, null));
	}

	@Test
	void constructWithTooFewAdminBoardHashesThrows() {
		final List<byte[]> singleAdminBoardHash = adminBoardHashes.subList(0, 1);
		final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
				() -> new AdminBoardHashesPayload(adminBoardId, singleAdminBoardHash, 1));
		assertEquals("The AdminBoardHashesPayload must have at least two hashes.", Throwables.getRootCause(exception1).getMessage());

		final IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
				() -> new AdminBoardHashesPayload(adminBoardId, singleAdminBoardHash, 1, signature));
		assertEquals("The AdminBoardHashesPayload must have at least two hashes.", Throwables.getRootCause(exception2).getMessage());
	}

	@Test
	void constructWithThresholdOutOfBoundsThrows() {
		final int tooLargeThreshold = adminBoardHashes.size() + 1;
		final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
				() -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, 0));
		assertEquals("The threshold must be greater than 0 and smaller than or equal to the number of hashes.",
				Throwables.getRootCause(exception1).getMessage());

		final IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
				() -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, tooLargeThreshold, signature));
		assertEquals("The threshold must be greater than 0 and smaller than or equal to the number of hashes.",
				Throwables.getRootCause(exception2).getMessage());

		final IllegalArgumentException exception3 = assertThrows(IllegalArgumentException.class,
				() -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, 0));
		assertEquals("The threshold must be greater than 0 and smaller than or equal to the number of hashes.",
				Throwables.getRootCause(exception3).getMessage());

		final IllegalArgumentException exception4 = assertThrows(IllegalArgumentException.class,
				() -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, tooLargeThreshold, signature));
		assertEquals("The threshold must be greater than 0 and smaller than or equal to the number of hashes.",
				Throwables.getRootCause(exception4).getMessage());
	}

	@Test
	void constructWithValidArgumentsCreatesPayload() {
		final AdminBoardHashesPayload adminBoardHashesPayloadWithSignature = assertDoesNotThrow(
				() -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, threshold, signature));
		assertEquals(adminBoardId, adminBoardHashesPayloadWithSignature.getAdminBoardId());
		assertEquals(adminBoardHashes, adminBoardHashesPayloadWithSignature.getAdminBoardHashes());
		assertEquals(threshold, adminBoardHashesPayloadWithSignature.getThreshold());
		assertEquals(signature, adminBoardHashesPayloadWithSignature.getSignature());

		final AdminBoardHashesPayload adminBoardHashesPayload = assertDoesNotThrow(
				() -> new AdminBoardHashesPayload(adminBoardId, adminBoardHashes, threshold, signature));
		assertEquals(adminBoardId, adminBoardHashesPayload.getAdminBoardId());
		assertEquals(adminBoardHashes, adminBoardHashesPayload.getAdminBoardHashes());
		assertEquals(threshold, adminBoardHashesPayload.getThreshold());
	}
}
