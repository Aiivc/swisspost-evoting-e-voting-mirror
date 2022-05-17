/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetRemoveService;

/**
 * The Class VotingCardSetRemoveServiceImpl.
 */
@Service
public class VotingCardSetRemoveServiceImpl implements VotingCardSetRemoveService {

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * The election event counters repository.
	 */
	@Autowired
	private ElectionEventCountersRepository electionEventCountersRepository;

	/**
	 * The election event counters service.
	 */
	@Autowired
	private ElectionEventCountersService electionEventCountersService;

	/**
	 * Delete voting card sets.
	 *
	 * @param electionEventId        the election event id
	 * @param votingCardSetsToDelete the voting card sets to delete
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse deleteVotingCardSets(final String electionEventId, final List<String> votingCardSetsToDelete) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeEntitiesResponse = new RemoveEntitiesResponse();
		removeEntitiesResponse.setResourceType("VotingCardSet");

		if (votingCardSetsToDelete == null) {
			return removeEntitiesResponse;
		}

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(electionEventId);

		if (hasVotingCardSetFromDifferentElectionEvent(electionEventId, votingCardSetsToDelete, errors)) {
			removeEntitiesResponse.setErrors(errors);
			return removeEntitiesResponse;
		}

		loopIdsAndDeleteThem(votingCardSetsToDelete, electionEventId, electionEventCounters);

		return removeEntitiesResponse;
	}

	/**
	 * Checks for voting card set from different election event.
	 *
	 * @param electionEventId  the election event id
	 * @param votingCardSetIds the voting card set ids
	 * @param errors           the errors
	 * @return true, if successful
	 */
	private boolean hasVotingCardSetFromDifferentElectionEvent(final String electionEventId, final List<String> votingCardSetIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String votingCardSetId : votingCardSetIds) {
			if (votingCardSetId == null) {
				continue;
			}

			final Optional<VotingCardSet> votingCardSetToDelete = votingCardSetRepository.findById(votingCardSetId);

			if (!votingCardSetToDelete.isPresent()) {
				continue;
			}

			electionEventIdOther = votingCardSetToDelete.get().getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError.createError("VotingCardSet", "id", votingCardSetId, "system.invalid.election.event.id.for.votingCardSet",
						"Voting card set is from different election event."));
				has = true;
			}
		}

		return has;
	}

	/**
	 * Loop ids and delete them.
	 *
	 * @param votingCardSetsToDelete the voting card sets to delete
	 * @param electionEventId        the election event id
	 * @param electionEventCounters  the election event counters
	 */
	private void loopIdsAndDeleteThem(final List<String> votingCardSetsToDelete, final String electionEventId,
			final ElectionEventCounters electionEventCounters) {

		for (final String vcsId : votingCardSetsToDelete) {

			if (vcsId == null) {
				continue;
			}

			final Optional<VotingCardSet> votingCardSetToDelete = votingCardSetRepository.findById(vcsId);

			if (!votingCardSetToDelete.isPresent()) {
				LogUtil.error("OBJECT_ID=" + vcsId + " Voting card set for election event " + electionEventId + " not found");
			} else {

				if (votingCardSetToDelete.get().getStatus().equals(Status.LOCKED)) {
					continue;
				}

				LogUtil.debug(ActionOnResource.DELETE, "OBJECT_ID=" + vcsId + " Deleting voting card set.");

				votingCardSetRepository.deleteById(vcsId);

				LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + vcsId + " Voting card set deleted.");

				electionEventCountersService.updateCount(electionEventCounters, votingCardSetToDelete.get());
			}
		}
	}
}
