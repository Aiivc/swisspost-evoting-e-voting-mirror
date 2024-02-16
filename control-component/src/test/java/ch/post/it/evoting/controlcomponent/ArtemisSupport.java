/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import static ch.post.it.evoting.domain.SharedQueue.CONTROL_COMPONENT;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_MESSAGE_TYPE;
import static ch.post.it.evoting.domain.SharedQueue.VOTING_SERVER;

import java.nio.file.Path;

import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.images.builder.ImageFromDockerfile;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@ContextConfiguration(initializers = TestKeyStoreInitializer.class)
@SpringBootTest(properties = { "application.bootstrap.enabled=true" })
public abstract class ArtemisSupport {

	protected static final String DEAD_LETTER_QUEUE = "DLQ";
	protected static final String VOTING_SERVER_QUEUE = VOTING_SERVER;
	protected static final String CONTROL_COMPONENT_QUEUE_1 = CONTROL_COMPONENT + "1";
	protected static final String CONTROL_COMPONENT_QUEUE_2 = CONTROL_COMPONENT + "2";
	protected static final String CONTROL_COMPONENT_QUEUE_3 = CONTROL_COMPONENT + "3";
	protected static final String CONTROL_COMPONENT_QUEUE_4 = CONTROL_COMPONENT + "4";

	protected static final GenericContainer artemisContainer = new GenericContainer(
			new ImageFromDockerfile()
					.withFileFromPath(".", Path.of(System.getProperty("user.dir")).resolveSibling("message-broker"))
					.withBuildArg("DOCKER_REGISTRY", System.getProperty("docker.registry")))
			.withExposedPorts(61616, 8161);

	private static final Logger LOGGER = LoggerFactory.getLogger(ArtemisSupport.class);

	@Autowired
	protected JmsTemplate jmsTemplate;

	@Autowired
	@Qualifier("dlqListenerJmsTemplate")
	protected JmsTemplate dlqListenerJmsTemplate;

	@BeforeAll
	static void startContainer() {
		artemisContainer.start();
	}

	@DynamicPropertySource
	static void setup(final DynamicPropertyRegistry registry) {
		final String additionalOptions = "?minLargeMessageSize=5242880";
		final String brokerUrl = String.format("tcp://%s:%d%s",
				artemisContainer.getHost(),
				artemisContainer.getMappedPort(61616),
				additionalOptions);
		registry.add("spring.artemis.broker-url=", () -> brokerUrl);
	}

	@AfterEach
	void cleanQueues() throws JMSException {
		final String[] queues = {
				CONTROL_COMPONENT_QUEUE_1,
				CONTROL_COMPONENT_QUEUE_2,
				CONTROL_COMPONENT_QUEUE_3,
				CONTROL_COMPONENT_QUEUE_4,
				VOTING_SERVER };

		// Copy to avoid modifying original bean.
		final JmsTemplate jmsTemplateCopy = new JmsTemplate();
		BeanUtils.copyProperties(jmsTemplate, jmsTemplateCopy);
		jmsTemplateCopy.setReceiveTimeout(1);

		for (final String queue : queues) {
			Message message;
			do {
				message = jmsTemplateCopy.receive(queue);
				if (message != null) {
					LOGGER.error("Queue not empty. [queue: {} messageType: {}]", queue, message.getStringProperty(MESSAGE_HEADER_MESSAGE_TYPE));
				} else {
					LOGGER.info("Queue is empty. [queue: {}]", queue);
				}
			} while (message != null);
		}
	}

}

