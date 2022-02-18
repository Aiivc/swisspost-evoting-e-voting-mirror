/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class ElectoralAuthorityListResourceWithPaginationAssembly.
 */
public class ElectoralAuthorityListResourceWithPaginationAssembly {

	/**
	 * The Constant BALLOT.
	 */
	private static final String ELECTORAL_AUTHORITY = "ElectoralAuthority";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The electoral authority page.
	 */
	private final ElectoralAuthorityPage electoralAuthorityPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new electoral authority list resource with pagination assembly.
	 *
	 * @param electoralAuthorityPage the electoral authority page
	 * @param paginationInfo         the pagination info
	 * @param locale                 the locale
	 */
	public ElectoralAuthorityListResourceWithPaginationAssembly(final ElectoralAuthorityPage electoralAuthorityPage,
			final PaginationInfo paginationInfo, final Locale locale) {

		this.electoralAuthorityPage = electoralAuthorityPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the electoral authority list resource with pagination
	 */
	public ElectoralAuthorityListResourceWithPagination toResource() {

		final ElectoralAuthorityListResourceWithPagination electoralAuthorityListResourceWithPagination = buildList();

		buildPagination(electoralAuthorityListResourceWithPagination);

		return electoralAuthorityListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the electoral authority list resource with pagination
	 */
	private ElectoralAuthorityListResourceWithPagination buildList() {

		final List<ElectoralAuthority> electoralAuthorities = electoralAuthorityPage.getElectoralAuthorities();

		final ElectoralAuthorityListResourceWithPagination electoralAuthorityListResourceWithPagination = new ElectoralAuthorityListResourceWithPagination();

		electoralAuthorityListResourceWithPagination.setElectionEventTitle(electoralAuthorityPage.getElectionEventTitle());

		electoralAuthorityListResourceWithPagination.setResourceType(ELECTORAL_AUTHORITY);

		for (final ElectoralAuthority electoralAuthority : electoralAuthorities) {

			final ElectoralAuthorityResource electoralAuthorityResource = new ElectoralAuthorityResource();

			electoralAuthorityResource.setResourceId(electoralAuthority.getId());
			electoralAuthorityResource.setTitle(electoralAuthority.getTitle());
			electoralAuthorityResource.setAlias(electoralAuthority.getAlias() == null ? "" : electoralAuthority.getAlias());
			electoralAuthorityResource.setDescription(electoralAuthority.getDescription() == null ? "" : electoralAuthority.getDescription());
			electoralAuthorityResource.setStatus(electoralAuthority.getStatus().getStatusKeyWord());
			electoralAuthorityResource.setElectionEventId(electoralAuthorityPage.getElectionEventId());
			electoralAuthorityResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(electoralAuthority.getLastModified()));
			electoralAuthorityResource.setMinimumThreshold(electoralAuthority.getMinimumThreshold());

			buildElectoralBoardMembers(electoralAuthority.getElectoralBoardMembers(), electoralAuthorityResource);

			electoralAuthorityListResourceWithPagination.getEntities().add(electoralAuthorityResource);
		}

		electoralAuthorityListResourceWithPagination.setErrors(electoralAuthorityPage.getErrors());

		return electoralAuthorityListResourceWithPagination;
	}

	/**
	 * Builds the electoral board members.
	 *
	 * @param electoralBoardMembers      the electoral board members
	 * @param electoralAuthorityResource the electoral authority resource
	 */
	private void buildElectoralBoardMembers(final Set<ElectoralBoardMember> electoralBoardMembers,
			final ElectoralAuthorityResource electoralAuthorityResource) {

		for (final ElectoralBoardMember electoralBoardMember : electoralBoardMembers) {
			final BoardMember boardMember = new BoardMember();
			boardMember.setMemberName(electoralBoardMember.getName());
			boardMember.setOrder(electoralBoardMember.getOrder());
			electoralAuthorityResource.getElectoralBoardMembers().add(boardMember);
		}
	}

	/**
	 * Builds the pagination.
	 *
	 * @param electoralAuthorityListResourceWithPagination the electoral authority list resource with pagination
	 */
	private void buildPagination(final ElectoralAuthorityListResourceWithPagination electoralAuthorityListResourceWithPagination) {

		electoralAuthorityListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		electoralAuthorityListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		electoralAuthorityListResourceWithPagination.getPagination().setCount(electoralAuthorityPage.getTotalElements());

		final StringBuilder fields = new StringBuilder();
		final StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		electoralAuthorityListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		electoralAuthorityListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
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

		final String[] orderFieldNamesStrArray = paginationInfo.getOrderFieldNamesStrArray();
		final String[] orderFieldNames = Arrays.copyOf(orderFieldNamesStrArray, orderFieldNamesStrArray.length);

		final String[] orderDirectionsStrArray = paginationInfo.getOrderDirectionsStrArray();
		final String[] orderDirections = Arrays.copyOf(orderDirectionsStrArray, orderDirectionsStrArray.length);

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
		} catch (final IllegalArgumentException iae) {
			LogUtil.error(iae, "Error trying to build the field.");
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
		} catch (final IllegalArgumentException iae) {
			LogUtil.error(iae, "Error trying to build the order.");
			return null;
		}
		return order;
	}

}
