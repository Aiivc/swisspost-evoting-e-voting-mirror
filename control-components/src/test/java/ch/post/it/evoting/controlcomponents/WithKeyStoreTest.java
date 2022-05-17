/*
 * Copyright 2022 by Swiss Post, Information Technology
 */
package ch.post.it.evoting.controlcomponents;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;

@SpringBootTest
@ContextConfiguration(initializers = WithKeyStoreTest.Initializer.class)
@ActiveProfiles("test")
public abstract class WithKeyStoreTest {

	@TempDir
	static Path tempKeystorePath;
	static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

		@Override
		public void initialize(final ConfigurableApplicationContext applicationContext) {

			final String keystoreLocation = tempKeystorePath.resolve("signing_keystore_test.jks").toString();
			final String keystorePasswordLocation = tempKeystorePath.resolve("signing_pw_test.txt").toString();

			Map<String, String> properties = new HashMap<>();
			properties.put("direct.trust.keystore.location", keystoreLocation);
			properties.put("direct.trust.keystore.password.location", keystorePasswordLocation);
			TestPropertyValues.of(properties).applyTo(applicationContext);

			KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, Alias.CONTROL_COMPONENT_1.get());
		}
	}
}
