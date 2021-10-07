/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.mixing.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.mixnet.ObjectMapperMixnetConfig;

@Configuration
public class TestConfig {

	@Bean
	ObjectMapper objectMapper() {
		return ObjectMapperMixnetConfig.getNewInstance();
	}

	@Bean
	HashService hashService() {
		return new HashService();
	}
}
