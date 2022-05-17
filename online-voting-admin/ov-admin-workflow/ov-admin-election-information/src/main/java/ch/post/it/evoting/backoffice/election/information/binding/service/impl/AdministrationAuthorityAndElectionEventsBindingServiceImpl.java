/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class AdministrationAuthorityAndElectionEventsBindingServiceImpl.
 */
@Service
public class AdministrationAuthorityAndElectionEventsBindingServiceImpl implements AdministrationAuthorityAndElectionEventsBindingService {

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * The administration authority repository.
	 */
	@Autowired
	private AdministrationAuthorityRepository administrationAuthorityRepository;

	/**
	 * Bind election events to administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param electionEventIds          the election event ids
	 * @return the sets the
	 */
	@Override
	@Transactional
	public Set<ElectionEvent> bindElectionEventsToAdministrationAuthority(final String administrationAuthorityId,
			final List<String> electionEventIds) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + administrationAuthorityId + " Binding election events to the administration authority.");

		final Optional<AdministrationAuthority> administrationAuthorityOpt = administrationAuthorityRepository.findById(administrationAuthorityId);

		if (!administrationAuthorityOpt.isPresent()) {
			throw new ElectionEventsAdministrationAuthoritiesBindingException("Administration authority id not found");
		}
		final AdministrationAuthority administrationAuthority = administrationAuthorityOpt.get();

		for (final String electionEventId : electionEventIds) {

			final Optional<ElectionEvent> electionEventOpt = electionEventRepository.findById(electionEventId);

			if (!electionEventOpt.isPresent()) {
				throw new ElectionEventsAdministrationAuthoritiesBindingException("Election Event id not found");
			}

			final ElectionEvent electionEvent = electionEventOpt.get();

			// In case an election event belongs to an administration
			// authority, unbind it!
			final AdministrationAuthority adminAuth = electionEvent.getAdministrationAuthority();

			if (adminAuth != null) {
				adminAuth.getElectionEvents().remove(electionEvent);
				electionEvent.setAdministrationAuthority(null);
			}

			// Make the bind
			electionEvent.setAdministrationAuthority(administrationAuthority);
			administrationAuthority.getElectionEvents().add(electionEvent);

			LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + administrationAuthorityId + " Bound election event with id " + electionEventId
					+ " to the administration authority.");
		}

		return administrationAuthority.getElectionEvents();
	}

	/**
	 * Unbind election events from administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 */
	@Override
	@Transactional
	public void unbindElectionEventsFromAdministrationAuthority(final String administrationAuthorityId) {

		LogUtil.debug(ActionOnResource.UNBIND,
				"OBJECT_ID=" + administrationAuthorityId + " Unbinding election events from the administration authority.");

		final Optional<AdministrationAuthority> administrationAuthorityOpt = administrationAuthorityRepository.findById(administrationAuthorityId);

		if (!administrationAuthorityOpt.isPresent()) {
			throw new ElectionEventsAdministrationAuthoritiesBindingException("AdministrationAuthority id not found");
		}

		final AdministrationAuthority administrationAuthority = administrationAuthorityOpt.get();

		if (administrationAuthority.getElectionEvents().isEmpty()) {
			return;
		}

		for (final ElectionEvent electionEvent : administrationAuthority.getElectionEvents()) {
			electionEvent.setAdministrationAuthority(null);
			electionEventRepository.saveAndFlush(electionEvent);

			LogUtil.debug(ActionOnResource.UNBIND,
					"OBJECT_ID=" + administrationAuthorityId + " Unbound election event with id " + electionEvent.getId()
							+ " from the administration authority.");
		}

		administrationAuthority.getElectionEvents().clear();
		administrationAuthorityRepository.saveAndFlush(administrationAuthority);
	}

	/**
	 * Bind administration authority to election event.
	 *
	 * @param electionEvent                  the election event
	 * @param boundAdministrationAuthorityId the bound administration authority id
	 */
	@Override
	@Transactional
	public void bindAdministrationAuthorityToElectionEvent(final ElectionEvent electionEvent, final String boundAdministrationAuthorityId) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + electionEvent.getId() + " Binding administration authority to election event.");

		Optional<AdministrationAuthority> administrationAuthority = Optional.empty();

		if (boundAdministrationAuthorityId != null) {
			administrationAuthority = administrationAuthorityRepository.findById(boundAdministrationAuthorityId);

			if (!administrationAuthority.isPresent()) {
				throw new ElectionEventsAdministrationAuthoritiesBindingException("Administration authority id not found");
			}
		}

		electionEvent.setAdministrationAuthority(administrationAuthority.orElse(null));
		electionEventRepository.save(electionEvent);

		LogUtil.debug(ActionOnResource.BIND,
				"OBJECT_ID=" + electionEvent.getId() + " Bound administration authority with id " + boundAdministrationAuthorityId
						+ " to election event.");
	}

	/**
	 * Gets the not bound election events for administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param excludedElectionEventIds  the excluded election event ids
	 * @param pageNumber                the page number
	 * @param pageSize                  the page size
	 * @param orderFieldNames           the order field names
	 * @param orderDirections           the order directions
	 * @return the not bound election events for administration authority
	 */
	@Override
	public ElectionEventPage getNotBoundElectionEventsForAdministrationAuthority(final String administrationAuthorityId,
			final List<String> excludedElectionEventIds, final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ,
				"OBJECT_ID=" + administrationAuthorityId + " Getting not bound election events to administration authority.");

		final ElectionEventPage emptyElectionEventPage = new ElectionEventPage(0, 0, 0L, 0, 0, new ArrayList<>());

		final Optional<AdministrationAuthority> administrationAuthority = administrationAuthorityRepository.findById(administrationAuthorityId);

		if (!administrationAuthority.isPresent()) {
			return emptyElectionEventPage;
		}

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<ElectionEvent> page;
		ElectionEventPage electionEventPage;

		try {
			if (excludedElectionEventIds == null || excludedElectionEventIds.isEmpty()) {
				page = electionEventRepository.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, pageRequest);
			} else {
				page = electionEventRepository
						.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, excludedElectionEventIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ,
					"OBJECT_ID=" + administrationAuthorityId + " Got not bound election events to administration authority.");
			electionEventPage = buildElectionEventPage(page);

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the not bound election events for administration authority.");
			return emptyElectionEventPage;
		}

		return electionEventPage;
	}

	/**
	 * Builds the election event page.
	 *
	 * @param page the page
	 * @return the election event page
	 */
	private ElectionEventPage buildElectionEventPage(final Page<ElectionEvent> page) {

		final ElectionEventPage ballotBoxPage;

		if (page == null) {
			ballotBoxPage = new ElectionEventPage(0, 0, 0L, 0, 0, new ArrayList<ElectionEvent>());
		} else {
			ballotBoxPage = new ElectionEventPage(page.getSize(), page.getTotalPages(), page.getTotalElements(), page.getNumber(),
					page.getNumberOfElements(), page.getContent());
		}

		return ballotBoxPage;
	}

}
