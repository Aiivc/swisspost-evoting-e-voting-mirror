/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsigner;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreFactory;
import ch.post.it.evoting.tools.xmlsigner.keystore.KeyStoreValidator;
import ch.post.it.evoting.tools.xmlsigner.keystore.KeystoreRepository;

@Configuration
@PropertySource("application.properties")
public class SpringConfiguration {

	@Value("${direct.trust.keystore.location.config}")
	private String keystoreLocationConfig;
	@Value("${direct.trust.keystore.password.location.config}")
	private String keystorePasswordLocationConfig;

	@Bean
	public KeystoreRepository keystoreRepository() {
		return new KeystoreRepository(keystoreLocationConfig, keystorePasswordLocationConfig);
	}

	@Bean
	SignatureKeystore<Alias> keystoreServiceSdmConfig(final KeystoreRepository repository) throws
			IOException {
		final Alias sdmConfig = Alias.SDM_CONFIG;
		return SignatureKeystoreFactory.createSignatureKeystore(repository.getConfigKeyStore(), "PKCS12", repository.getConfigKeystorePassword(),
				keystore -> KeyStoreValidator.validateKeyStore(keystore, sdmConfig), sdmConfig);
	}
}
