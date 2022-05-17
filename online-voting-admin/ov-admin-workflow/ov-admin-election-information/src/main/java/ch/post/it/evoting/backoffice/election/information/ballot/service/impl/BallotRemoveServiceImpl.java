/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;

/**
 * The Class BallotRemoveServiceImpl.
 */
@Service
public class BallotRemoveServiceImpl implements BallotRemoveService {

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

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
	 * The bindings resolver service.
	 */
	@Autowired
	private BindingsResolverService bindingsResolverService;

	/**
	 * The ballot and ballot boxes binding service.
	 */
	@Autowired
	private BallotAndBallotBoxesBindingService ballotAndBallotBoxesBindingService;

	/**
	 * The ballots and contests binding service.
	 */
	@Autowired
	private BallotsAndContestsBindingService ballotsAndContestsBindingService;

	/**
	 * Delete ballots.
	 *
	 * @param electionEventId the election event id
	 * @param BallotsToDelete the ballots to delete
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse deleteBallots(final String electionEventId, final List<String> ballotsToDelete) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(electionEventId);

		if (hasBallotFromDifferentElectionEvent(electionEventId, ballotsToDelete, errors)) {
			removeBallotsResponse.setErrors(errors);
			return removeBallotsResponse;
		}

		for (final String ballotId : ballotsToDelete) {

			if (ballotId == null) {
				continue;
			}

			final Optional<Ballot> ballotToDelete = ballotRepository.findById(ballotId);

			if (!ballotToDelete.isPresent()) {
				LogUtil.error("OBJECT_ID=" + ballotId + " Ballot for election event with id " + electionEventId + " not found");
			} else {
				LogUtil.debug(ActionOnResource.DELETE, "OBJECT_ID=" + ballotId + " Deleting ballot.");

				ballotAndBallotBoxesBindingService.unbindBallotBoxesFromBallot(ballotId);

				ballotsAndContestsBindingService.unbindAllContestsFromBallot(ballotId);

				ballotRepository.deleteById(ballotId);

				LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + ballotId + " Ballot deleted.");

				electionEventCountersService.updateCount(electionEventCounters, ballotToDelete.get());
			}
		}

		return removeBallotsResponse;
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId the election event id
	 * @param ballotIds       the ballot ids
	 * @return the checks for bindings data
	 */
	@Override
	public HasBindingsData hasBindings(final String electionEventId, final List<String> ballotIds) {

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.setHasBindings(false);

		for (final String ballotId : ballotIds) {

			if (ballotId == null) {
				continue;
			}

			final Optional<Ballot> ballot = ballotRepository.findById(ballotId);

			if (!ballot.isPresent()) {
				LogUtil.error("OBJECT_ID=" + ballotId + " Ballot for election event with id " + electionEventId + " not found");
			} else if (ballot.get().getElectionEvent().getId().equals(electionEventId)) {

				if (bindingsResolverService.hasTheBallotBindings(ballotId)) {
					LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotId + " The ballot  has bindings.");
					hasBindingsData.setHasBindings(true);
				}
			} else {
				hasBindingsData.getErrors().add(ResponseError.createError("Ballot", "id", ballotId, "system.invalid.election.event.id.for.ballot",
						"Ballot is from different election event."));
			}
		}

		return hasBindingsData;
	}

	/**
	 * Checks for ballot from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param ballotIds       the ballot ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasBallotFromDifferentElectionEvent(final String electionEventId, final List<String> ballotIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotId : ballotIds) {
			if (ballotId != null) {

				final Optional<Ballot> ballotToDelete = ballotRepository.findById(ballotId);

				if (ballotToDelete.isPresent()) {

					electionEventIdOther = ballotToDelete.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError.createError("Ballot", "id", ballotId, "system.invalid.election.event.id.for.ballot",
								"Ballot is from election event with id: " + electionEventIdOther));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}
}
