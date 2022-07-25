/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.model.votingcardset;

import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;

/**
 * Request body for updating a voting card set.
 */
public record VotingCardSetUpdateInputData(Status status,
										   String privateKeyPEM,
										   String adminBoardId) {
}
