/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.resource.assembly;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly.ElectionEventDateTimeHelper;

/**
 * The Class AdministrationAuthorityListResourceAssembly.
 */
public class AdministrationAuthorityListResourceAssembly {

	/**
	 * The Constant ADMINISTRATION_AUTHORITY.
	 */
	private static final String ADMINISTRATION_AUTHORITY = "AdministrationAuthority";
	/**
	 * The locale.
	 */
	private final Locale locale;
	/**
	 * The administration authority list resource.
	 */
	private final AdministrationAuthorityListResource administrationAuthorityListResource;

	/**
	 * Instantiates a new administration authority list resource assembly.
	 *
	 * @param locale                              the locale
	 * @param administrationAuthorityListResource the administration authority list resource
	 */
	public AdministrationAuthorityListResourceAssembly(final Locale locale,
			final AdministrationAuthorityListResource administrationAuthorityListResource) {

		this.locale = locale;
		this.administrationAuthorityListResource = administrationAuthorityListResource;
	}

	/**
	 * To resource.
	 *
	 * @param administrationAuthorityData the administration authority data
	 * @return the administration authority list resource
	 */
	public AdministrationAuthorityListResource toResource(final AdministrationAuthorityData administrationAuthorityData) {

		administrationAuthorityListResource.setResourceType(ADMINISTRATION_AUTHORITY);

		buildList(administrationAuthorityData.getAdministrationAuthorities(), administrationAuthorityListResource);

		return administrationAuthorityListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param administrationAuthorities           the administration authorities
	 * @param administrationAuthorityListResource the administration authority list resource
	 */
	private void buildList(final List<AdministrationAuthority> administrationAuthorities,
			final AdministrationAuthorityListResource administrationAuthorityListResource) {

		for (final AdministrationAuthority administrationAuthority : administrationAuthorities) {

			final AdministrationAuthorityResource administrationAuthorityResource = new AdministrationAuthorityResource();

			buildBasicFields(administrationAuthorityResource, administrationAuthority);

			buildBoundElectionEvents(administrationAuthorityResource, administrationAuthority);

			administrationAuthorityListResource.getEntities().add(administrationAuthorityResource);
		}
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param administrationAuthorityResource the administration authority resource
	 * @param administrationAuthority         the administration authority
	 */
	private void buildBasicFields(final AdministrationAuthorityResource administrationAuthorityResource,
			final AdministrationAuthority administrationAuthority) {

		administrationAuthorityResource.setResourceId(administrationAuthority.getId());
		administrationAuthorityResource.setAlias(administrationAuthority.getAlias() == null ? "" : administrationAuthority.getAlias());
		administrationAuthorityResource
				.setDescription(administrationAuthority.getDescription() == null ? "" : administrationAuthority.getDescription());
		administrationAuthorityResource.setTitle(administrationAuthority.getTitle());
		administrationAuthorityResource.setStatus(administrationAuthority.getStatus().getStatusKeyWord());
		administrationAuthorityResource.setTenant(administrationAuthority.getTenant().getId());

		administrationAuthorityResource.setMinimumThreshold(administrationAuthority.getMinimumThreshold());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(administrationAuthority.getLastModified());
		administrationAuthorityResource.setModificationDate(formattedDate);

		buildAdministrationBoardMembers(administrationAuthority.getAdministrationBoardMembers(), administrationAuthorityResource);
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

	/**
	 * Builds the bound election events.
	 *
	 * @param administrationAuthorityResource the administration authority resource
	 * @param administrationAuthority         the administration authority
	 */
	private void buildBoundElectionEvents(final AdministrationAuthorityResource administrationAuthorityResource,
			final AdministrationAuthority administrationAuthority) {

		final Set<ElectionEvent> electionEventes = administrationAuthority.getElectionEvents();

		if (electionEventes == null || electionEventes.isEmpty()) {
			return;
		}

		for (final ElectionEvent electionEvent : electionEventes) {

			final ElectionEventResource electionEventResource = new ElectionEventResource();

			buildBasicElectionEventFields(electionEventResource, electionEvent);
			administrationAuthorityResource.getBoundElectionEvents().add(electionEventResource);
		}
	}

	/**
	 * Builds the basic election event fields.
	 *
	 * @param electionEventResource the election event resource
	 * @param electionEvent         the election event
	 */
	private void buildBasicElectionEventFields(final ElectionEventResource electionEventResource, final ElectionEvent electionEvent) {

		electionEventResource.setResourceId(electionEvent.getId());
		electionEventResource.setTitle(electionEvent.getTitle());
		electionEventResource.setAlias(electionEvent.getAlias() == null ? "" : electionEvent.getAlias());
		electionEventResource.setDescription(electionEvent.getDescription() == null ? "" : electionEvent.getDescription());
		electionEventResource.setStatus(electionEvent.getStatus().getStatusKeyWord());
		electionEventResource.setTimeZone(electionEvent.getTimeZone());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(electionEvent.getLastModified());
		electionEventResource.setModificationDate(formattedDate);

		ElectionEventDateTimeHelper.buildDateTimeFrom(electionEventResource, electionEvent.getDateFrom(), locale);

		ElectionEventDateTimeHelper.buildDateTimeTo(electionEventResource, electionEvent.getDateTo(), locale);
	}
}
