/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;

/**
 * The Class AdministrationAuthorityData.
 */
public class AdministrationAuthorityData {

	/**
	 * The administration authorities.
	 */
	private final List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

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
