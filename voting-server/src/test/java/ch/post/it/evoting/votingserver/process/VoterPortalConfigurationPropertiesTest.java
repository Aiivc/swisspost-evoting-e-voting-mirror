/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

@DisplayName("Voter portal configuration properties")
class VoterPortalConfigurationPropertiesTest {

	private static final String PROPERTY = "voting-server.voter-portal.modification-allowed";

	// The deployment contract: Spring derives this name from the property, and a different one silently leaves the modification disabled.
	private static final String DEPLOYMENT_VARIABLE = "VOTING_SERVER_VOTER_PORTAL_MODIFICATION_ALLOWED";

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner().withConfiguration(
			AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class)).withUserConfiguration(TestConfiguration.class);

	@Test
	@DisplayName("refuses the modification when the deployment configures nothing")
	void defaultsToRefusingTheModification() {
		contextRunner.run(context -> assertFalse(context.getBean(VoterPortalConfigurationProperties.class).modificationAllowed()));
	}

	@Test
	@DisplayName("allows the modification when the deployment configures it")
	void bindsTheConfiguredValue() {
		contextRunner.withPropertyValues(PROPERTY + "=true")
				.run(context -> assertTrue(context.getBean(VoterPortalConfigurationProperties.class).modificationAllowed()));
	}

	@Test
	@DisplayName("allows the modification when the deployment sets the environment variable")
	void bindsTheEnvironmentVariableOverTheApplicationDefault() {
		contextRunner.withInitializer(new ConfigDataApplicationContextInitializer())
				.withInitializer(context -> context.getEnvironment()
						.getPropertySources()
						.replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
								new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
										Map.of(DEPLOYMENT_VARIABLE, "true"))))
				.run(context -> assertTrue(context.getBean(VoterPortalConfigurationProperties.class).modificationAllowed()));
	}

	@EnableConfigurationProperties(VoterPortalConfigurationProperties.class)
	static class TestConfiguration {
	}
}
