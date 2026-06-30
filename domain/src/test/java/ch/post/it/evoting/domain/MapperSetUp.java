/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain;

import org.junit.jupiter.api.BeforeAll;

import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.json.JsonMapper;

public class MapperSetUp {

	protected static JsonMapper mapper;

	@BeforeAll
	static void setUpMapper() {
		mapper = DomainJsonMapper.getNewInstance();
	}
}
