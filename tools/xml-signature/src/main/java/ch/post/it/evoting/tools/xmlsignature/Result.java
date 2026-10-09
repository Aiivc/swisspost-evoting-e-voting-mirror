/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsignature;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@JsonPropertyOrder({ "signatureVerified", "exceptionMessage" })
public record Result(boolean signatureVerified, String exceptionMessage) {

	private static final Logger LOGGER_CONSOLE = LoggerFactory.getLogger("console");

	public void logAsJson() {
		final ObjectMapper objectMapper = new ObjectMapper();
		try {
			final String s = objectMapper.writeValueAsString(new Result(signatureVerified, exceptionMessage));
			if (exceptionMessage != null) {
				LOGGER_CONSOLE.error(s);
			} else {
				LOGGER_CONSOLE.info(s);
			}
		} catch (final JacksonException e) {
			final ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("signatureVerified", signatureVerified);
			objectNode.put("exceptionMessage", e.getMessage());
			LOGGER_CONSOLE.error(objectNode.toString());
		}
	}
}
