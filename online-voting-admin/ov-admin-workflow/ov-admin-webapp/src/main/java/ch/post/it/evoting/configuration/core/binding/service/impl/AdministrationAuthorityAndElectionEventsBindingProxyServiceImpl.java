/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.binding.service.AdministrationAuthorityAndElectionEventsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly.ElectionEventListResourceWithPaginationAssembly;

/**
 * The Class AdministrationAuthorityAndElectionEventsBindingProxyServiceImpl.
 */
@Service
public class AdministrationAuthorityAndElectionEventsBindingProxyServiceImpl implements AdministrationAuthorityAndElectionEventsBindingProxyService {

	/**
	 * The administration authority and election events binding service.
	 */
	@Autowired
	private AdministrationAuthorityAndElectionEventsBindingService administrationAuthorityAndElectionEventsBindingService;

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;

	/**
	 * Gets the not bound election events with pagination for administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param excludedElectionEventIds  the excluded election event ids
	 * @param paginationInfo            the pagination info
	 * @return the not bound election events with pagination for administration authority
	 */
	@Override
	public ElectionEventListResourceWithPagination getNotBoundElectionEventsWithPaginationForAdministrationAuthority(
			final String administrationAuthorityId, final List<String> excludedElectionEventIds, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		ElectionEventPage electionEventPage = administrationAuthorityAndElectionEventsBindingService
				.getNotBoundElectionEventsForAdministrationAuthority(administrationAuthorityId, excludedElectionEventIds,
						paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(), paginationInfo.getOrderFieldNamesStrArray(),
						paginationInfo.getOrderDirectionsStrArray());

		electionEventPage = validateElectionEvents(electionEventPage);

		return new ElectionEventListResourceWithPaginationAssembly(electionEventPage, paginationInfo, localeService.getCurrentUserLocale())
				.toResource();
	}

	/**
	 * Validate election events.
	 *
	 * @param ballotBoxPage the ballot box page
	 * @return the election event page
	 */
	private ElectionEventPage validateElectionEvents(final ElectionEventPage ballotBoxPage) {

		ElectionEventPage bBoxPage = ballotBoxPage;

		if (bBoxPage == null || bBoxPage.getElectionEvents() == null) {
			bBoxPage = new ElectionEventPage(0, 0, 0L, 0, 0, new ArrayList<ElectionEvent>());
		}

		return bBoxPage;
	}

}
