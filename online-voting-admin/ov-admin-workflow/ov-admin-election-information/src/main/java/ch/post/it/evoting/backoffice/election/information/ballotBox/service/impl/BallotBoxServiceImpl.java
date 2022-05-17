/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxBuilder;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.exception.BallotBoxException;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesElectoralAuthoritiesBindingException;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.VotingCardSetsBallotBoxesBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class BallotBoxServiceImpl.
 */
@Service
public class BallotBoxServiceImpl implements BallotBoxService {

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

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
	 * The voting card sets ballot boxes binding service.
	 */
	@Autowired
	private VotingCardSetsAndBallotBoxesBindingService votingCardSetsBallotBoxesBindingService;

	/**
	 * The ballot to ballot boxes binding service.
	 */
	@Autowired
	private BallotAndBallotBoxesBindingService ballotToBallotBoxesBindingService;

	/**
	 * The electoral authority and ballot boxes binding service.
	 */
	@Autowired
	private ElectoralAuthorityAndBallotBoxesBindingService electoralAuthorityAndBallotBoxesBindingService;

	/**
	 * Gets the ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the ballot boxes
	 */
	@Override
	public BallotBoxPage getBallotBoxes(final String electionEventId, final Status status, final BallotBoxType type, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting ballot boxes");

		BallotBoxPage ballotBoxPage = null;
		try {
			final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

			if (!electionEvent.isPresent()) {
				ballotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
				ballotBoxPage.getErrors().add(ResponseError.createError("ElectionEvent", "id", "system.electionEvent.not.found"));
			} else {
				ballotBoxPage = buildBallotBoxPageRequestAndSendIt(electionEvent.get(), status, type, pageNumber, pageSize, orderFieldNames,
						orderDirections);
			}
		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the ballot boxes.");
			ballotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
			ballotBoxPage.getErrors().add(ResponseError.createError("BallotBox", "N/A", "property.reference.exception"));
		}
		LogUtil.debug("Number of ballot boxes retrieved: " + ballotBoxPage.getTotalElements());

		return ballotBoxPage;
	}

	/**
	 * Creates the ballot box.
	 *
	 * @param requestData the request data
	 * @param languageTag the language tag
	 * @return the creates the ballot box response
	 */
	@Override
	@Transactional
	public CreateBallotBoxResponse createBallotBox(final CreateUpdateBallotBoxRequest requestData, final String languageTag) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating ballot box...");

		final String electionEventId = requestData.getElectionEventId();

		final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

		final CreateBallotBoxResponse createBallotBoxResponse = new CreateBallotBoxResponse();

		try {
			final BallotBoxBuilder ballotBoxBuilder = new BallotBoxBuilderImpl(requestData, electionEvent.orElse(null), languageTag);

			final BallotBox newBallotBox = ballotBoxBuilder.build();

			storeNewBallotBox(newBallotBox, createBallotBoxResponse);

			createBallotBoxResponse.setId(newBallotBox.getId());
			createBallotBoxResponse.setElectionEventId(electionEventId);

		} catch (final BallotBoxException bbe) {
			LogUtil.error(bbe, "Error trying to create the ballot box.");
			createBallotBoxResponse.getErrors().add(ResponseError.createError("BallotBox", "N/A", "system.ballotBox.could.not.create"));
		}

