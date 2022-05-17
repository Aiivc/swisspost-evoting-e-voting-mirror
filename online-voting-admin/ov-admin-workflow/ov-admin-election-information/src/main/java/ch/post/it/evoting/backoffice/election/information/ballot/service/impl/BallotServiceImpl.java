/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotBuilder;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.ballot.service.exception.BallotException;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class BallotServiceImpl.
 */
@Service
public class BallotServiceImpl implements BallotService {

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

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
	 * The ballots contests binding service.
	 */
	@Autowired
	private BallotsAndContestsBindingService ballotsContestsBindingService;

	/**
	 * The ballot to ballot boxes binding service.
	 */
	@Autowired
	private BallotAndBallotBoxesBindingService ballotToBallotBoxesBindingService;

	/**
	 * Gets the ballots.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the ballots
	 */
	@Override
	public BallotPage getBallots(final String electionEventId, final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting ballots");

		BallotPage ballotPage = null;
		try {
			final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

			if (!electionEvent.isPresent()) {
				ballotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
				ballotPage.getErrors().add(ResponseError.createError("ElectionEvent", "id", "system.electionEvent.not.found"));
			} else {
				ballotPage = buildBallotPageRequestAndSendIt(electionEvent.get(), pageNumber, pageSize, orderFieldNames, orderDirections);
			}
		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the ballots.");
			ballotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
			ballotPage.getErrors().add(ResponseError.createError("Ballot", "N/A", "property.reference.exception"));
		}
		LogUtil.debug("Number of ballots retrieved: " + ballotPage.getTotalElements());

		return ballotPage;
	}

	/**
	 * Creates the ballot.
	 *
	 * @param requestData the request data
	 * @return the creates the ballot response
	 */
	@Override
	@Transactional
	public CreateBallotResponse createBallot(final CreateUpdateBallotRequest requestData) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating ballot...");

		final String electionEventId = requestData.getElectionEventId();

		final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

		final CreateBallotResponse createBallotResponse = new CreateBallotResponse();

		try {
			final BallotBuilder ballotBuilder = new BallotBuilderImpl(requestData, electionEvent.orElse(null));

			final Ballot newBallot = ballotBuilder.build();

			storeNewBallot(newBallot, createBallotResponse);

			createBallotResponse.setElectionEventId(electionEventId);
			createBallotResponse.setId(newBallot.getId());

		} catch (final BallotException eae) {
			LogUtil.error(eae, "Error trying to create the ballot.");
			createBallotResponse.getErrors().add(ResponseError.createError("Ballot", "N/A", "system.ballot.could.not.create"));
		}

