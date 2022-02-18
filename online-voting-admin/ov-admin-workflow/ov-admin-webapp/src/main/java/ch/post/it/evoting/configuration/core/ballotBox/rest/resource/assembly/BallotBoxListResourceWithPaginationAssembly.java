/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class BallotBoxListResourceWithPaginationAssembly.
 */
public class BallotBoxListResourceWithPaginationAssembly {

	/**
	 * The Constant BALLOT_BOX.
	 */
	private static final String BALLOT_BOX = "BallotBox";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The ballot box page.
	 */
	private final BallotBoxPage ballotBoxPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new ballot box list resource with pagination assembly.
	 *
	 * @param ballotBoxPage  the ballot box page
	 * @param paginationInfo the pagination info
	 * @param locale         the locale
	 */
	public BallotBoxListResourceWithPaginationAssembly(final BallotBoxPage ballotBoxPage, final PaginationInfo paginationInfo, final Locale locale) {

		this.ballotBoxPage = ballotBoxPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the ballot box list resource with pagination
	 */
	public BallotBoxListResourceWithPagination toResource() {

		final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination = buildList();

		buildPagination(ballotBoxListResourceWithPagination);

		return ballotBoxListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the ballot box list resource with pagination
	 */
	private BallotBoxListResourceWithPagination buildList() {

		final List<BallotBox> ballotBoxes = ballotBoxPage.getBallotBoxes();

		final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination = new BallotBoxListResourceWithPagination();

		ballotBoxListResourceWithPagination.setElectionEventTitle(ballotBoxPage.getElectionEventTitle());

		ballotBoxListResourceWithPagination.setResourceType(BALLOT_BOX);

		for (final BallotBox ballotBox : ballotBoxes) {

			final BallotBoxResource ballotBoxResource = new BallotBoxResource();

			ballotBoxResource.setResourceId(ballotBox.getId());
			ballotBoxResource.setTitle(ballotBox.getTitle());
			ballotBoxResource.setAlias(ballotBox.getAlias() == null ? "" : ballotBox.getAlias());
			ballotBoxResource.setDescription(ballotBox.getDescription() == null ? "" : ballotBox.getDescription());
			ballotBoxResource.setTimeZone(ballotBox.getTimeZone());
			ballotBoxResource.setStatus(ballotBox.getStatus().getStatusKeyWord());
			ballotBoxResource.setElectionEventId(ballotBoxPage.getElectionEventId());
			ballotBoxResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(ballotBox.getLastModified()));

			ballotBoxResource.setTest(ballotBox.isTest());

			BallotBoxDateTimeHelper.buildDateTimeFrom(ballotBoxResource, ballotBox.getDateFrom(), locale);

			BallotBoxDateTimeHelper.buildDateTimeTo(ballotBoxResource, ballotBox.getDateTo(), locale);

			ballotBoxListResourceWithPagination.getEntities().add(ballotBoxResource);
		}

		ballotBoxListResourceWithPagination.setErrors(ballotBoxPage.getErrors());

		return ballotBoxListResourceWithPagination;
	}

	/**
	 * Builds the pagination.
	 *
	 * @param ballotBoxListResourceWithPagination the ballot box list resource with pagination
	 */
	private void buildPagination(final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination) {

		ballotBoxListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		ballotBoxListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		ballotBoxListResourceWithPagination.getPagination().setCount(ballotBoxPage.getTotalElements());

		final StringBuilder fields = new StringBuilder();
		final StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		ballotBoxListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		ballotBoxListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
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
