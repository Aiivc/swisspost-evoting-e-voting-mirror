/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.evotinglibraries.domain.common.SafePasswordHolder;

class BoardPasswordHashServiceTest {

	private final SafePasswordHolder BOARD_PASSWORD_1 = new SafePasswordHolder("Password_LongBoardPassword1".toCharArray());
	private final SafePasswordHolder BOARD_PASSWORD_2 = new SafePasswordHolder("Password_LongBoardPassword2".toCharArray());
	private final ImmutableList<SafePasswordHolder> BOARD_PASSWORDS = ImmutableList.of(BOARD_PASSWORD_1, BOARD_PASSWORD_2);

	private static BoardPasswordHashService boardPasswordHashService;

	@BeforeAll
	static void setUpAll() {
		final Argon2Profile profile = Argon2Profile.TEST;
		final Argon2 argon2 = Argon2Factory.createArgon2(profile);
		boardPasswordHashService = new BoardPasswordHashService(argon2);
	}

	@Test
	void cyclicTest() {
		final ImmutableList<SafePasswordHolder> passwordsForHashing = BOARD_PASSWORDS.stream()
				.map(SafePasswordHolder::copy)
				.collect(toImmutableList());
		final ImmutableList<ImmutableByteArray> hashes = assertDoesNotThrow(() -> boardPasswordHashService.hashPasswords(passwordsForHashing));
		assertAll(
				() -> assertTrue(boardPasswordHashService.verifyPassword(BOARD_PASSWORD_1, hashes.get(0))),
				() -> assertTrue(boardPasswordHashService.verifyPassword(BOARD_PASSWORD_2, hashes.get(1)))
		);
	}

	@Nested
	class HashPasswords {
		@Test
		void hashPasswordsHappyPath() {
			final ImmutableList<ImmutableByteArray> hashes = assertDoesNotThrow(() -> boardPasswordHashService.hashPasswords(BOARD_PASSWORDS));
			assertEquals(2, hashes.size());
		}

		@Test
		void hashPasswordsNullPasswordsThrows() {
			assertThrows(NullPointerException.class, () -> boardPasswordHashService.hashPasswords(null));
		}
	}

	@Nested
	class VerifyPassword {

		@Test
		void verifyPasswordHappyPath() {
			final ImmutableList<SafePasswordHolder> passwordsForHashing = BOARD_PASSWORDS.stream().map(SafePasswordHolder::copy)
					.collect(toImmutableList());
			final ImmutableList<ImmutableByteArray> hashes = boardPasswordHashService.hashPasswords(passwordsForHashing);
			assertAll(
					() -> assertTrue(
							boardPasswordHashService.verifyPassword(BOARD_PASSWORD_1, hashes.get(0))),
					() -> assertTrue(
							boardPasswordHashService.verifyPassword(BOARD_PASSWORD_2, hashes.get(1)))
			);
		}

		@Test
		void verifyPasswordNullBoardMemberHashThrows() {
			assertThrows(NullPointerException.class, () -> boardPasswordHashService.verifyPassword(BOARD_PASSWORD_1, null));
		}

		@Test
		void verifyPasswordInvalidBoardMemberHashThrows() {
			final ImmutableList<ImmutableByteArray> hashes = boardPasswordHashService.hashPasswords(BOARD_PASSWORDS);
			final SafePasswordHolder invalidPassword = new SafePasswordHolder("invalid".toCharArray());
			final ImmutableByteArray passwordHash = hashes.get(0);
			assertFalse(boardPasswordHashService.verifyPassword(invalidPassword, passwordHash));
		}
	}

}
