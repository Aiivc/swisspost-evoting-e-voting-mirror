/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service.crypto;

import java.io.IOException;

import javax.enterprise.inject.Produces;
import javax.inject.Inject;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;

/**
 * Produces a {@link SignatureKeystoreService} loaded with keystore.
 */
public class SignatureKeystoreServiceProducer {

	@Inject
	private KeystoreRepository repository;

	@Inject
	private HashService hashService;

	@Produces
	public SignatureKeystoreService<Alias> getInstance() throws IOException {
		return new SignatureKeystoreService<>(repository.getKeyStore(), "JKS", repository.getKeystorePassword(),
				keystore -> KeyStoreValidator.validateKeyStore(keystore, repository.getKeystoreAlias()), repository.getKeystoreAlias(), hashService);
	}
}
