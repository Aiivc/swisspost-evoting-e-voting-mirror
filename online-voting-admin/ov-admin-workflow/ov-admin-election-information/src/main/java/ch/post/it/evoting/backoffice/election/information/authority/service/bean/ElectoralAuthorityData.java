/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;

/**
 * The Class ElectoralAuthorityData.
 */
public class ElectoralAuthorityData {
	/**
	 * The electoral authorities.
	 */
	private final List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();
	/**
	 * The election event title.
	 */
	private String electionEventTitle;

	/**
	 * Gets the electoral authorities.
	 *
	 * @return the electoral authorities
	 */
	public List<ElectoralAuthority> getElectoralAuthorities() {
		return electoralAuthorities;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

	/**
	 * Gets the election event title.
	 *
	 * @return Returns the electionEventTitle.
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Sets the election event title.
	 *
	 * @param electionEventTitle The electionEventTitle to set.
	 */
	public void setElectionEventTitle(final String electionEventTitle) {
		this.electionEventTitle = electionEventTitle;
	}
}
