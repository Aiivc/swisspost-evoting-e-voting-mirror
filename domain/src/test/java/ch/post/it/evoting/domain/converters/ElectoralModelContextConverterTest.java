/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;

import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;

@DisplayName("ElectoralModelContextConverter")
class ElectoralModelContextConverterTest {

	private static ElectoralModelContextConverter converter;

	@BeforeAll
	static void setUpAll() {
		converter = new ElectoralModelContextConverter(DomainJsonMapper.getNewInstance());
	}

	@Test
	@DisplayName("null parameters throw NullPointerException")
	void nullParams() {
		assertThrows(NullPointerException.class, () -> converter.convertToDatabaseColumn(null));
		assertThrows(NullPointerException.class, () -> converter.convertToEntityAttribute(null));
	}

	@Test
	@DisplayName("convertToEntityAttribute with invalid bytes throws JacksonException")
	void convertToEntityAttributeWithInvalidBytesThrows() {
		assertThrows(JacksonException.class, () -> converter.convertToEntityAttribute(new byte[] { 0b0 }));
	}

	@Test
	@DisplayName("round-trip conversion preserves value")
	void cycle() {
		final ElectoralModelContext electoralModelContext = ElectionEventContextPayloadGenerator.generateElectoralModelContext();
		final byte[] bytes = assertDoesNotThrow(() -> converter.convertToDatabaseColumn(electoralModelContext));
		final ElectoralModelContext converted = assertDoesNotThrow(() -> converter.convertToEntityAttribute(bytes));
		assertEquals(electoralModelContext, converted);
	}
}
