/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

public class UserListResource {

	private List<ResponseError> errors = new ArrayList<ResponseError>();

	private List<UserResource> userResources = new ArrayList<>();

	public List<UserResource> getEntities() {
		return userResources;
	}

	public List<ResponseError> getErrors() {
		return errors;
	}

	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

	public List<UserResource> getUserResources() {
		return userResources;
	}

	public void setUserResources(final List<UserResource> userResources) {
		this.userResources = userResources;
	}
}


