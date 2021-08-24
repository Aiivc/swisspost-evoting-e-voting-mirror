/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class AdministrationAuthorityListResourceWithPaginationAssembly.
 */
public class AdministrationAuthorityListResourceWithPaginationAssembly {

	/**
	 * The Constant ADMINISTRATION_AUTHORITY.
	 */
	private static final String ADMINISTRATION_AUTHORITY = "AdministrationAuthority";
	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";
	/**
	 * The administration authority page.
	 */
	private final AdministrationAuthorityPage administrationAuthorityPage;
	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;
	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new administration authority list resource with pagination assembly.
	 *
	 * @param administrationAuthorityPage the administration authority page
	 * @param paginationInfo              the pagination info
	 * @param locale                      the locale
	 */
	public AdministrationAuthorityListResourceWithPaginationAssembly(final AdministrationAuthorityPage administrationAuthorityPage,
			final PaginationInfo paginationInfo, final Locale locale) {

		this.administrationAuthorityPage = administrationAuthorityPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the administration authority list resource with pagination
	 */
	public AdministrationAuthorityListResourceWithPagination toResource() {

		AdministrationAuthorityListResourceWithPagination administrationAuthorityListResourceWithPagination = buildList();

		buildPagination(administrationAuthorityListResourceWithPagination);

		return administrationAuthorityListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the administration authority list resource with pagination
	 */
	private AdministrationAuthorityListResourceWithPagination buildList() {

		List<AdministrationAuthority> administrationAuthorities = administrationAuthorityPage.getAdministrationAuthorities();

		AdministrationAuthorityListResourceWithPagination administrationAuthorityListResourceWithPagination = new AdministrationAuthorityListResourceWithPagination();

		administrationAuthorityListResourceWithPagination.setResourceType(ADMINISTRATION_AUTHORITY);

		for (AdministrationAuthority administrationAuthority : administrationAuthorities) {

			AdministrationAuthorityResource administrationAuthorityResource = new AdministrationAuthorityResource();

			administrationAuthorityResource.setResourceId(administrationAuthority.getId());
			administrationAuthorityResource.setTenant(administrationAuthority.getTenant().getId());
			administrationAuthorityResource.setTitle(administrationAuthority.getTitle());
			administrationAuthorityResource.setAlias(administrationAuthority.getAlias() == null ? "" : administrationAuthority.getAlias());
			administrationAuthorityResource
					.setDescription(administrationAuthority.getDescription() == null ? "" : administrationAuthority.getDescription());
			administrationAuthorityResource.setStatus(administrationAuthority.getStatus().getStatusKeyWord());
			administrationAuthorityResource
					.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(administrationAuthority.getLastModified()));
			administrationAuthorityResource.setMinimumThreshold(administrationAuthority.getMinimumThreshold());
			buildAdministrationBoardMembers(administrationAuthority.getAdministrationBoardMembers(), administrationAuthorityResource);
			administrationAuthorityListResourceWithPagination.getEntities().add(administrationAuthorityResource);
		}

		administrationAuthorityListResourceWithPagination.setErrors(administrationAuthorityPage.getErrors());

		return administrationAuthorityListResourceWithPagination;

	}

	/**
	 * Builds the administration board members.
	 *
	 * @param administrationBoardMembers      the administration board members
	 * @param administrationAuthorityResource the administration authority resource
	 */
	private void buildAdministrationBoardMembers(final Set<AdministrationBoardMember> administrationBoardMembers,
			final AdministrationAuthorityResource administrationAuthorityResource) {

		for (AdministrationBoardMember administrationBoardMember : administrationBoardMembers) {
			BoardMember boardMember = new BoardMember();
			boardMember.setMemberName(administrationBoardMember.getName());
			boardMember.setOrder(administrationBoardMember.getOrder());
			administrationAuthorityResource.getAdministrationBoardMembers().add(boardMember);
		}
	}

	/**
	 * Builds the pagination.
	 *
	 * @param administrationAuthorityListResourceWithPagination the administration authority list resource with pagination
	 */
	private void buildPagination(final AdministrationAuthorityListResourceWithPagination administrationAuthorityListResourceWithPagination) {

		administrationAuthorityListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		administrationAuthorityListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		administrationAuthorityListResourceWithPagination.getPagination().setCount(administrationAuthorityPage.getTotalElements());

		StringBuilder fields = new StringBuilder();
		StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		administrationAuthorityListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		administrationAuthorityListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
	}

	/**
	 * Builds the field and order.
	 *
	 * @param fields   the fields
	 * @param ordering the ordering
	 */
	private void buildFieldAndOrder(final StringBuilder fields, final StringBuilder ordering) {

		boolean fieldError = false;
		boolean orderError = false;

		String[] orderFieldNamesStrArray = paginationInfo.getOrderFieldNamesStrArray();
		String[] orderFieldNames = Arrays.copyOf(orderFieldNamesStrArray, orderFieldNamesStrArray.length);

		String[] orderDirectionsStrArray = paginationInfo.getOrderDirectionsStrArray();
		String[] orderDirections = Arrays.copyOf(orderDirectionsStrArray, orderDirectionsStrArray.length);

		for (int i = 0; i < orderFieldNames.length; i++) {

			if (buildField(orderFieldNames[i]) == null) {
				fieldError = true;
			} else {
				fields.append(buildField(orderFieldNames[i]));
			}

			if (buildOrder(orderDirections[i]) == null) {
				orderError = true;
			} else {
				ordering.append(buildOrder(orderDirections[i]));
			}

			if (i + 1 != orderFieldNames.length) {
				if (!fieldError) {
					fields.append(SEPARATOR);
				}

				if (!orderError) {
					ordering.append(SEPARATOR);
				}
			}
		}
	}

	/**
	 * Builds the field.
	 *
	 * @param enumField the enum field
	 * @return the string
	 */
	private String buildField(final String enumField) {

		String field = null;
		try {
			if (OrderFieldMapper.mapFromBackendToClient(enumField) != null) {
				field = OrderFieldMapper.mapFromBackendToClient(enumField);
			}
			// Locale
		} catch (IllegalArgumentException iae) {
			LogUtil.warn(iae, "Error trying to build the field.");
			return null;
		}
		return field;
	}

	/**
	 * Builds the order.
	 *
	 * @param enumOrder the enum order
	 * @return the string
	 */
	private String buildOrder(final String enumOrder) {
		String order = null;
		try {
			order = OrderDirection.valueOf(enumOrder.toUpperCase(locale)).getDirectionName().toUpperCase(locale);
		} catch (IllegalArgumentException iae) {
			LogUtil.warn(iae, "Error trying to build the order.");
			return null;
		}
		return order;
	}
}
