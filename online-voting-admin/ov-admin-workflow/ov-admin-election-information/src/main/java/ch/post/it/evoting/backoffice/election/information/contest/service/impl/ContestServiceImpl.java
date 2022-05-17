/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.ContestsBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestBuilder;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestResponse;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.exception.ContestException;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.election.representation.ElectionRepresentationService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ExtraDataTypeValueRepository;

/**
 * The Class ContestServiceImpl.
 */
@Service
public class ContestServiceImpl implements ContestService {

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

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
	 * The election event representation service.
	 */
	@Autowired
	private ElectionRepresentationService electionRepresentationService;

	@Autowired
	private BallotsAndContestsBindingService ballotsContestsBindingService;

	@Autowired
	private AttributeRepository attributeRepository;

	@Autowired
	private ExtraDataTypeValueRepository extraDataTypeValueRepository;

	/**
	 * Gets the contests for election event.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the contests for election event
	 */
	@Override
	public ContestPage getContestsForElectionEvent(final String electionEventId, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting contests");

		ContestPage contestPage;
		try {
			final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

			if (!electionEvent.isPresent()) {
				contestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
				contestPage.getErrors().add(ResponseError.createError("ElectionEvent", "id", "system.electionEvent.not.found"));
			} else {
				contestPage = buildPageRequestAndSendIt(electionEvent.get(), pageNumber, pageSize, orderFieldNames, orderDirections);
			}
		} catch (final PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to get contests for election event.");
			contestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
			contestPage.getErrors().add(ResponseError.createError("Contest", "N/A", "property.reference.exception"));
		}
		LogUtil.debug("Number of contests retrieved: " + contestPage.getTotalElements());

		return contestPage;
	}

