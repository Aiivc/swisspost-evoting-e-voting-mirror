/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

public class TooManyElectionEventsException extends Exception {

	private static final long serialVersionUID = 1;

	public TooManyElectionEventsException(final String message) {
		super(message);
	}

}
