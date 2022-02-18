/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.securelogger.events;

import com.fasterxml.jackson.annotation.JsonValue;

public enum SecureLogProperty {
	PREVIOUS_KEY("LSK"),
	ENCRYPTED_KEY("ESK"),
	PREVIOUS_HMAC("PHMAC"),
	LINES("LS"),
	TIMESTAMP("TS"),
	HMAC("HMAC"),
	COUNTER("LC"),
	SIGNATURE("SG");

	@JsonValue
	public final String label;

	SecureLogProperty(final String label) {
		this.label = label;
	}
}
