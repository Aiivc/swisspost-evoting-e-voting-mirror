/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KeystoreRepositoryTest {

	private static final String KEYSTORE_CONTENT_CONFIG = "keystore-content-config";
	private static final String KEYSTORE_PASSWORD_CONTENT_CONFIG = "keystore-password-content-config";
	private static final String KEYSTORE_CONTENT_TALLY = "keystore-content-tally";
	private static final String KEYSTORE_PASSWORD_CONTENT_TALLY = "keystore-password-content-tally";

	@TempDir
	static Path tempKeystorePath;

	static KeystoreRepository keystoreRepository;

	@BeforeAll
	static void setUp() {

		final String keystoreLocationConfig = tempKeystorePath.resolve("signing_keystore_test_config.p12").toString();
		final String keystorePasswordLocationConfig = tempKeystorePath.resolve("signing_pw_test_config.txt").toString();
		final String keystoreLocationTally = tempKeystorePath.resolve("signing_keystore_test_tally.p12").toString();
		final String keystorePasswordLocationTally = tempKeystorePath.resolve("signing_pw_test_tally.txt").toString();

		try {
			Files.writeString(Paths.get(keystoreLocationConfig), KEYSTORE_CONTENT_CONFIG);
			Files.writeString(Paths.get(keystorePasswordLocationConfig), KEYSTORE_PASSWORD_CONTENT_CONFIG);
			Files.writeString(Paths.get(keystoreLocationTally), KEYSTORE_CONTENT_TALLY);
			Files.writeString(Paths.get(keystorePasswordLocationTally), KEYSTORE_PASSWORD_CONTENT_TALLY);
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}

		keystoreRepository = new KeystoreRepository(keystoreLocationConfig, keystorePasswordLocationConfig, keystoreLocationTally,
				keystorePasswordLocationTally);
	}

	@Test
	void testGetKeyStore() throws IOException {
		// given

		// when
		final String keyStoreContentConfig = new String(keystoreRepository.getConfigKeyStore().readAllBytes(), StandardCharsets.UTF_8);
		final String keyStoreContentTally = new String(keystoreRepository.getTallyKeyStore().readAllBytes(), StandardCharsets.UTF_8);

		// then
		assertEquals(KEYSTORE_CONTENT_CONFIG, keyStoreContentConfig);
		assertEquals(KEYSTORE_CONTENT_TALLY, keyStoreContentTally);
	}

	@Test
	void testGetKeystorePassword() throws IOException {
		// given

		// when
		final char[] passwordContentConfig = keystoreRepository.getConfigKeystorePassword();
		final char[] passwordContentTally = keystoreRepository.getTallyKeystorePassword();

		// then
		assertArrayEquals(KEYSTORE_PASSWORD_CONTENT_CONFIG.toCharArray(), passwordContentConfig);
		assertArrayEquals(KEYSTORE_PASSWORD_CONTENT_TALLY.toCharArray(), passwordContentTally);
	}
}