	/**
	 * Gets the contest by id and contest type.
	 *
	 * @param contestId the contest id
	 * @return the contest by id
	 */
	@Override
	public ContestData getContestById(final String contestId) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + contestId + " Getting contest.");

		final ContestData contestData = new ContestData();

		final Optional<Contest> contest = contestRepository.findById(contestId);
		if (!contest.isPresent()) {
			LogUtil.error("OBJECT_ID=" + contestId + " Contest not found.");
			contestData.getErrors().add(ResponseError.createError("Contest", "id", "system.contest.not.found"));
		} else {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + contestId + " Got contest.");
			contestData.setElectionEventTitle(contest.get().getElectionEvent().getTitle());
			contestData.getContests().add(contest.get());
		}
		return contestData;
	}

	/**
	 * Builds the page request and send it.
	 *
	 * @param electionEvent   the election event
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the contest page
	 */
	private ContestPage buildPageRequestAndSendIt(final ElectionEvent electionEvent, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections) {
		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest paginationRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<Contest> pageResults;
		ContestPage pageRequest;
		try {
			pageResults = contestRepository.findByElectionEvent(electionEvent, paginationRequest);

			pageRequest = buildContestPage(electionEvent.getId(), electionEvent.getTitle(), pageResults);

		} catch (final PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to build the page request and send it.");
			pageRequest = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
		}
		return pageRequest;
	}

	/**
	 * Builds the contest page.
	 *
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @param pageResults        the page results
	 * @return the contest page
	 */
	private ContestPage buildContestPage(final String electionEventId, final String electionEventTitle, final Page<Contest> pageResults) {

		final ContestPage contestPage;

		if (pageResults == null) {
			contestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
		} else {
			contestPage = new ContestPage(pageResults.getSize(), pageResults.getTotalPages(), pageResults.getTotalElements(), pageResults.getNumber(),
					pageResults.getNumberOfElements(), pageResults.getContent(), electionEventId, electionEventTitle);
		}

		return contestPage;
	}

	@Override
	public CreateContestResponse createContest(final CreateContestRequest requestData) {
		LogUtil.debug(ActionOnResource.CREATE, "Creating contest...");

		final String electionEventId = requestData.getElectionEventId();

		final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

		final CreateContestResponse createContestResponse = new CreateContestResponse();

		try {
			final ContestBuilder contestBuilder = new ContestBuilderImpl(electionEvent.orElse(null), requestData);

			final Contest newContest = contestBuilder.build();

			storeNewContest(newContest, createContestResponse);

			createContestResponse.setElectionEventId(electionEventId);
			createContestResponse.setId(newContest.getId());

		} catch (final ContestException e) {
			LogUtil.error(e, e.getMessage());
			createContestResponse.getErrors().add(ResponseError.createError("Contest", "N/A", "system.contest.could.not.create"));
		}

		return createContestResponse;
	}

	@Override
	@Transactional
	public ContestData getContestToUpdate(final String electionEventId, final String id) {
		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + id + " Getting contest to update...");

		final ContestData contestData = new ContestData();

		try {

			final Optional<Contest> contest = contestRepository.findById(id);

			if (!contest.isPresent()) {
				contestData.getErrors().add(ResponseError.createError("Contest", "N/A", "entity.not.found"));
			} else if (contest.get().getStatus().equals(Status.LOCKED)) {
				contestData.getErrors().add(ResponseError.createError("Contest", "N/A", "contest.could.not.update"));
			} else if (areElectionEventIdsEqual(contest.get().getElectionEvent().getId(), electionEventId)) {
				buildContestData(contest.get(), contestData);
			} else {
				contestData.getErrors().add(ResponseError.createError("Contest", "electionEventId", "contest.election.event.id.error"));
			}
		} catch (final ContestException | ContestsBallotsBindingException ex) {
			LogUtil.error(ex, "Error trying to get contest to update.");
			contestData.getErrors().add(ResponseError.createError("Contest", "N/A", "system.contest.could.not.update"));
		}

		return contestData;
	}

	@Transactional
	@Override
	public void deleteOrphanAttributes(final Set<Attribute> attributesToRemove) {
		attributeRepository.deleteAllInBatch(attributesToRemove);
	}

	@Transactional
	@Override
	public void deleteOrphanExtraDataTypes(final Set<ExtraDataTypeValue> extraDataTypesToRemove) {

		extraDataTypeValueRepository.deleteAllInBatch(extraDataTypesToRemove);
	}

	@Transactional
	@Override
	public Contest buildAndSaveContest(final UpdateContestRequest updateContestRequest, final Contest existingContest) {

		LogUtil.debug(ActionOnResource.UPDATE, "OBJECT_ID=" + existingContest.getId() + " Updating contest...");

		final ContestBuilder contestBuilder = new ContestBuilderImpl(existingContest, updateContestRequest);

		final Contest contest = contestBuilder.build();

		ballotsContestsBindingService.unbindAffectedBallotsAndReorderContestsInThem(contest, updateContestRequest.getBoundBallotIds());

		ballotsContestsBindingService.bindBallotsToContest(contest, updateContestRequest.getBoundBallotIds());

		LogUtil.debug(ActionOnResource.UPDATE, "OBJECT_ID=" + contest.getId() + " Updating contest with title: " + contest.getTitle());

		final Contest updatedContest = contestRepository.save(contest);

		final Set<Option> options = updatedContest.getQuestions().stream().map(Question::getOptions).flatMap(Collection::stream)
				.collect(Collectors.toSet());

		electionRepresentationService.assignElectionRepresentations(updatedContest.getElectionEvent(), options);

		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedContest.getId() + " Updated contest.");

		return updatedContest;
	}

	@Override
	public ContestData updateContestTranslationsById(final UpdateContestRequest requestData, final String id) {
		LogUtil.debug(ActionOnResource.UPDATE, "OBJECT_ID=" + id + " Updating translations of contest...");

		final ContestData contestData = new ContestData();

		try {
			final Optional<Contest> contest = contestRepository.findById(id);

			if (!contest.isPresent() || requestData == null) {
				contestData.getErrors().add(ResponseError.createError("Contest", "N/A", "entity.not.found"));
			} else if (contest.get().getStatus().equals(Status.LOCKED)) {
				contestData.getErrors().add(ResponseError.createError("Contest", "N/A", "contest.could.not.update"));
			} else if (areElectionEventIdsEqual(contest.get().getElectionEvent().getId(), requestData.getElectionEventId())) {
				final Contest updatedContest = buildAndSaveContestTranslations(requestData, contest.get());
				buildContestData(updatedContest, contestData);
			} else {
				contestData.getErrors().add(ResponseError.createError("Contest", "electionEventId", "contest.election.event.id.error"));
			}
		} catch (final ContestException | ContestsBallotsBindingException e) {
			LogUtil.error(e, e.getMessage());
			contestData.getErrors().add(ResponseError.createError("Contest", "N/A", "system.contest.could.not.update"));
		}

		return contestData;
	}

	private void buildContestData(final Contest updatedContest, final ContestData contestData) {
		contestData.getContests().add(updatedContest);
		contestData.setElectionEventTitle(updatedContest.getElectionEvent().getTitle());
	}

	private Contest buildAndSaveContestTranslations(final UpdateContestRequest requestData, final Contest contest) {

		contest.addContestTranslations(requestData.getContestTranslations());

		final Contest updatedContest = contestRepository.save(contest);

		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedContest.getId() + " Updated contest translations.");

		return updatedContest;
	}

	private boolean areElectionEventIdsEqual(final String resourceElectionEventId, final String requestedElectionEventId) {
		return resourceElectionEventId.equals(requestedElectionEventId);
	}

	/**
	 * Validate and store contest.
	 *
	 * @param newContest            the new contest
	 * @param createContestResponse the create contest response
	 */
	private void storeNewContest(final Contest newContest, final CreateContestResponse createContestResponse) {

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(newContest.getElectionEvent().getId());

		if (electionEventCounters == null) {
			createContestResponse.getErrors().add(ResponseError.createError("ElectionEventCounters", "id", "system.contest.counter.not.found"));
		} else {
			LogUtil.debug(ActionOnResource.CREATE, "Creating contest with title: " + newContest.getTitle());

			final Contest savedContest = contestRepository.save(newContest);

			final Set<Option> options = savedContest.getQuestions().stream().map(Question::getOptions).flatMap(Collection::stream)
					.collect(Collectors.toSet());

			electionRepresentationService.assignElectionRepresentations(savedContest.getElectionEvent(), options);

			electionEventCountersService.updateCount(electionEventCounters, savedContest);

			LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newContest.getId() + " Contest created.");
			LogUtil.debug("Number of contests in the election event is: " + electionEventCounters.getContestsCount());
		}
	}
}
