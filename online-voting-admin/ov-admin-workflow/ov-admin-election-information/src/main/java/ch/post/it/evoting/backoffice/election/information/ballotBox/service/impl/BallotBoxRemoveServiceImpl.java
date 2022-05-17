/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;

/**
 * The Class BallotBoxRemoveServiceImpl.
 */
@Service
public class BallotBoxRemoveServiceImpl implements BallotBoxRemoveService {

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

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
	 * The voting card sets ballot boxes binding service.
	 */
	@Autowired
	private VotingCardSetsAndBallotBoxesBindingService votingCardSetsBallotBoxesBindingService;

	/**
	 * The bindings resolver service.
	 */
	@Autowired
	private BindingsResolverService bindingsResolverService;

	/**
	 * Delete ballot boxes.
	 *
	 * @param electionEventId     the election event id
	 * @param ballotBoxesToDelete the ballot boxes to delete
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse deleteBallotBoxes(final String electionEventId, final List<String> ballotBoxesToDelete) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setResourceType("BallotBox");

		if (ballotBoxesToDelete == null) {
			return removeBallotBoxesResponse;
		}

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(electionEventId);

		if (hasBallotBoxFromDifferentElectionEvent(electionEventId, ballotBoxesToDelete, errors)) {
			removeBallotBoxesResponse.setErrors(errors);
			return removeBallotBoxesResponse;
		}

		loopIdsAndDeleteThem(ballotBoxesToDelete, electionEventId, electionEventCounters);

		return removeBallotBoxesResponse;
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId the election event id
	 * @param ballotBoxIds    the ballot box ids
	 * @return the checks for bindings data
	 */
	@Override
	public HasBindingsData hasBindings(final String electionEventId, final List<String> ballotBoxIds) {

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.setHasBindings(false);

		for (final String ballotBoxId : ballotBoxIds) {

			if (ballotBoxId == null) {
				continue;
			}

			final Optional<BallotBox> ballotBox = ballotBoxRepository.findById(ballotBoxId);

			if (!ballotBox.isPresent()) {
				LogUtil.error("OBJECT_ID=" + ballotBoxId + " Ballot box for election event with id " + electionEventId + " not found");
			} else if (ballotBox.get().getElectionEvent().getId().equals(electionEventId)) {

				if (bindingsResolverService.hasTheBallotBoxBindings(ballotBoxId)) {
					LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotBoxId + " Ballot box has bindings.");
					hasBindingsData.setHasBindings(true);
				}
			} else {
				hasBindingsData.getErrors().add(ResponseError
						.createError("BallotBox", "id", ballotBoxId, "system.invalid.election.event.id.for.ballotBox",
								"Ballot box is from different election event."));
			}
		}

		return hasBindingsData;
	}

	/**
	 * Checks for ballot box from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param ballotBoxIds    the ballot box ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasBallotBoxFromDifferentElectionEvent(final String electionEventId, final List<String> ballotBoxIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotBoxId : ballotBoxIds) {
			if (ballotBoxId != null) {

				final Optional<BallotBox> ballotBoxToDelete = ballotBoxRepository.findById(ballotBoxId);

				if (ballotBoxToDelete.isPresent()) {

					electionEventIdOther = ballotBoxToDelete.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError.createError("BallotBox", "id", ballotBoxId, "system.invalid.election.event.id.for.ballotBox",
								"Invalid election event ID"));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}

	/**
	 * Loop ids and delete them.
	 *
	 * @param ballotBoxesToDelete   the ballot boxes to delete
	 * @param electionEventId       the election event id
	 * @param electionEventCounters the election event counters
	 */
	private void loopIdsAndDeleteThem(final List<String> ballotBoxesToDelete, final String electionEventId,
			final ElectionEventCounters electionEventCounters) {

		for (final String ballotBoxId : ballotBoxesToDelete) {

			if (ballotBoxId != null) {

				final Optional<BallotBox> ballotBoxToDelete = ballotBoxRepository.findById(ballotBoxId);

				if (!ballotBoxToDelete.isPresent()) {
					LogUtil.error("OBJECT_ID=" + ballotBoxId + " Ballot box for election event with id " + electionEventId + " not found");
				} else if (!ballotBoxToDelete.get().getStatus().equals(Status.LOCKED)) {

					votingCardSetsBallotBoxesBindingService.unbindVotingCardSetsFromBallotBox(ballotBoxId);

					performDelete(ballotBoxId, electionEventCounters, ballotBoxToDelete.get());
				}
			}
		}
	}

	/**
	 * Perform delete.
	 *
	 * @param ballotBoxId           the ballot box id
	 * @param electionEventCounters the election event counters
	 * @param ballotBoxToDelete     the ballot box to delete
	 */
	private void performDelete(final String ballotBoxId, final ElectionEventCounters electionEventCounters, final BallotBox ballotBoxToDelete) {

		LogUtil.debug(ActionOnResource.DELETE, "OBJECT_ID=" + ballotBoxId + " Deleting ballot box.");

		ballotBoxRepository.deleteById(ballotBoxId);

		LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + ballotBoxId + " Ballot box deleted.");

		electionEventCountersService.updateCount(electionEventCounters, ballotBoxToDelete);
	}

}
