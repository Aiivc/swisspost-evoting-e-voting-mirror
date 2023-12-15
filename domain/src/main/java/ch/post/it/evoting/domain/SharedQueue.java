/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain;

public class SharedQueue {
	public static final String VOTING_SERVER = "voting-server";
	public static final String CONTROL_COMPONENT = "control-component.";

	public static final String MESSAGE_HEADER_MESSAGE_TYPE = "message_type";

	private SharedQueue() {
		// static usage only.
	}
}
