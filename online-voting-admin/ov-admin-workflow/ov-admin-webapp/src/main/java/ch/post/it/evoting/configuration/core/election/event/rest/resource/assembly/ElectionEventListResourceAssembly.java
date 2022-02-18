/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;

/**
 * The Class ElectionEventListResourceAssembly.
 */
public class ElectionEventListResourceAssembly {

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new election event list resource assembly.
	 *
	 * @param locale the locale
	 */
	public ElectionEventListResourceAssembly(final Locale locale) {
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @param electionEventData the election event data
	 * @return the election event list resource
	 */
	public ElectionEventListResource toResource(final ElectionEventData electionEventData) {

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();

		if (electionEventData.getErrors() != null && !electionEventData.getErrors().isEmpty()) {

			final List<ResponseError> electionEventListResourceErrors = electionEventListResource.getErrors();
			final List<ResponseError> electionEventDataErrors = electionEventData.getErrors();

			for (final ResponseError responseError : electionEventDataErrors) {
				electionEventListResourceErrors.add(responseError);
			}
		} else {
			electionEventListResource = buildList(electionEventData.getElectionEvents());
		}

		return electionEventListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param electionEvents the election events
	 * @return the election event list resource
	 */
	private ElectionEventListResource buildList(final List<ElectionEvent> electionEvents) {

		final ElectionEventListResource electionEventListResource = new ElectionEventListResource();

		for (final ElectionEvent electionEvent : electionEvents) {

			final ElectionEventResource electionEventResource = new ElectionEventResource();

			buildBasicFields(electionEventResource, electionEvent);

			buildBoundAdministrationAuthority(electionEventResource, electionEvent);

			ElectionEventDateTimeHelper.buildLastModifiedDateTime(electionEventResource, electionEvent.getLastModified(), locale);

			ElectionEventDateTimeHelper.buildDateTimeFrom(electionEventResource, electionEvent.getDateFrom(), locale);

			ElectionEventDateTimeHelper.buildDateTimeTo(electionEventResource, electionEvent.getDateTo(), locale);

			electionEventListResource.getEntities().add(electionEventResource);
		}

		return electionEventListResource;
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param electionEventResource the election event resource
	 * @param electionEvent         the election event
	 */
	private void buildBasicFields(final ElectionEventResource electionEventResource, final ElectionEvent electionEvent) {
		electionEventResource.setResourceId(electionEvent.getId());
		electionEventResource.setAlias(electionEvent.getAlias() == null ? "" : electionEvent.getAlias());
		electionEventResource.setDescription(electionEvent.getDescription() == null ? "" : electionEvent.getDescription());
		electionEventResource.setTitle(electionEvent.getTitle());
		electionEventResource.setStatus(electionEvent.getStatus().getStatusKeyWord());
		electionEventResource.setTimeZone(electionEvent.getTimeZone());
		electionEventResource.setGracePeriod(String.valueOf(electionEvent.getGracePeriod()));
	}

	/**
	 * Builds the bound administration authority.
	 *
	 * @param electionEventResource the election event resource
	 * @param electionEvent         the election event
	 */
	private void buildBoundAdministrationAuthority(final ElectionEventResource electionEventResource, final ElectionEvent electionEvent) {

		if (electionEvent.getAdministrationAuthority() == null) {
			return;
		}

		final AdministrationAuthorityResource administrationAuthorityResource = new AdministrationAuthorityResource();
		administrationAuthorityResource.setResourceId(electionEvent.getAdministrationAuthority().getId());
		administrationAuthorityResource.setTitle(electionEvent.getAdministrationAuthority().getTitle());
		administrationAuthorityResource.setAlias(electionEvent.getAdministrationAuthority().getAlias());
		administrationAuthorityResource.setDescription(electionEvent.getAdministrationAuthority().getDescription());
		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(electionEvent.getAdministrationAuthority().getLastModified());
		administrationAuthorityResource.setModificationDate(formattedDate);
		administrationAuthorityResource.setStatus(electionEvent.getAdministrationAuthority().getStatus().getStatusKeyWord());
		administrationAuthorityResource.setMinimumThreshold(electionEvent.getAdministrationAuthority().getMinimumThreshold());
		administrationAuthorityResource.setTenant(electionEvent.getAdministrationAuthority().getTenant().getId());
		electionEventResource.setBoundAdministrationAuthority(administrationAuthorityResource);

		buildAdministrationBoardMembers(electionEvent.getAdministrationAuthority().getAdministrationBoardMembers(), administrationAuthorityResource);
	}

	/**
	 * Builds the administration board members.
	 *
	 * @param administrationBoardMembers      the administration board members
	 * @param administrationAuthorityResource the administration authority resource
	 */
	private void buildAdministrationBoardMembers(final Set<AdministrationBoardMember> administrationBoardMembers,
			final AdministrationAuthorityResource administrationAuthorityResource) {

		for (final AdministrationBoardMember administrationBoardMember : administrationBoardMembers) {
			final BoardMember boardMember = new BoardMember();
			boardMember.setMemberName(administrationBoardMember.getName());
			boardMember.setOrder(administrationBoardMember.getOrder());
			administrationAuthorityResource.getAdministrationBoardMembers().add(boardMember);
		}
	}

}
