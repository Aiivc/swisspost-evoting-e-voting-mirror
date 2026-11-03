/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import static ch.post.it.evoting.domain.SharedQueue.CONTROL_COMPONENTS_ADDRESS;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_NODE_ID;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_TENANT_ID;
import static ch.post.it.evoting.domain.SharedQueue.VOTING_SERVER_ADDRESS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import jakarta.jms.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("MessageHandler consuming a JMS ObjectMessage")
class MessageHandlerDeserializationIT extends ArtemisSupport {

	private static final AtomicBoolean ATTACKER_CODE_EXECUTED = new AtomicBoolean(false);

	@TempDir
	private Path tempDir;

	@BeforeEach
	void resetMarker() {
		ATTACKER_CODE_EXECUTED.set(false);
	}

	@Test
	@DisplayName("is rejected without executing attacker-controlled code")
	void objectMessageIsRejectedWithoutExecutingAttackerCode() {
		sendObjectMessageAndExpectRejection(new ExploitMarker());

		assertFalse(ATTACKER_CODE_EXECUTED.get(),
				"Attacker-controlled code was executed while deserializing the JMS ObjectMessage body before signature validation.");
	}

	@Test
	@DisplayName("does not write an attacker-controlled file while deserializing its body")
	void objectMessageDoesNotWriteAttackerFile() {
		final Path markerFile = tempDir.resolve("rce-marker.txt");

		sendObjectMessageAndExpectRejection(new FileWritingExploitMarker(markerFile));

		assertFalse(Files.exists(markerFile),
				"Attacker-controlled code wrote a file while deserializing the JMS ObjectMessage body before signature validation.");
	}

	private void sendObjectMessageAndExpectRejection(final Serializable payload) {
		final String correlationId = UUID.randomUUID().toString();

		multicastJmsTemplate.send(CONTROL_COMPONENTS_ADDRESS, session -> {
			final Message objectMessage = session.createObjectMessage(payload);
			objectMessage.setJMSCorrelationID(correlationId);
			objectMessage.setStringProperty(MESSAGE_HEADER_NODE_ID, "1");
			objectMessage.setStringProperty(MESSAGE_HEADER_TENANT_ID, contextHolder.getValue(TENANT_ID));
			return objectMessage;
		});

		final Message responseMessage = jmsTemplate.receive(VOTING_SERVER_ADDRESS);
		final Message deadLetteredMessage = dlqListenerJmsTemplate.receive(DEAD_LETTER_QUEUE);

		assertNull(responseMessage);
		assertNotNull(deadLetteredMessage);
	}

	private static final class ExploitMarker implements Serializable {

		@Serial
		private static final long serialVersionUID = 1L;

		@Serial
		private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
			in.defaultReadObject();

			ATTACKER_CODE_EXECUTED.set(true);
		}
	}

	private static final class FileWritingExploitMarker implements Serializable {

		@Serial
		private static final long serialVersionUID = 1L;

		private final String targetPath;

		private FileWritingExploitMarker(final Path targetPath) {
			this.targetPath = targetPath.toString();
		}

		@Serial
		private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
			in.defaultReadObject();
			Files.writeString(Path.of(targetPath), "attacker-controlled-code-executed");
		}
	}

}
