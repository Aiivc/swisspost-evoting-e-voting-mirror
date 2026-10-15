/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static ch.post.it.evoting.votingserver.process.Constants.DUMMY_ELECTION_EVENT_ID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.domain.voting.JsonSchemaConstants;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation;

@DisplayName("DummyVoterPortalConfigurationFileRepository")
class DummyVoterPortalConfigurationFileRepositoryTest {

	private static final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
	private static final ImageDetectionService imageDetectionService = new ImageDetectionService();

	private static VoterPortalConfiguration dummyVoterPortalConfiguration;

	@BeforeAll
	static void setUp() {
		dummyVoterPortalConfiguration = new DummyVoterPortalConfigurationFileRepository(jsonMapper).getDummyVoterPortalConfiguration();
	}

	private static JsonNode readConfig() {
		return jsonMapper.readTree(dummyVoterPortalConfiguration.getConfig().elements());
	}

	@Nested
	@DisplayName("config validated against the voter portal configuration schema")
	class SchemaValidationTest {

		@Test
		@DisplayName("conforms to the schema")
		void configConformsToVoterPortalConfigurationSchema() {
			final JsonNode config = readConfig();

			assertDoesNotThrow(() -> JsonSchemaValidation.validate(config, JsonSchemaConstants.VOTER_PORTAL_CONFIG_SCHEMA));
		}

		@Test
		@DisplayName("without a required property throws FailedValidationException")
		void schemaValidationDetectsOutdatedConfig() {
			final ObjectNode config = (ObjectNode) readConfig();
			config.remove("extendedAuthenticationFactorType");

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> JsonSchemaValidation.validate(config, JsonSchemaConstants.VOTER_PORTAL_CONFIG_SCHEMA));
			assertEquals("Optional[: required property 'extendedAuthenticationFactorType' not found]", failedValidationException.getMessage());
		}
	}

	@Nested
	@DisplayName("dummy configuration content")
	class ContentTest {

		@Test
		@DisplayName("has the dummy election event id")
		void electionEventIdIsDummyElectionEventId() {
			assertEquals(DUMMY_ELECTION_EVENT_ID, dummyVoterPortalConfiguration.getElectionEventId());
		}

		@Test
		@DisplayName("uses the birthDate extended authentication factor")
		void configUsesBirthDateExtendedAuthenticationFactor() {
			assertEquals("birthDate", readConfig().get("extendedAuthenticationFactorType").asString());
		}

		@Test
		@DisplayName("has a favicon that is an icon")
		void faviconIsAnIcon() {
			assertTrue(imageDetectionService.isAnIcon(dummyVoterPortalConfiguration.getFavicon()));
		}

		@Test
		@DisplayName("has a logo that is an image")
		void logoIsAnImage() {
			assertTrue(imageDetectionService.isAnImage(dummyVoterPortalConfiguration.getLogo()));
		}
	}
}
