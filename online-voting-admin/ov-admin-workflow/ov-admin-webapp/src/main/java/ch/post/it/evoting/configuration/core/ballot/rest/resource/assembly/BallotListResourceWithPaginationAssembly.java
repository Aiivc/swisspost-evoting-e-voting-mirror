/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class BallotListResourceWithPaginationAssembly.
 */
public class BallotListResourceWithPaginationAssembly {

	/**
	 * The Constant BALLOT.
	 */
	private static final String BALLOT = "Ballot";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The ballot page.
	 */
	private final BallotPage ballotPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new ballot list resource with pagination assembly.
	 *
	 * @param ballotPage     the ballot page
	 * @param paginationInfo the pagination info
	 * @param locale         the locale
	 */
	public BallotListResourceWithPaginationAssembly(final BallotPage ballotPage, final PaginationInfo paginationInfo, final Locale locale) {

		this.ballotPage = ballotPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the ballot list resource with pagination
	 */
	public BallotListResourceWithPagination toResource() {

		final BallotListResourceWithPagination ballotListResourceWithPagination = buildList();

		buildPagination(ballotListResourceWithPagination);

		return ballotListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the ballot list resource with pagination
	 */
	private BallotListResourceWithPagination buildList() {

		final List<Ballot> ballots = ballotPage.getBallots();

		final BallotListResourceWithPagination ballotListResourceWithPagination = new BallotListResourceWithPagination();

		ballotListResourceWithPagination.setElectionEventTitle(ballotPage.getElectionEventTitle());

		ballotListResourceWithPagination.setResourceType(BALLOT);

		for (final Ballot ballot : ballots) {

			final BallotResource ballotResource = new BallotResource();

			ballotResource.setResourceId(ballot.getId());
			ballotResource.setTitle(ballot.getTitle());
			ballotResource.setAlias(ballot.getAlias() == null ? "" : ballot.getAlias());
			ballotResource.setDescription(ballot.getDescription() == null ? "" : ballot.getDescription());
			ballotResource.setStatus(ballot.getStatus().getStatusKeyWord());
			ballotResource.setElectionEventId(ballotPage.getElectionEventId());
			ballotResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(ballot.getLastModified()));
			ballotListResourceWithPagination.getEntities().add(ballotResource);
		}

		ballotListResourceWithPagination.setErrors(ballotPage.getErrors());

		return ballotListResourceWithPagination;
	}

	/**
	 * Builds the pagination.
	 *
	 * @param ballotListResourceWithPagination the ballot list resource with pagination
	 */
	private void buildPagination(final BallotListResourceWithPagination ballotListResourceWithPagination) {

		ballotListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		ballotListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		ballotListResourceWithPagination.getPagination().setCount(ballotPage.getTotalElements());

		final StringBuilder fields = new StringBuilder();
		final StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		ballotListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		ballotListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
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
