/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetResource;

/**
 * The Class VotingCardSetListResourceWithPaginationAssembly.
 */
public class VotingCardSetListResourceWithPaginationAssembly {

	/**
	 * The Constant VOTING_CARD_SET.
	 */
	private static final String VOTING_CARD_SET = "VotingCardSet";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The voting card set page.
	 */
	private final VotingCardSetPage votingCardSetPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new voting card set list resource with pagination assembly.
	 *
	 * @param votingCardSetPage the voting card set page
	 * @param paginationInfo    the pagination info
	 * @param locale            the locale
	 */
	public VotingCardSetListResourceWithPaginationAssembly(final VotingCardSetPage votingCardSetPage, final PaginationInfo paginationInfo,
			final Locale locale) {

		this.votingCardSetPage = votingCardSetPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the voting card set list resource with pagination
	 */
	public VotingCardSetListResourceWithPagination toResource() {

		VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination = buildList();

		buildPagination(votingCardSetListResourceWithPagination);

		return votingCardSetListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the voting card set list resource with pagination
	 */
	private VotingCardSetListResourceWithPagination buildList() {

		List<VotingCardSet> votingCardSets = votingCardSetPage.getVotingCardSets();

		VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination = new VotingCardSetListResourceWithPagination();

		votingCardSetListResourceWithPagination.setElectionEventTitle(votingCardSetPage.getElectionEventTitle());

		votingCardSetListResourceWithPagination.setResourceType(VOTING_CARD_SET);

		for (VotingCardSet votingCardSet : votingCardSets) {
			buildFields(votingCardSetListResourceWithPagination, votingCardSet);
		}

		votingCardSetListResourceWithPagination.setErrors(votingCardSetPage.getErrors());

		return votingCardSetListResourceWithPagination;
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param votingCardSetListResourceWithPagination the voting card set list resource with
	 *                                                pagination
	 * @param votingCardSet                           the voting card set
	 */
	private void buildFields(final VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination,
			final VotingCardSet votingCardSet) {

		VotingCardSetResource votingCardSetResource = new VotingCardSetResource();

		buildBasicFields(votingCardSetResource, votingCardSet);

		votingCardSetListResourceWithPagination.getEntities().add(votingCardSetResource);
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildBasicFields(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {

		votingCardSetResource.setResourceId(votingCardSet.getId());
		votingCardSetResource.setTitle(votingCardSet.getTitle());

		buildAlias(votingCardSetResource, votingCardSet);
		buildDescription(votingCardSetResource, votingCardSet);
		buildRequestNumber(votingCardSetResource, votingCardSet);

		votingCardSetResource.setStatus(votingCardSet.getStatus().getStatusKeyWord());
		votingCardSetResource.setElectionEventId(votingCardSetPage.getElectionEventId());
		votingCardSetResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(votingCardSet.getLastModified()));
	}

	/**
	 * Builds the alias.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildAlias(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		if (votingCardSet.getAlias() == null) {
			votingCardSetResource.setAlias("");
		} else {
			votingCardSetResource.setAlias(votingCardSet.getAlias());
		}
	}

	/**
	 * Builds the description.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildDescription(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		if (votingCardSet.getDescription() == null) {
			votingCardSetResource.setDescription("");
		} else {
			votingCardSetResource.setDescription(votingCardSet.getDescription());
		}
	}

	/**
	 * Builds the request number.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildRequestNumber(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		Integer number = votingCardSet.getRequestedVotingCardsNumber();
		if (number == null) {
			votingCardSetResource.setRequestedVotingCardsNumber("");
		} else {
			votingCardSetResource.setRequestedVotingCardsNumber(number.toString());
		}
	}

	/**
	 * Builds the pagination.
	 *
	 * @param votingCardSetListResourceWithPagination the voting card set list resource with
	 *                                                pagination
	 */
	private void buildPagination(final VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination) {

		votingCardSetListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		votingCardSetListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		votingCardSetListResourceWithPagination.getPagination().setCount(votingCardSetPage.getTotalElements());

		StringBuilder fields = new StringBuilder();
		StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		votingCardSetListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		votingCardSetListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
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
