/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator;

import java.time.Duration;

import jakarta.jms.ConnectionFactory;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jms.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.boot.autoconfigure.jms.JmsProperties;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.config.JmsListenerContainerFactory;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.listener.DefaultMessageListenerContainer;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.destination.DestinationResolver;

@Configuration
@ComponentScan(value = { "ch.post.it.evoting.votingserver.orchestrator",
		"ch.post.it.evoting.commandmessaging" }, nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EntityScan(basePackages = { "ch.post.it.evoting.votingserver.orchestrator", "ch.post.it.evoting.commandmessaging" })
@EnableJpaRepositories(basePackages = { "ch.post.it.evoting.votingserver.orchestrator", "ch.post.it.evoting.commandmessaging" })
public class OrchestratorConfig {

	@Bean
	public JmsListenerContainerFactory<DefaultMessageListenerContainer> multicastConnectionFactory(
			final CachingConnectionFactory connectionFactory,
			final DefaultJmsListenerContainerFactoryConfigurer configurer) {

		final DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
		// The configurer has to be called before other factory changes.
		configurer.configure(factory, connectionFactory);
		factory.setPubSubDomain(true);

		return factory;
	}

	@Bean
	@Primary
	public JmsTemplate jmsTemplate(
			final ConnectionFactory connectionFactory,
			final JmsProperties jmsProperties,
			final ObjectProvider<DestinationResolver> destinationResolver,
			final ObjectProvider<MessageConverter> messageConverter) {

		final PropertyMapper map = PropertyMapper.get();
		final JmsTemplate template = new JmsTemplate(connectionFactory);
		template.setPubSubDomain(jmsProperties.isPubSubDomain());
		map.from(destinationResolver::getIfUnique).whenNonNull().to(template::setDestinationResolver);
		map.from(messageConverter::getIfUnique).whenNonNull().to(template::setMessageConverter);
		mapTemplateProperties(jmsProperties.getTemplate(), template);
		return template;
	}

	@Bean(name = "multicastJmsTemplate")
	public JmsTemplate multicastJmsTemplate(final JmsTemplate jmsTemplate) {
		final JmsTemplate multicastJmsTemplate = new JmsTemplate();
		BeanUtils.copyProperties(jmsTemplate, multicastJmsTemplate);
		multicastJmsTemplate.setPubSubDomain(true);
		return multicastJmsTemplate;
	}

	// Taken from Spring autoconfiguration. See JmsAutoConfiguration.class.
	private void mapTemplateProperties(final JmsProperties.Template properties, final JmsTemplate template) {
		final PropertyMapper map = PropertyMapper.get();
		map.from(properties::getDefaultDestination).whenNonNull().to(template::setDefaultDestinationName);
		map.from(properties::getDeliveryDelay).whenNonNull().as(Duration::toMillis).to(template::setDeliveryDelay);
		map.from(properties::determineQosEnabled).to(template::setExplicitQosEnabled);
		map.from(properties::getDeliveryMode)
				.whenNonNull()
				.as(JmsProperties.DeliveryMode::getValue)
				.to(template::setDeliveryMode);
		map.from(properties::getPriority).whenNonNull().to(template::setPriority);
		map.from(properties::getTimeToLive).whenNonNull().as(Duration::toMillis).to(template::setTimeToLive);
		map.from(properties::getReceiveTimeout)
				.whenNonNull()
				.as(Duration::toMillis)
				.to(template::setReceiveTimeout);
	}

}
