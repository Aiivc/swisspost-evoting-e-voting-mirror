/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;

/**
 * The Class ElectoralAuthorityPage.
 */
public class ElectoralAuthorityPage extends ListPage {

	/**
	 * The election event id.
	 */
	private final String electionEventId;

	/**
	 * The election event title.
	 */
	private final String electionEventTitle;

	/**
	 * The electoral authorities.
	 */
	private final List<ElectoralAuthority> electoralAuthorities;

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new electoral authority page.
	 *
	 * @param totalPages           the total pages
	 * @param totalElements        the total elements
	 * @param pageSize             the page size
	 * @param pageNumber           the page number
	 * @param numberOfPageElements the number of page elements
	 * @param electoralAuthorities the electoral authorities
	 * @param electionEventId      the election event id
	 * @param electionEventTitle   the election event title
	 */
	public ElectoralAuthorityPage(final int totalPages, final long totalElements, final int pageSize, final int pageNumber,
			final int numberOfPageElements, final List<ElectoralAuthority> electoralAuthorities, final String electionEventId,
			final String electionEventTitle) {
		super(pageSize, totalPages, totalElements, pageNumber, numberOfPageElements);
		this.electoralAuthorities = electoralAuthorities;
		this.electionEventId = electionEventId;
		this.electionEventTitle = electionEventTitle;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return Returns the electionEventId.
	 */
	public String getElectionEventId() {
		return electionEventId;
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
	 * Gets the electoral authorities.
	 *
	 * @return Returns the electoralAuthorities.
	 */
	public List<ElectoralAuthority> getElectoralAuthorities() {
		return electoralAuthorities;
	}

	/**
	 * Gets the errors.
	 *
	 * @return the errors
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

}
