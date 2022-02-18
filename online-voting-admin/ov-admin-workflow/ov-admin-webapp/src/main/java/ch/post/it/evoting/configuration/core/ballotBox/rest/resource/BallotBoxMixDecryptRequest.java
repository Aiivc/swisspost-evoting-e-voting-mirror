/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.resource;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class BallotBoxMixDecryptRequest.
 */
@JsonInclude(Include.NON_NULL)
public class BallotBoxMixDecryptRequest {

	/**
	 * The ballot box id.
	 */
	private String id;

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

}
