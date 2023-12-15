/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.json.JsonObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;

/**
 * This is an application service that manages voting card sets.
 */
@Service
public class BaseVotingCardSetService {

	@Autowired
	protected VotingCardSetRepository votingCardSetRepository;

	/**
	 * Check whether a voting card set can be transitioned from this status.
	 *
	 * @param electionEventId the election event the voting card set is for.
	 * @param votingCardSetId the voting card set to check.
	 * @param from            the expected current status
	 * @param to              the expected final status
	 * @throws InvalidStatusTransitionException
	 * @throws ResourceNotFoundException
	 */
	protected void checkVotingCardSetStatusTransition(final String electionEventId, final String votingCardSetId, final Status from, final Status to)
			throws ResourceNotFoundException, InvalidStatusTransitionException {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);
		checkNotNull(from);
		checkNotNull(to);

		final JsonObject votingCardSetJson = votingCardSetRepository.getVotingCardSetJson(electionEventId, votingCardSetId);

		if (votingCardSetJson != null) {
			if (!(votingCardSetJson.containsKey(JsonConstants.STATUS) && votingCardSetJson.getString(JsonConstants.STATUS).equals(from.name()))) {
				throw new InvalidStatusTransitionException(Status.valueOf(votingCardSetJson.getString(JsonConstants.STATUS)), to);
			}
		} else {
			throw new InvalidStatusTransitionException(null, to);
		}
	}

}