		return createBallotResponse;
	}

	/**
	 * Gets the ballot by id.
	 *
	 * @param ballotId the ballot id
	 * @return the ballot by id
	 */
	@Override
	public BallotData getBallotById(final String ballotId) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + ballotId + " Getting ballot.");

		final BallotData ballotData = new BallotData();
		final Optional<Ballot> ballotOpt = ballotRepository.findById(ballotId);

		if (!ballotOpt.isPresent()) {
			LogUtil.info("OBJECT_ID=" + ballotId + " Ballot not found");
			ballotData.getErrors().add(ResponseError.createError("Ballot", "id", "system.ballot.not.found"));
		} else {
			final Ballot ballot = ballotOpt.get();
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotId + " Got ballot.");
			ballotData.setElectionEventTitle(ballot.getElectionEvent().getTitle());
			ballotData.getBallots().add(ballot);
		}
		return ballotData;
	}

	/**
	 * Update ballot by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the ballot data
	 * @see BallotService#updateBallotById(CreateUpdateBallotRequest, java.lang.String)
	 */
	@Override
	@Transactional
	public BallotData updateBallotById(final CreateUpdateBallotRequest requestData, final String id) {

		LogUtil.debug("Updating Ballot...");

		final BallotData ballotData = new BallotData();

		try {
			final Optional<Ballot> ballot = ballotRepository.findById(id);

			if (!ballot.isPresent() || requestData == null) {
				ballotData.getErrors().add(ResponseError.createError("Ballot", "N/A", "entity.not.found"));
			} else if (ballot.get().getStatus().equals(Status.LOCKED)) {
				ballotData.getErrors().add(ResponseError.createError("Ballot", "N/A", "ballot.could.not.update"));
			} else if (areElectionEventIdsEqual(ballot.get().getElectionEvent().getId(), requestData.getElectionEventId())) {
				buildAndSaveBallot(requestData, ballot.get());
				buildBallotData(ballot.get(), ballotData);
			} else {
				ballotData.getErrors().add(ResponseError.createError("Ballot", "electionEventId", "ballot.election.event.id.error"));
			}
		} catch (final BallotException eae) {
			LogUtil.error(eae, "Error trying to update ballot by id.");
			ballotData.getErrors().add(ResponseError.createError("Ballot", "N/A", "system.ballot.could.not.update"));
		} catch (final BallotBoxesBallotsBindingException bbbe) {
			LogUtil.error(bbbe, "Error trying to update ballot by id.");
			ballotData.getErrors().add(ResponseError.createError("BallotBox", "N/A", "system.ballot.could.not.update"));
		}

		return ballotData;
	}

	/**
	 * Are election event ids equal.
	 *
	 * @param resourceElectionEventId  the resource election event id
	 * @param requestedElectionEventId the requested election event id
	 * @return true, if successful
	 */
	private boolean areElectionEventIdsEqual(final String resourceElectionEventId, final String requestedElectionEventId) {
		return resourceElectionEventId.equals(requestedElectionEventId);
	}

	/**
	 * Builds the and save ballot.
	 *
	 * @param requestData the request data
	 * @param ballot      the ballot
	 */
	private void buildAndSaveBallot(final CreateUpdateBallotRequest requestData, final Ballot ballot) {

		ballotsContestsBindingService.unbindAllContestsFromBallot(ballot.getId());
		ballotToBallotBoxesBindingService.unbindBallotBoxesFromBallot(ballot.getId());

		final BallotBuilder ballotBuilder = new BallotBuilderImpl(ballot, requestData, ballot.getElectionEvent());
		final Ballot updateBallot = ballotBuilder.build();

		final Set<ContestsBallots> contestsBallots = ballotsContestsBindingService
				.bindContestsToBallot(updateBallot.getId(), requestData.getBoundContestIds());

		updateBallot.setContestsBallots(contestsBallots);

		final Set<BallotBox> ballotBoxes = ballotToBallotBoxesBindingService
				.bindBallotBoxesToBallot(updateBallot.getId(), requestData.getBoundBallotBoxIds());

		updateBallot.setBallotBoxes(ballotBoxes);

		LogUtil.debug(ActionOnResource.UPDATE, "OBJECT_ID=" + updateBallot.getId() + " Updating ballot with title: " + updateBallot.getTitle());

		final Ballot updatedBallot = ballotRepository.save(updateBallot);
		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedBallot.getId() + " Updated ballot.");
	}

	/**
	 * Builds the ballot data.
	 *
	 * @param updatedBallot the updated ballot
	 * @param ballotData    the ballot data
	 */
	private void buildBallotData(final Ballot updatedBallot, final BallotData ballotData) {
		ballotData.getBallots().add(updatedBallot);
		ballotData.setElectionEventTitle(updatedBallot.getElectionEvent().getTitle());
	}

	/**
	 * Store new ballot.
	 *
	 * @param newBallot            the new ballot
	 * @param createBallotResponse the create ballot response
	 */
	private void storeNewBallot(final Ballot newBallot, final CreateBallotResponse createBallotResponse) {

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(newBallot.getElectionEvent().getId());

		if (electionEventCounters == null) {
			createBallotResponse.getErrors().add(ResponseError.createError("ElectionEventCountersService", "id", "system.ballot.counter.not.found"));
		} else {
			LogUtil.debug(ActionOnResource.CREATE, "Creating ballot with title: " + newBallot.getTitle());

			ballotRepository.save(newBallot);
			electionEventCountersService.updateCount(electionEventCounters, newBallot);

			LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newBallot.getId() + " New ballot created.");
			LogUtil.debug("Number of ballots in the election event is: " + electionEventCounters.getBallotsCount());
		}
	}

	/**
	 * Builds the ballot page request and send it.
	 *
	 * @param electionEvent   the election event
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the ballot page
	 */
	private BallotPage buildBallotPageRequestAndSendIt(final ElectionEvent electionEvent, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections) {

		BallotPage ballotPage;

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<Ballot> page;

		try {
			page = ballotRepository.findByElectionEvent(electionEvent, pageRequest);

			ballotPage = buildBallotPage(page, electionEvent.getId(), electionEvent.getTitle());

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to build the ballot page request and send it.");
			ballotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");
		}
		return ballotPage;
	}

	/**
	 * Builds the ballot page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the ballot page
	 */
	private BallotPage buildBallotPage(final Page<Ballot> page, final String electionEventId, final String electionEventTitle) {

		final BallotPage ballotPage;

		if (page == null) {
			ballotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");
		} else {
			ballotPage = new BallotPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(), page.getNumberOfElements(),
					page.getContent(), electionEventId, electionEventTitle);
		}

		return ballotPage;
	}
}
