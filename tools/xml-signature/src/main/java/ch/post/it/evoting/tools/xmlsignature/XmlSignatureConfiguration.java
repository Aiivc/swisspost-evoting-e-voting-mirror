/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsignature;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreFactory;
import ch.post.it.evoting.cryptoprimitives.utils.VerificationResult;
import ch.post.it.evoting.evotinglibraries.direct.trust.KeystoreValidator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.tools.xmlsignature.keystore.KeystoreRepository;

@Configuration
@ComponentScan("ch.post.it.evoting.tools.xmlsignature.keystore")
public class XmlSignatureConfiguration {

	private static final Logger LOGGER = LoggerFactory.getLogger(XmlSignatureConfiguration.class);

	@Value("${direct.trust.signingAlias:#{null}}")
	private Alias signingAlias;

	@Bean
	SignatureKeystore<Alias> keystoreService(
			final KeystoreRepository keystoreRepository) throws IOException {
		return SignatureKeystoreFactory.createSignatureKeystore(keystoreRepository.getKeyStore(), "PKCS12", keystoreRepository.getKeystorePassword(),
				keystore -> {
					final VerificationResult result = KeystoreValidator.validateKeystore(keystore, signingAlias);
					if (!result.isVerified()) {
						LOGGER.error("Keystore validation failed. [signingAlias: {}]", signingAlias != null ? signingAlias.get() : "");
						result.getErrorMessages().descendingIterator().forEachRemaining(LOGGER::error);
					}
					return result.isVerified();
				}, signingAlias != null ? signingAlias : Alias.CANTON);
	}
}
