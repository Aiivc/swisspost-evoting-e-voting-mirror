/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsignature;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.direct.trust.SignatureKeystoreFactory;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.tools.xmlsignature.keystore.KeystoreRepository;

@Configuration
@ComponentScan("ch.post.it.evoting.tools.xmlsignature.keystore")
public class XmlSignatureConfiguration {

	@Value("${direct.trust.signingAlias:#{null}}")
	private Alias signingAlias;

	@Bean
	SignatureKeystore<Alias> keystoreService(
			final KeystoreRepository keystoreRepository) throws IOException {
		return SignatureKeystoreFactory.createSignatureKeystore(keystoreRepository.getKeyStore(), keystoreRepository.getKeystorePassword(),
				signingAlias != null ? signingAlias : Alias.CANTON);
	}
}
