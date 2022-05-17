/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service.crypto;

import javax.enterprise.inject.Produces;

import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricService;

/**
 * Produces a {@link SymmetricService}
 */
public class SymmetricServiceProducer {

	@Produces
	public SymmetricService getInstance() {
		return new SymmetricService();
	}
}
