/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.exception;

/**
 * The Class ElectoralAuthorityAndBoardMembersBindingException.
 */
public class ElectoralAuthorityAndBoardMembersBindingException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 7058200016610368882L;

	/**
	 * Instantiates a new electoral authority and board members binding exception.
	 *
	 * @param message the message
	 */
	public ElectoralAuthorityAndBoardMembersBindingException(final String message) {
		super(message);
	}
}
