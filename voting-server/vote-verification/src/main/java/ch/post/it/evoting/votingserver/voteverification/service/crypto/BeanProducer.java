/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service.crypto;

import javax.enterprise.context.Dependent;
import javax.enterprise.inject.Produces;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;

@Dependent
public class BeanProducer {

	@Produces
	public ObjectMapper getInstance() {
		return DomainObjectMapper.getNewInstance();
	}

	@Produces
	public Random getRandom() {
		return new RandomService();
	}

}
