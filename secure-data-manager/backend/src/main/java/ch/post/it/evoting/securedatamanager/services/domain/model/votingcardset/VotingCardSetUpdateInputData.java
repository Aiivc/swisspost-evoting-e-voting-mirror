/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.model.votingcardset;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;

/**
 * Request body for updating a voting card set.
 */
public record VotingCardSetUpdateInputData(Status status, String privateKeyPEM, String adminBoardId) {

	@JsonCreator
	public VotingCardSetUpdateInputData(
			@JsonProperty("status")
			final
			Status status,
			@JsonProperty("privateKeyPEM")
			final
			String privateKeyPEM,
			@JsonProperty("adminBoardId")
			final
			String adminBoardId) {
		this.status = status;
		this.privateKeyPEM = privateKeyPEM;
		this.adminBoardId = adminBoardId;
	}

}
