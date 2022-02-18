/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class AuthorizationProfile.
 */
@JsonInclude(Include.NON_NULL)
public class AuthorizationProfile implements Serializable {

	/**
	 * serialVersionUID
	 */
	private static final long serialVersionUID = 1069861324018720792L;

	/**
	 * The username.
	 */
	private String username;

	/**
	 * The email.
	 */
	private String email;

	/**
	 * The first name.
	 */
	private String firstName;

	/**
	 * The last name.
	 */
	private String lastName;

	/**
	 * The token.
	 */
	private String token;

	/**
	 * The roles.
	 */
	private String role;

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the username.
	 *
	 * @return Returns the username.
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Sets the username.
	 *
	 * @param username The username
	 */
	public void setUsername(final String username) {
		this.username = username;
	}

	/**
	 * Gets the first name.
	 *
	 * @return Returns the firstName.
	 */
	public String getFirstName() {
		return firstName;
	}

	/**
	 * Sets the first name.
	 *
	 * @param firstName The firstName
	 */
	public void setFirstName(final String firstName) {
		this.firstName = firstName;
	}

	/**
	 * Gets the token.
	 *
	 * @return Returns the token.
	 */
	public String getToken() {
		return token;
	}

	/**
	 * Sets the token.
	 *
	 * @param token The token to set.
	 */
	public void setToken(final String token) {
		this.token = token;
	}

	/**
	 * Gets the role.
	 *
	 * @return Returns the role.
	 */
	public String getRole() {
		return role;
	}

	/**
	 * Sets the role.
	 *
	 * @param role The role to set.
	 */
	public void setRole(final String role) {
		this.role = role;
	}

	/**
	 * Gets the email.
	 *
	 * @return Returns the email.
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * Sets the email.
	 *
	 * @param email The email to set.
	 */
	public void setEmail(final String email) {
		this.email = email;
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
	 * Sets the errors.
	 *
	 * @param errors The errors to set.
	 */
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

	/**
	 * Gets the last name.
	 *
	 * @return Returns the lastName.
	 */
	public String getLastName() {
		return lastName;
	}

	/**
	 * Sets the last name.
	 *
	 * @param lastName The lastName to set.
	 */
	public void setLastName(final String lastName) {
		this.lastName = lastName;
	}
}
