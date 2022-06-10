/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.Lifecycle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ControlComponentsApplicationBootstrap {

	public static final String RABBITMQ_EXCHANGE = "evoting-exchange";

	private static final Logger LOGGER = LoggerFactory.getLogger(ControlComponentsApplicationBootstrap.class);
	private final RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry;

	public ControlComponentsApplicationBootstrap(final RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry) {
		this.rabbitListenerEndpointRegistry = rabbitListenerEndpointRegistry;
	}

	@Bean
	boolean isApplicationBootstrapEnabled(
			@Value("${application.bootstrap.enabled:true}")
			final String enabled) {
		LOGGER.info("Application bootstrapped enabled {}", enabled);
		return Boolean.parseBoolean(enabled);
	}

	@EventListener(value = ApplicationReadyEvent.class, condition = "@isApplicationBootstrapEnabled")
	public void bootstrap() {
		rabbitListenerEndpointRegistry.getListenerContainers().forEach(Lifecycle::start);
	}
}
