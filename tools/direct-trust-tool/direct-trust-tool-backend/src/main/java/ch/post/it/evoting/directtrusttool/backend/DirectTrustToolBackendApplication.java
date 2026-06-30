/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.json.JsonMapper;

@SpringBootApplication
public class DirectTrustToolBackendApplication {

	static void main(final String[] args) {
		SpringApplication.run(DirectTrustToolBackendApplication.class, args);
	}

	@Bean
	public JsonMapper jsonMapper(){
		return DomainJsonMapper.getNewInstance();
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(final CorsRegistry registry) {
				registry.addMapping("/**").allowedMethods("*").allowedHeaders("*");
			}
		};
	}
}
