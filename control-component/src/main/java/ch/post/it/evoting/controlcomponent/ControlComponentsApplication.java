/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import java.security.Security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@EnableCaching
@EntityScan("ch.post.it.evoting")
@EnableJpaRepositories("ch.post.it.evoting")
@EnableScheduling
@SpringBootApplication(scanBasePackages = { "ch.post.it.evoting" })
public class ControlComponentsApplication {

	private static final Logger LOGGER = LoggerFactory.getLogger(ControlComponentsApplication.class);

	public static void main(final String[] args) {
		Security.addProvider(new BouncyCastleProvider());
		SpringApplication.run(ControlComponentsApplication.class);
	}

	@Scheduled(cron = "${heartbeat.cron}")
	public void heartbeat() {
		LOGGER.info("Control Component is running.");
	}
}

