/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.ElectionEventsAdministrationAuthoritiesBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventBuilder;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.BusinessObjectCounters;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.election.event.service.exception.ElectionEventException;
import ch.post.it.evoting.backoffice.election.information.election.representation.ElectionRepresentationService;
import ch.post.it.evoting.backoffice.election.information.encryptionParameters.service.EncryptionParametersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.ElectionEventSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.backoffice.election.information.tenant.TenantService;

/**
 * The Class ElectionEventServiceImpl.
 */
@Service
class ElectionEventServiceImpl implements ElectionEventService {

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

	@Autowired
	private TenantService tenantService;

	/**
	 * The election event settings repository.
	 */
	@Autowired
	private ElectionEventSettingsService electionEventSettingsService;

	/**
	 * The election event encryption parameters service.
	 */
	@Autowired
	private EncryptionParametersService encryptionParametersService;

	/**
	 * The electionRepresentation service.
	 */
	@Autowired
	private ElectionRepresentationService electionRepresentationService;

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * The administration authority and election events binding service.
	 */
	@Autowired
	private AdministrationAuthorityAndElectionEventsBindingService administrationAuthorityAndElectionEventsBindingService;

	/**
	 * Gets the election events.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the election events
	 */
	@Override
	public ElectionEventPage getElectionEvents(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting election events...");

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest paginationRequest = PageRequest.of(pageNumber, pageSize, sorting);

		ElectionEventPage electionEventPage;
		Page<ElectionEvent> pageResults;

		try {
			pageResults = electionEventRepository.findAll(paginationRequest);

			electionEventPage = buildElectionEventsPage(pageResults);

		} catch (final PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying get the election events.");
			electionEventPage = new ElectionEventPage(0, 0, 0L, 0, 0, new ArrayList<ElectionEvent>());
		}

		LogUtil.debug("Number of election events retrieved: " + electionEventPage.getTotalElements());

		return electionEventPage;
	}

	/**
	 * Creates the election event.
	 *
	 * @param requestData the request data
	 * @param languageTag the language tag
	 * @return the creates the election event response
	 */
	@Override
	@Transactional
	public CreateElectionEventResponse createElectionEvent(final CreateUpdateElectionEventRequest requestData, final String languageTag) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating election event...");

		final CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();

