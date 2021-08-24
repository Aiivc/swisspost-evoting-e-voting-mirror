/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;

/**
 * The Class AdministrationAuthorityPage.
 */
public class AdministrationAuthorityPage extends ListPage {

	/**
	 * The administration authorities.
	 */
	private final List<AdministrationAuthority> administrationAuthorities;

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new administration authority page.
	 *
	 * @param totalPages                the total pages
	 * @param totalElements             the total elements
	 * @param pageSize                  the page size
	 * @param pageNumber                the page number
	 * @param numberOfPageElements      the number of page elements
	 * @param administrationAuthorities the administration authorities
	 */
	public AdministrationAuthorityPage(final int totalPages, final long totalElements, final int pageSize, final int pageNumber,
			final int numberOfPageElements, final List<AdministrationAuthority> administrationAuthorities) {
		super(pageSize, totalPages, totalElements, pageNumber, numberOfPageElements);
		this.administrationAuthorities = administrationAuthorities;
	}

	/**
	 * Gets the administration authorities.
	 *
	 * @return the administration authorities
	 */
	public List<AdministrationAuthority> getAdministrationAuthorities() {
		return administrationAuthorities;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

}
