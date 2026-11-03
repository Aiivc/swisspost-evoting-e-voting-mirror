/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;

import jakarta.jms.JMSException;
import jakarta.jms.ObjectMessage;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.jms.core.JmsTemplate;

import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;

@DisplayName("MessageHandler")
class MessageHandlerTest {

	private static MessageHandler messageHandler;

	@BeforeAll
	static void setUpAll() {
		final JmsTemplate multicastJmsTemplate = mock(JmsTemplate.class);
		final Serializer serializer = mock(Serializer.class);
		final InProgressMessageService inProgressMessageService = mock(InProgressMessageService.class);
		final EntityManager entityManager = mock(EntityManager.class);
		final MessageHandler self = mock(MessageHandler.class);
		final ContextHolder contextHolder = mock(ContextHolder.class);
		messageHandler = new MessageHandler(multicastJmsTemplate, serializer, List.of(), inProgressMessageService, entityManager, self,
				contextHolder);
	}

	@Nested
	@DisplayName("onMessage with")
	class OnMessageTest {

		@Test
		@DisplayName("a non-BytesMessage throws IllegalArgumentException before the body is read")
		void nonBytesMessageThrowsBeforeBodyRead() throws JMSException {
			final ObjectMessage message = mock(ObjectMessage.class);

			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
					() -> messageHandler.onMessage(message));

			assertEquals("Expected a JMS BytesMessage but received an unsupported message type. [messageType: %s]"
					.formatted(message.getClass().getName()), exception.getMessage());
			verify(message, never()).getBody(byte[].class);
		}

	}

}
