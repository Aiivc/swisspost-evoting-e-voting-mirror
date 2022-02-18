/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestRESTResource;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class ContestListResourceWithPaginationAssembly.
 */
public class ContestListResourceWithPaginationAssembly {

	/**
	 * The Constant CONTEST.
	 */
	private static final String CONTEST = "Contest";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The contest page.
	 */
	private final ContestPage contestPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new contest list resource with pagination assembly.
	 *
	 * @param contestPage    the contest page
	 * @param paginationInfo the pagination info
	 * @param locale         the locale
	 */
	public ContestListResourceWithPaginationAssembly(final ContestPage contestPage, final PaginationInfo paginationInfo, final Locale locale) {

		this.contestPage = contestPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the contest list resource with pagination
	 */
	public ContestListRESTResourceWithPagination toResource() {

		final ContestListRESTResourceWithPagination contestListResourceWithPagination = buildList();

		buildPagination(contestListResourceWithPagination);

		return contestListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the contest list resource with pagination
	 */
	private ContestListRESTResourceWithPagination buildList() {

		final List<Contest> contests = contestPage.getContests();

		final ContestListRESTResourceWithPagination contestListResourceWithPagination = new ContestListRESTResourceWithPagination();

		contestListResourceWithPagination.setElectionEventTitle(contestPage.getElectionEventTitle());

		contestListResourceWithPagination.setResourceType(CONTEST);

		for (final Contest contest : contests) {

			final ContestRESTResource contestResource = new ContestRESTResource();

			contestResource.setResourceId(contest.getId());
			contestResource.setTitle(contest.getTitle());
			contestResource.setAlias(contest.getAlias() == null ? "" : contest.getAlias());

			contestResource.setDescription(contest.getDescription() == null ? "" : contest.getDescription());
			contestResource.setExplanationText(contest.getExplanationText() == null ? "" : contest.getExplanationText());
			contestResource.setStatus(contest.getStatus().getStatusKeyWord());
			contestResource.setElectionEventId(contestPage.getElectionEventId());
			contestResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(contest.getLastModified()));
			contestResource.setTemplate(contest.getTemplate());
			contestListResourceWithPagination.getEntities().add(contestResource);
		}

		contestListResourceWithPagination.setErrors(contestPage.getErrors());

		return contestListResourceWithPagination;
	}

	/**
	 * Builds the pagination.
	 *
	 * @param contestListResourceWithPagination the contest list resource with pagination
	 */
	private void buildPagination(final ContestListRESTResourceWithPagination contestListResourceWithPagination) {

		contestListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		contestListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		contestListResourceWithPagination.getPagination().setCount(contestPage.getTotalElements());

		final StringBuilder fields = new StringBuilder();
		final StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		contestListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		contestListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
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
		} catch (final IllegalArgumentException iae) {
			LogUtil.warn(iae, "Error trying to build the order.");
			return null;
		}
		return order;
	}

}
