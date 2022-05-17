/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.AuthorityBuilder;
import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.exception.ElectoralAuthorityException;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralBoardMemberRepository;

/**
 * The Class ElectoralAuthorityServiceImpl.
 */
@Service
public class ElectoralAuthorityServiceImpl implements ElectoralAuthorityService {

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * The election event counters service.
	 */
	@Autowired
	private ElectionEventCountersService electionEventCountersService;

	/**
	 * The election event counters repository.
	 */
	@Autowired
	private ElectionEventCountersRepository electionEventCountersRepository;

	@Autowired
	private ElectoralBoardMemberRepository electoralBoardMemberRepository;

	/**
	 * The electoral authority and ballot boxes binding service.
	 */
	@Autowired
	private ElectoralAuthorityAndBallotBoxesBindingService electoralAuthorityAndBallotBoxesBindingService;

	/**
	 * Gets the electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the electoral authorities
	 */
	@Override
	public ElectoralAuthorityPage getElectoralAuthorities(final String electionEventId, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting electoral authorities");

		ElectoralAuthorityPage electoralAuthorityPage = null;
		try {
			final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

			if (!electionEvent.isPresent()) {
				electoralAuthorityPage = new ElectoralAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<ElectoralAuthority>(), "N/A", "N/A");
				electoralAuthorityPage.getErrors().add(ResponseError.createError("ElectionEvent", "id", "system.electionEvent.not.found"));
			} else {
				electoralAuthorityPage = buildElectoralAuthorityPageRequestAndSendIt(electionEvent.get(), pageNumber, pageSize, orderFieldNames,
						orderDirections);
			}
		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the electoral authorities.");
			electoralAuthorityPage = new ElectoralAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<ElectoralAuthority>(), "N/A", "N/A");
			electoralAuthorityPage.getErrors().add(ResponseError.createError("ElectoralAuthority", "N/A", "property.reference.exception"));
		}
		LogUtil.debug("Number of electoral authorities retrieved: " + electoralAuthorityPage.getTotalElements());

		return electoralAuthorityPage;
	}

	/**
	 * Creates the electoral authority.
	 *
	 * @param requestData the request data
	 * @return the creates the electoral authority response
	 */
	@Override
	@Transactional
	public CreateElectoralAuthorityResponse createElectoralAuthority(final CreateUpdateElectoralAuthorityRequest requestData) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating Electoral Authority...");

		final String electionEventId = requestData.getElectionEventId();

		final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = new CreateElectoralAuthorityResponse();

		try {
			final AuthorityBuilder electoralAuthorityBuilder = new ElectoralAuthorityBuilderImpl(requestData, electionEvent.orElse(null));

			final ElectoralAuthority newElectoralAuthority = (ElectoralAuthority) electoralAuthorityBuilder.build();

			storeNewElectoralAuthority(newElectoralAuthority, createElectoralAuthorityResponse);

			createElectoralAuthorityResponse.setElectionEventId(electionEventId);
			createElectoralAuthorityResponse.setId(newElectoralAuthority.getId());

		} catch (final ElectoralAuthorityException eae) {
			LogUtil.error(eae, "Error trying to create the electoral authority.");
			createElectoralAuthorityResponse.getErrors()
					.add(ResponseError.createError("ElectoralAuthority", "N/A", "system.electoralAuthority.could.not.create"));
		}

		return createElectoralAuthorityResponse;
	}

	/**
	 * Update electoral authority by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the electoral authority data
	 */
	@Override
	@Transactional
	public ElectoralAuthorityData updateElectoralAuthorityById(final CreateUpdateElectoralAuthorityRequest requestData, final String id) {

		LogUtil.debug("Updating Electoral Authority...");

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();

		try {
			final Optional<ElectoralAuthority> electoralAuthority = electoralAuthorityRepository.findById(id);

			if (!electoralAuthority.isPresent() || requestData == null) {
				electoralAuthorityData.getErrors().add(ResponseError.createError("ElectoralAuthority", "N/A", "entity.not.found"));
			} else if (electoralAuthority.get().getStatus().equals(Status.LOCKED)) {
				electoralAuthorityData.getErrors().add(ResponseError.createError("ElectoralAuthority", "N/A", "electoralAuthority.could.not.update"));
			} else if (areElectionEventIdsEqual(electoralAuthority.get().getElectionEvent().getId(), requestData.getElectionEventId())) {
				buildAndSaveElectoralAuthority(requestData, electoralAuthority.get());
				buildElectoralAuthorityData(electoralAuthority.get(), electoralAuthorityData);
			} else {
				electoralAuthorityData.getErrors()
						.add(ResponseError.createError("ElectoralAuthority", "electionEventId", "electoralAuthority.election.event.id.error"));
			}
		} catch (final ElectoralAuthorityException eae) {
			LogUtil.error(eae, "Error trying to update electoral authority by id.");
			electoralAuthorityData.getErrors()
					.add(ResponseError.createError("ElectoralAuthority", "N/A", "system.electoralAuthority.could.not.update"));
		}

		return electoralAuthorityData;
	}

	/**
	 * Gets the electoral authority by id.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @return the electoral authority data
	 */
	@Override
	public ElectoralAuthorityData getElectoralAuthorityById(final String electoralAuthorityId) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + electoralAuthorityId + " Getting electoral authority.");

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		final Optional<ElectoralAuthority> electoralAuthority = electoralAuthorityRepository.findById(electoralAuthorityId);

		if (!electoralAuthority.isPresent()) {
			LogUtil.info("OBJECT_ID=" + electoralAuthorityId + " Electoral authority not found");
			electoralAuthorityData.getErrors().add(ResponseError.createError("ElectoralAuthority", "id", "system.electoralAuthority.not.found"));
		} else {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electoralAuthorityId + " Got electoral authority.");
			electoralAuthorityData.setElectionEventTitle(electoralAuthority.get().getElectionEvent().getTitle());
			electoralAuthorityData.getElectoralAuthorities().add(electoralAuthority.get());
		}
		return electoralAuthorityData;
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
	 * Builds the and save electoral authority.
	 *
	 * @param requestData        the request data
	 * @param electoralAuthority the electoral authority
	 */
	private void buildAndSaveElectoralAuthority(final CreateUpdateElectoralAuthorityRequest requestData, final ElectoralAuthority electoralAuthority) {

		electoralAuthorityAndBallotBoxesBindingService.unbindBallotBoxesFromElectoralAuthority(electoralAuthority.getId());

		electoralBoardMemberRepository.deleteAll(electoralAuthority.getElectoralBoardMembers());

		final AuthorityBuilder electoralAuthorityBuilder = new ElectoralAuthorityBuilderImpl(electoralAuthority, requestData,
				electoralAuthority.getElectionEvent());

		final ElectoralAuthority electAuthority = (ElectoralAuthority) electoralAuthorityBuilder.build();

		final Set<BallotBox> ballotBoxes = electoralAuthorityAndBallotBoxesBindingService
				.bindBallotBoxesToElectoralAuthority(electAuthority.getId(), requestData.getBoundBallotBoxIds());

		electAuthority.setBallotBoxes(ballotBoxes);

		LogUtil.debug(ActionOnResource.UPDATE,
				"OBJECT_ID=" + electAuthority.getId() + " Updating electoral authority with title: " + electAuthority.getTitle());

		final ElectoralAuthority updatedElectoralAuthority = electoralAuthorityRepository.save(electAuthority);
		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedElectoralAuthority.getId() + " Updated electoral authority.");
	}

	/**
	 * Builds the electoral authority data.
	 *
	 * @param updatedElectoralAuthority the updated electoral authority
	 * @param electoralAuthorityData    the electoral authority data
	 */
	private void buildElectoralAuthorityData(final ElectoralAuthority updatedElectoralAuthority,
			final ElectoralAuthorityData electoralAuthorityData) {
		electoralAuthorityData.getElectoralAuthorities().add(updatedElectoralAuthority);
		electoralAuthorityData.setElectionEventTitle(updatedElectoralAuthority.getElectionEvent().getTitle());
	}

	/**
	 * Builds the electoral authority page request and send it.
	 *
	 * @param electionEvent   the election event
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the electoral authority page
	 */
	private ElectoralAuthorityPage buildElectoralAuthorityPageRequestAndSendIt(final ElectionEvent electionEvent, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		ElectoralAuthorityPage electoralAuthorityPage;

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<ElectoralAuthority> page;

		try {
			page = electoralAuthorityRepository.findByElectionEvent(electionEvent, pageRequest);

			electoralAuthorityPage = buildElectoralAuthorityPage(page, electionEvent.getId(), electionEvent.getTitle());

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to build electoral authority page request and send it.");
			electoralAuthorityPage = new ElectoralAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<ElectoralAuthority>(), "N/A", "N/A");
		}
		return electoralAuthorityPage;
	}

	/**
	 * Builds the electoral authority page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the electoral authority page
	 */
	private ElectoralAuthorityPage buildElectoralAuthorityPage(final Page<ElectoralAuthority> page, final String electionEventId,
			final String electionEventTitle) {

		final ElectoralAuthorityPage electoralAuthorityPage;

		if (page == null) {
			electoralAuthorityPage = new ElectoralAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<ElectoralAuthority>(), "N/A", "N/A");
		} else {
			electoralAuthorityPage = new ElectoralAuthorityPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(),
					page.getNumberOfElements(), page.getContent(), electionEventId, electionEventTitle);
		}

		return electoralAuthorityPage;
	}

	/**
	 * Store new electoral authority.
	 *
	 * @param newElectoralAuthority            the new electoral authority
	 * @param createElectoralAuthorityResponse the create electoral authority response
	 */
	private void storeNewElectoralAuthority(final ElectoralAuthority newElectoralAuthority,
			final CreateElectoralAuthorityResponse createElectoralAuthorityResponse) {

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository
				.findByElectionEventId(newElectoralAuthority.getElectionEvent().getId());

		if (electionEventCounters == null) {
			createElectoralAuthorityResponse.getErrors()
					.add(ResponseError.createError("ElectionEventCountersService", "id", "system.electoralAuthority.counter.not.found"));
		} else {

			LogUtil.debug(ActionOnResource.CREATE, "Creating electoral authority with title: " + newElectoralAuthority.getTitle());

			electoralAuthorityRepository.save(newElectoralAuthority);
			electionEventCountersService.updateCount(electionEventCounters, newElectoralAuthority);

			LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newElectoralAuthority.getId() + " New electoral authority created.");

			LogUtil.debug("Election Event Counters for electoral authority is: " + electionEventCounters.getElectionAuthoritiesCount());
		}
	}
}