		try {

			final ElectionEventBuilder electionEventBuilder = new ElectionEventBuilderImpl(requestData, languageTag, getSettings(),
					tenantService.getTenantById(requestData.getTenantId()));
			final ElectionEvent electionEvent = electionEventBuilder.build();

			// store EncryptionParameters
			final EncryptionParameters encryptionParameters = new EncryptionParameters(requestData.getP(), requestData.getQ(), requestData.getG(),
					requestData.getRepresentationsFile(), requestData.getRepresentationsFileSignature(), requestData.getEncryptionParametersFile());
			encryptionParameters.setId(PrimaryKeyGenerator.generate());
			encryptionParametersService.storeEncryptionParameteres(encryptionParameters);
			electionEvent.setEncryptionParameters(encryptionParameters);

			// store representations
			final Stream<Representation> representations = requestData.getRepresentations().parallel()
					.map(r -> new Representation(BigInteger.valueOf(Long.valueOf(r)), encryptionParameters.getId()));

			electionRepresentationService.storeElectionRepresentation(representations);

			final ElectionEventCounters electionEventCounters = electionEventCountersService.initialize(electionEvent);

			LogUtil.debug(ActionOnResource.CREATE,
					"OBJECT_ID=" + electionEvent.getId() + " Creating election event with title: " + electionEvent.getTitle());

			final ElectionEvent newElectionEvent = electionEventRepository.save(electionEvent);
			electionEventCountersRepository.save(electionEventCounters);
			createElectionEventResponse.setId(newElectionEvent.getId());

			LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newElectionEvent.getId() + " Election event created.");
		} catch (final ElectionEventException eee) {
			LogUtil.warn(eee, "Error trying create the election event.");
			createElectionEventResponse.getErrors().add(ResponseError.createError("ElectionEvent", "N/A", "system.election.event.could.not.create"));
		}

		return createElectionEventResponse;
	}

	/**
	 * Gets the election event by id.
	 *
	 * @param electionEventId the election event id
	 * @return the election event by id
	 */
	@Override
	public ElectionEventData getElectionEventById(final String electionEventId) {
		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Getting election event.");
		final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);
		final ElectionEventData electionEventData = new ElectionEventData();

		if (!electionEvent.isPresent()) {
			LogUtil.error("OBJECT_ID=" + electionEventId + " Election event not found");
			electionEventData.getErrors().add(ResponseError.createError("ElectionEvent", "id", "system.election.event.not.found"));
		} else {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Got election event.");
			electionEventData.getElectionEvents().add(electionEvent.get());
		}
		return electionEventData;
	}

	/**
	 * Gets the election event overview.
	 *
	 * @param electionEventId the election event id
	 * @return the election event overview ElectionEventSettings electionEventSettings = electionEventSettingsRepository.findOne(requestData
	 * .getSettingsId());
	 */
	@Override
	public ElectionEventOverview getElectionEventOverview(final String electionEventId) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Getting election event overview.");

		final ElectionEventOverview electionEventOverview = new ElectionEventOverview();

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(electionEventId);

		if (electionEventCounters == null) {
			LogUtil.error("OBJECT_ID=" + electionEventId + " There is no election event counters.");

			electionEventOverview.getErrors().add(ResponseError.createError("ElectionEventOverview", "N/A", "system.election.event.not.found"));
			return electionEventOverview;
		}

		LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Got election event overview.");
		buildElectionEventOverview(electionEventCounters, electionEventOverview, electionEventId);

		return electionEventOverview;
	}

	/**
	 * Update election event by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @param languageTag the language tag
	 * @return the update election event response
	 */
	@Transactional
	@Override
	public ElectionEventData updateElectionEventById(final CreateUpdateElectionEventRequest requestData, final String id, final String languageTag) {

		LogUtil.debug(ActionOnResource.UPDATE, "OBJECT_ID=" + id + " Updating election event...");

		final ElectionEventData electionEventData = new ElectionEventData();

		try {
			final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(id);

			if (!electionEvent.isPresent() || requestData == null) {
				electionEventData.getErrors().add(ResponseError.createError("ElectionEvent", "N/A", "entity.not.found"));
			} else if (electionEvent.get().getStatus().equals(Status.LOCKED)) {
				electionEventData.getErrors().add(ResponseError.createError("ElectionEvent", "N/A", "system.electionEvent.could.not.update"));
			} else {
				buildElectionEventData(requestData, electionEvent.get(), languageTag, electionEventData);
			}
		} catch (final ElectionEventException eee) {
			LogUtil.error(eee, "Error trying to update election event by id.");
			electionEventData.getErrors().add(ResponseError.createError("ElectionEvent", "N/A", "system.election.event.could.not.update"));
		} catch (final ElectionEventsAdministrationAuthoritiesBindingException eae) {
			LogUtil.warn(eae, "Error trying update election event by id.");
			electionEventData.getErrors().add(ResponseError.createError("ElectionEvent", "N/A", "system.election.event.could.not.update"));
		}

		return electionEventData;
	}

	/**
	 * Gets the settings.
	 *
	 * @return the settings
	 */
	private ElectionEventSettings getSettings() {
		// TODO: Replace when the settings are created via a job - For the
		// moment take the general
		final GeneralSettingsData generalSettingsData = generalSettingsService.getGeneralSettings();

		final ElectionEventSettings electionEventSettings = electionEventSettingsService
				.createFromGeneralSettings(generalSettingsData.getGeneralSettings());

		electionEventSettingsService.storeElectionEventSettings(electionEventSettings);
		return electionEventSettings;
	}

	/**
	 * Builds the election event overview.
	 *
	 * @param electionEventCounters the election event counters
	 * @param electionEventOverview the election event overview
	 * @param electionEventId       the election event id
	 */
	private void buildElectionEventOverview(final ElectionEventCounters electionEventCounters, final ElectionEventOverview electionEventOverview,
			final String electionEventId) {
		final BusinessObjectCounters businessObjectCounters = new BusinessObjectCounters();

		businessObjectCounters.setBallotsCount(electionEventCounters.getBallotsCount());
		businessObjectCounters.setBallotBoxesCount(electionEventCounters.getBallotBoxesCount());
		businessObjectCounters.setVotationsCount(electionEventCounters.getContestsCount());
		businessObjectCounters.setVotingCardSetsCount(electionEventCounters.getVotingCardSetsCount());
		businessObjectCounters.setVotingCardsCount(electionEventCounters.getVotingCardsCount());
		businessObjectCounters.setElectionAuthoritiesCount(electionEventCounters.getElectionAuthoritiesCount());
		businessObjectCounters.setReportsCount(electionEventCounters.getReportsCount());

		final ElectionEvent electionEvent = electionEventCounters.getElectionEvent();

		electionEventOverview.setId(electionEventId);
		electionEventOverview.setTitle(electionEvent.getTitle());
		electionEventOverview.setCounters(businessObjectCounters);
	}

	/**
	 * Builds the election event data.
	 *
	 * @param requestData       the request data
	 * @param electionEvent     the election event
	 * @param languageTag       the language tag
	 * @param electionEventData the election event data
	 */
	private void buildElectionEventData(final CreateUpdateElectionEventRequest requestData, final ElectionEvent electionEvent, final String languageTag,
			final ElectionEventData electionEventData) {
		final ElectionEventBuilder electionEventBuilder = new ElectionEventBuilderImpl(electionEvent, requestData, languageTag);

		final ElectionEvent updateElectionEvent = electionEventBuilder.build();

		LogUtil.debug(ActionOnResource.UPDATE,
				"OBJECT_ID=" + updateElectionEvent.getId() + " Updating election event with title: " + updateElectionEvent.getTitle());

		administrationAuthorityAndElectionEventsBindingService
				.bindAdministrationAuthorityToElectionEvent(updateElectionEvent, requestData.getBoundAdministrationAuthorityId());

		final ElectionEvent updatedElectionEvent = electionEventRepository.save(updateElectionEvent);

		electionEventData.getElectionEvents().add(updatedElectionEvent);

		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedElectionEvent.getId() + " Updated election event.");
	}

	/**
	 * Builds the election events page.
	 *
	 * @param pageResults the page results
	 * @return the election event page
	 */
	private ElectionEventPage buildElectionEventsPage(final Page<ElectionEvent> pageResults) {

		final ElectionEventPage electionEventPage;

		if (pageResults == null) {
			electionEventPage = new ElectionEventPage(0, 0, 0L, 0, 0, new ArrayList<ElectionEvent>());
		} else {
			electionEventPage = new ElectionEventPage(pageResults.getSize(), pageResults.getTotalPages(), pageResults.getTotalElements(),
					pageResults.getNumber(), pageResults.getNumberOfElements(), pageResults.getContent());
		}

		return electionEventPage;
	}
}
