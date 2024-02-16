/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import ch.post.it.evoting.directtrusttool.cli.commands.keystore.KeyStoreCommandProcessor;

/**
 * Tool Configuration
 */
@Configuration
@ComponentScan(basePackages = { "ch.post.it.evoting.directtrusttool" })
@PropertySource("classpath:config/application.properties")
public class Config {

	@Bean
	public static PropertySourcesPlaceholderConfigurer propertiesResolver() {
		return new PropertySourcesPlaceholderConfigurer();
	}

	@Bean
	ConfigurationCommandLine commandLine(final KeyStoreCommandProcessor keyStoreCommandProcessor) {
		return new ConfigurationCommandLine(keyStoreCommandProcessor);
	}
}
