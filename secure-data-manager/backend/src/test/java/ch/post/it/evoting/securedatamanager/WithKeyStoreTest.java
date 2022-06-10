/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;

@SpringBootTest
@ContextConfiguration(initializers = WithKeyStoreTest.Initializer.class)
public abstract class WithKeyStoreTest {

	@TempDir
	static Path tempKeystorePath;

	static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

		@Override
		public void initialize(final ConfigurableApplicationContext applicationContext) {
			createSdmKeystore("config", applicationContext, Alias.SDM_CONFIG);
			createSdmKeystore("tally", applicationContext, Alias.SDM_TALLY);
		}

		private void createSdmKeystore(String directoryName, ConfigurableApplicationContext applicationContext, Alias alias) {
			try {
				Files.createDirectories(tempKeystorePath.resolve(directoryName));
			} catch (IOException e) {
				throw new RuntimeException(e);
			}

			final String keystoreLocation = tempKeystorePath.resolve(directoryName).resolve("signing_keystore_test.jks").toString();
			final String keystorePasswordLocation = tempKeystorePath.resolve(directoryName).resolve("signing_pw_test.txt").toString();

			Map<String, String> properties = new HashMap<>();
			properties.put("direct.trust.keystore.location." + directoryName, keystoreLocation);
			properties.put("direct.trust.keystore.password.location." + directoryName, keystorePasswordLocation);
			TestPropertyValues.of(properties).applyTo(applicationContext);

			KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, alias.get());
		}
	}
}
