/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class ElectionEventListResource.
 */
public class ElectionEventListResource {

	/**
	 * The election event resources.
	 */
	private final List<ElectionEventResource> electionEventResources = new ArrayList<ElectionEventResource>();

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the entities.
	 *
	 * @return the entities
	 */
	public List<ElectionEventResource> getEntities() {
		return electionEventResources;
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
