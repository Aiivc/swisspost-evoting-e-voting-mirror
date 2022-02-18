/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class ElectionEventListResourceAssembly.
 */
public class ElectionEventListResourceWithPaginationAssembly {

	/**
	 * The Constant ELECTION_EVENT.
	 */
	private static final String ELECTION_EVENT = "Election Event";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The election event page.
	 */
	private final ElectionEventPage electionEventPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new election event list resource with pagination assembly.
	 *
	 * @param electionEventPage the election event page
	 * @param paginationInfo    the pagination info
	 * @param locale            the locale
	 */
	public ElectionEventListResourceWithPaginationAssembly(final ElectionEventPage electionEventPage, final PaginationInfo paginationInfo,
			final Locale locale) {

		this.electionEventPage = electionEventPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the election event list resource with pagination
	 */
	public ElectionEventListResourceWithPagination toResource() {

		ElectionEventListResourceWithPagination electionEventListResource = buildList();

		buildPagination(electionEventListResource);

		return electionEventListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @return the election event list resource
	 */
	private ElectionEventListResourceWithPagination buildList() {

		List<ElectionEvent> electionEvents = electionEventPage.getElectionEvents();

		ElectionEventListResourceWithPagination electionEventListResource = new ElectionEventListResourceWithPagination();

		electionEventListResource.setResourceType(ELECTION_EVENT);

		for (ElectionEvent electionEvent : electionEvents) {

			ElectionEventResource electionEventResource = new ElectionEventResource();

			buildBasicFields(electionEventResource, electionEvent);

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
		electionEventResource.setTitle(electionEvent.getTitle());
		electionEventResource.setAlias(electionEvent.getAlias() == null ? "" : electionEvent.getAlias());
		electionEventResource.setDescription(electionEvent.getDescription() == null ? "" : electionEvent.getDescription());
		electionEventResource.setStatus(electionEvent.getStatus().getStatusKeyWord());
		electionEventResource.setTimeZone(electionEvent.getTimeZone());

		electionEventResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(electionEvent.getLastModified()));

		ElectionEventDateTimeHelper.buildDateTimeFrom(electionEventResource, electionEvent.getDateFrom(), locale);

		ElectionEventDateTimeHelper.buildDateTimeTo(electionEventResource, electionEvent.getDateTo(), locale);
	}

	/**
	 * Builds the pagination.
	 *
	 * @param electionEventListResource the election event list resource
	 */
	private void buildPagination(final ElectionEventListResourceWithPagination electionEventListResource) {

		electionEventListResource.getPagination().setLimit(paginationInfo.getFinalLimit());

		electionEventListResource.getPagination().setOffset(paginationInfo.getFinalOffset());

		electionEventListResource.getPagination().setCount(electionEventPage.getTotalElements());

		StringBuilder fields = new StringBuilder();
		StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		electionEventListResource.getSort().setOrderFieldName(fields.toString());
		electionEventListResource.getSort().setOrderDirection(ordering.toString());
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
