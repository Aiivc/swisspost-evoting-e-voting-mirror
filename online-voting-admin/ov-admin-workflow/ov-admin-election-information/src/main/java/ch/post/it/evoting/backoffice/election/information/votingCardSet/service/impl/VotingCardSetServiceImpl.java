/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetBuilder;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.exception.VotingCardSetException;

/**
 * The Class VotingCardSetServiceImpl.
 */
@Service
public class VotingCardSetServiceImpl implements VotingCardSetService {

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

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
	 * The voting card sets and ballot boxes binding service.
	 */
	@Autowired
	private VotingCardSetsAndBallotBoxesBindingService votingCardSetsAndBallotBoxesBindingService;

	/**
	 * Gets the voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the voting card sets
	 */
	@Override
	public VotingCardSetPage getVotingCardSets(final String electionEventId, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting voting card sets.");

		VotingCardSetPage votingCardSetPage = null;

		try {
			final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

			if (!electionEvent.isPresent()) {
				votingCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
				votingCardSetPage.getErrors().add(ResponseError.createError("ElectionEvent", "id", "system.electionEvent.not.found"));
			} else {
				votingCardSetPage = buildVotingCardSetPageRequestAndSendIt(electionEvent.get(), pageNumber, pageSize, orderFieldNames, orderDirections);
			}
		} catch (final PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to get the voting card sets.");
			votingCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
			votingCardSetPage.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "property.reference.exception"));
		}
		LogUtil.info("Number of voting card sets retrieved: " + votingCardSetPage.getTotalElements());

		return votingCardSetPage;
	}

	/**
	 * Creates the voting card set.
	 *
	 * @param requestData the request data
	 * @return the creates the voting card set response
	 */
	@Override
	@Transactional
	public CreateVotingCardSetResponse createVotingCardSet(final CreateUpdateVotingCardSetRequest requestData) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating voting card set...");

		final String electionEventId = requestData.getElectionEventId();

		final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

		final CreateVotingCardSetResponse createVotingCardSetResponse = new CreateVotingCardSetResponse();

		try {
			final VotingCardSetBuilder votingCardSetBuilder = new VotingCardSetBuilderImpl(requestData, electionEvent.orElseThrow(() -> new VotingCardSetException("no matching election event")));

			final VotingCardSet newVotingCardSet = votingCardSetBuilder.build();

			storeNewVotingCardSet(newVotingCardSet, createVotingCardSetResponse);

			createVotingCardSetResponse.setId(newVotingCardSet.getId());
			createVotingCardSetResponse.setElectionEventId(electionEventId);

		} catch (final VotingCardSetException eee) {
			LogUtil.error(eee, "Error trying to create the voting card set.");
			createVotingCardSetResponse.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "system.votingCardSet.could.not.create"));
		}

		return createVotingCardSetResponse;
	}

	/**
	 * Gets the voting card set by id.
	 *
	 * @param votingCardSetId the voting card set id
	 * @return the voting card set by id
	 */
	@Override
	public VotingCardSetData getVotingCardSetById(final String votingCardSetId) {

		LogUtil.debug(ActionOnResource.READ, "Getting voting card set with id: " + votingCardSetId);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		final Optional<VotingCardSet> votingCardSet = votingCardSetRepository.findById(votingCardSetId);

		if (!votingCardSet.isPresent()) {
			LogUtil.error("OBJECT_ID=" + votingCardSetId + " Voting card set not found");
			votingCardSetData.getErrors().add(ResponseError.createError("VotingCardSet", "id", "system.votingCardSet.not.found"));
		} else {
			final VotingCardSet cardSet = votingCardSet.get();
			votingCardSetData.setElectionEventTitle(cardSet.getElectionEvent().getTitle());
			votingCardSetData.getVotingCardSets().add(cardSet);
		}

		return votingCardSetData;
	}

	/**
	 * Update voting card set by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the voting card set data
	 */
	@Override
	@Transactional
	public VotingCardSetData updateVotingCardSetById(final CreateUpdateVotingCardSetRequest requestData, final String id) {

		LogUtil.debug("Updating voting card set...");

		final VotingCardSetData votingCardSetData = new VotingCardSetData();

		try {
			final Optional<VotingCardSet> votingCardSet = votingCardSetRepository.findById(id);

			if (!votingCardSet.isPresent() || requestData == null) {
				votingCardSetData.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "entity.not.found"));
			} else if (votingCardSet.get().getStatus().equals(Status.LOCKED)) {
				votingCardSetData.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "votingCardSet.could.not.update"));
			} else if (areElectionEventIdsEqual(votingCardSet.get().getElectionEvent().getId(), requestData.getElectionEventId())) {
				buildAndSaveVotingCardSet(requestData, votingCardSet.get());
				buildVotingCardSetData(votingCardSet.get(), votingCardSetData);
			} else {
				votingCardSetData.getErrors()
						.add(ResponseError.createError("VotingCardSet", "electionEventId", "votingCardSet.election.event.id.error"));
			}
		} catch (final VotingCardSetException eee) {
			LogUtil.error(eee, "Error trying to update voting card set by id.");
			votingCardSetData.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "system.votingCardSet.could.not.update"));
		}

		return votingCardSetData;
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
	 * Builds the voting card set page request and send it.
	 *
	 * @param electionEvent   the election event
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the voting card set page
	 */
	private VotingCardSetPage buildVotingCardSetPageRequestAndSendIt(final ElectionEvent electionEvent, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		VotingCardSetPage votingCardSetPage;

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<VotingCardSet> page;

		try {
			page = votingCardSetRepository.findByElectionEvent(electionEvent, pageRequest);

			votingCardSetPage = buildVotingCardSetPage(page, electionEvent.getId(), electionEvent.getTitle());

		} catch (final PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to build the voting card set page request and send it.");
			votingCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<VotingCardSet>(), "N/A", "N/A");
		}

		return votingCardSetPage;
	}

	/**
	 * Builds the voting card set page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the voting card set page
	 */
	private VotingCardSetPage buildVotingCardSetPage(final Page<VotingCardSet> page, final String electionEventId, final String electionEventTitle) {

		final VotingCardSetPage votingCardSetPage;

		if (page == null) {
			votingCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<>(), "N/A", "N/A");
		} else {
			votingCardSetPage = new VotingCardSetPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(),
					page.getNumberOfElements(), page.getContent(), electionEventId, electionEventTitle);
		}

		return votingCardSetPage;
	}

	/**
	 * Store new voting card set.
	 *
	 * @param newVotingCardSet            the new voting card set
	 * @param createVotingCardSetResponse the create voting card set response
	 */
	private void storeNewVotingCardSet(final VotingCardSet newVotingCardSet, final CreateVotingCardSetResponse createVotingCardSetResponse) {

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository
				.findByElectionEventId(newVotingCardSet.getElectionEvent().getId());

		if (electionEventCounters == null) {
			createVotingCardSetResponse.getErrors()
					.add(ResponseError.createError("ElectionEventCountersService", "id", "system.votingCardSet.counter.not.found"));
		} else {
			LogUtil.debug(ActionOnResource.CREATE, "Creating voting card set with title: " + newVotingCardSet.getTitle());

			votingCardSetRepository.save(newVotingCardSet);
			electionEventCountersService.updateCount(electionEventCounters, newVotingCardSet);

			LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newVotingCardSet.getId() + " New voting card set created.");
			LogUtil.debug("Count of voting card sets in this election event is: " + electionEventCounters.getVotingCardSetsCount());
		}
	}

	/**
	 * Builds the and save voting card set.
	 *
	 * @param requestData   the request data
	 * @param votingCardSet the voting card set
	 */
	private void buildAndSaveVotingCardSet(final CreateUpdateVotingCardSetRequest requestData, final VotingCardSet votingCardSet) {

		final VotingCardSetBuilder votingCardSetBuilder = new VotingCardSetBuilderImpl(votingCardSet, requestData, votingCardSet.getElectionEvent());

		final VotingCardSet updateVotingCardSet = votingCardSetBuilder.build();

		votingCardSetsAndBallotBoxesBindingService.bindBallotBoxToVotingCardSet(updateVotingCardSet, requestData.getBoundBallotBoxId());

		final VotingCardSet updatedVotingCardSet = votingCardSetRepository.save(updateVotingCardSet);
		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedVotingCardSet.getId() + " Updated voting card set.");
	}

	/**
	 * Builds the voting card set data.
	 *
	 * @param updatedVotingCardSet the updated voting card set
	 * @param votingCardSetData    the voting card set data
	 */
	private void buildVotingCardSetData(final VotingCardSet updatedVotingCardSet, final VotingCardSetData votingCardSetData) {
		votingCardSetData.getVotingCardSets().add(updatedVotingCardSet);
		votingCardSetData.setElectionEventTitle(updatedVotingCardSet.getElectionEvent().getTitle());
	}
}