		return createBallotBoxResponse;
	}

	/**
	 * Gets the ballot box by id.
	 *
	 * @param ballotBoxId the ballot box id
	 * @return the ballot box by id
	 */
	@Override
	public BallotBoxData getBallotBoxById(final String ballotBoxId) {

		LogUtil.debug("Getting ballot box with id: " + ballotBoxId);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		final Optional<BallotBox> ballotBox = ballotBoxRepository.findById(ballotBoxId);

		if (!ballotBox.isPresent()) {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotBoxId + " Ballot ballot box not found");
			ballotBoxData.getErrors().add(ResponseError.createError("BallotBox", "id", "system.ballotBox.not.found"));
		} else {
			ballotBoxData.setElectionEventTitle(ballotBox.get().getElectionEvent().getTitle());
			ballotBoxData.getBallotBoxes().add(ballotBox.get());
		}

		return ballotBoxData;
	}

	/**
	 * Update ballot box by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @param languageTag the language tag
	 * @return the ballot box data
	 */
	@Override
	@Transactional
	public BallotBoxData updateBallotBoxById(final CreateUpdateBallotBoxRequest requestData, final String id, final String languageTag) {

		LogUtil.debug(ActionOnResource.UPDATE, "Updating Ballot Box...");

		final BallotBoxData ballotBoxData = new BallotBoxData();

		try {
			final Optional<BallotBox> ballotBox = ballotBoxRepository.findById(id);

			if (!ballotBox.isPresent() || requestData == null) {
				ballotBoxData.getErrors().add(ResponseError.createError("BallotBox", "N/A", "entity.not.found"));
			} else if (ballotBox.get().getStatus().equals(Status.LOCKED)) {
				ballotBoxData.getErrors().add(ResponseError.createError("BallotBox", "N/A", "ballotBox.could.not.update"));
			} else if (areElectionEventIdsEqual(ballotBox.get().getElectionEvent().getId(), requestData.getElectionEventId())) {
				buildAndSaveBallotBox(requestData, ballotBox.get(), languageTag);
				buildBallotBoxData(ballotBox.get(), ballotBoxData);
			} else {
				ballotBoxData.getErrors().add(ResponseError.createError("BallotBox", "electionEventId", "ballotBox.election.event.id.error"));
			}
		} catch (final BallotBoxException bbe) {
			LogUtil.error(bbe, "Error trying to update ballot box by id.");
			ballotBoxData.getErrors().add(ResponseError.createError("BallotBox", "N/A", "system.ballotBox.could.not.update"));
		} catch (final VotingCardSetsBallotBoxesBindingException ex) {
			LogUtil.error(ex, "Error trying to update ballot box by id.");
			ballotBoxData.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "system.ballotBox.could.not.update"));
		} catch (final BallotBoxesElectoralAuthoritiesBindingException ex) {
			LogUtil.error(ex, "Error trying to update ballot box by id.");
			ballotBoxData.getErrors().add(ResponseError.createError("ElectoralAuthority", "N/A", "system.ballotBox.could.not.update"));
		}

		return ballotBoxData;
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
	 * Store new ballot box.
	 *
	 * @param newBallotBox            the new ballot box
	 * @param createBallotBoxResponse the create ballot box response
	 */
	private void storeNewBallotBox(final BallotBox newBallotBox, final CreateBallotBoxResponse createBallotBoxResponse) {

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(newBallotBox.getElectionEvent().getId());

		LogUtil.debug(ActionOnResource.CREATE, "Creating ballot box with title: " + newBallotBox.getTitle());

		if (electionEventCounters == null) {
			createBallotBoxResponse.getErrors()
					.add(ResponseError.createError("ElectionEventCountersService", "id", "system.ballotBox.counter.not.found"));
		} else {
			ballotBoxRepository.save(newBallotBox);
			electionEventCountersService.updateCount(electionEventCounters, newBallotBox);

			LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newBallotBox.getId() + " New ballot box created.");
			LogUtil.debug("Number of ballot boxes in the election event is: " + electionEventCounters.getBallotBoxesCount());
		}
	}

	/**
	 * Builds the and save ballot box.
	 *
	 * @param requestData the request data
	 * @param ballotBox   the ballot box
	 * @param languageTag the language tag
	 */
	private void buildAndSaveBallotBox(final CreateUpdateBallotBoxRequest requestData, final BallotBox ballotBox, final String languageTag) {

		votingCardSetsBallotBoxesBindingService.unbindVotingCardSetsFromBallotBox(ballotBox.getId());

		final BallotBoxBuilder ballotBoxBuilder = new BallotBoxBuilderImpl(ballotBox, requestData, ballotBox.getElectionEvent(), languageTag);

		final BallotBox updateBallotBox = ballotBoxBuilder.build();

		LogUtil.debug(ActionOnResource.UPDATE,
				"OBJECT_ID=" + updateBallotBox.getId() + " Updating ballot box with title: " + updateBallotBox.getTitle());

		final Set<VotingCardSet> votingCardSets = votingCardSetsBallotBoxesBindingService
				.bindVotingCardSetsToBallotBox(updateBallotBox.getId(), requestData.getBoundVotingCardSetIds());

		updateBallotBox.setVotingCardSets(votingCardSets);

		ballotToBallotBoxesBindingService.bindBallotToBallotBox(updateBallotBox, requestData.getBoundBallotId());

		electoralAuthorityAndBallotBoxesBindingService.bindElectoralAuthorityToBallotBox(updateBallotBox, requestData.getBoundElectoralAuthorityId());

		final BallotBox updatedBallotBox = ballotBoxRepository.save(updateBallotBox);
		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedBallotBox.getId() + " Updated ballot box.");
	}

	/**
	 * Builds the ballot box data.
	 *
	 * @param updatedBallotBox the updated ballot box
	 * @param ballotBoxData    the ballot box data
	 */
	private void buildBallotBoxData(final BallotBox updatedBallotBox, final BallotBoxData ballotBoxData) {
		ballotBoxData.getBallotBoxes().add(updatedBallotBox);
		ballotBoxData.setElectionEventTitle(updatedBallotBox.getElectionEvent().getTitle());
	}

	/**
	 * Builds the ballot box page request and send it.
	 *
	 * @param electionEvent   the election event
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the ballot box page
	 */
	private BallotBoxPage buildBallotBoxPageRequestAndSendIt(final ElectionEvent electionEvent, final Status status, final BallotBoxType type,
			final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		BallotBoxPage ballotBoxPage;

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		final Page<BallotBox> page;

		try {
			refreshClosedBallotBoxes(electionEvent);

			if (status != null && type != null) {
				page = ballotBoxRepository.findByElectionEventByStatusByType(electionEvent.getId(), status, type, pageRequest);
			} else if (status == null && type == null) {
				page = ballotBoxRepository.findByElectionEvent(electionEvent, pageRequest);
			} else {
				throw new IllegalStateException("Both or none of ballot box status and type search values must be specified");
			}

			ballotBoxPage = buildBallotBoxPage(page, electionEvent.getId(), electionEvent.getTitle());

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to build the ballot box page request and send it.");
			ballotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
		}

		return ballotBoxPage;
	}

	/**
	 * Updates Locked ballot boxes that have expired to the Closed status
	 *
	 * @param electionEvent the electionEvent the ballot boxes belong to
	 */
	private void refreshClosedBallotBoxes(final ElectionEvent electionEvent) {

		final List<BallotBox> ballotBoxes = ballotBoxRepository.findByElectionEventStatus(electionEvent.getId(), Status.LOCKED);

		final long nowTimestamp = System.currentTimeMillis();

		ballotBoxes.stream()
				.filter(ballotBox -> ballotBox.getDateTo().getTime() - TimeZone.getTimeZone("GMT" + ballotBox.getTimeZone()).getRawOffset()
						< nowTimestamp).forEach(ballotBox -> {
					ballotBox.setStatus(Status.CLOSED);
					ballotBoxRepository.save(ballotBox);
				});

	}

	/**
	 * Builds the ballot box page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the ballot box page
	 */
	private BallotBoxPage buildBallotBoxPage(final Page<BallotBox> page, final String electionEventId, final String electionEventTitle) {

		final BallotBoxPage ballotBoxPage;

		if (page == null) {
			ballotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
		} else {
			ballotBoxPage = new BallotBoxPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(),
					page.getNumberOfElements(), page.getContent(), electionEventId, electionEventTitle);
		}

		return ballotBoxPage;
	}
}
