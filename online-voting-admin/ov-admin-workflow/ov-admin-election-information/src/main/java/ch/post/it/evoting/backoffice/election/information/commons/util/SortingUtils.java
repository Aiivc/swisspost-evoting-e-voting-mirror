/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;

/**
 * The Class SortingUtils.
 */
public class SortingUtils {

	/**
	 * The zero.
	 */
	private static final int ZERO = 0;
	/**
	 * The one.
	 */
	private static final int ONE = 1;

	/**
	 * Non-public constructor
	 */
	private SortingUtils() {
		throw new IllegalAccessError("Utility class");
	}

	/**
	 * Build sorting.
	 *
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the sort
	 */
	public static Sort buildSorting(final String[] orderFieldNames, final String[] orderDirections) {

		final List<Order> orders = new ArrayList<Order>();

		final List<String> orderFieldNamesList = Arrays.asList(orderFieldNames);
		final List<String> orderDirectionsList = Arrays.asList(orderDirections);

		for (int i = 0; i < orderDirectionsList.size(); i++) {

			final String direction = orderDirectionsList.get(i);
			final String fieldName = orderFieldNamesList.get(i);

			final Order order = new Order(Direction.fromString(direction), fieldName).ignoreCase();

			orders.add(order);
		}

		appendHelpingFieldIfOnlyOneFieldIsInList(orderFieldNamesList, orderDirectionsList, orders);

		return new Sort(orders);
	}

	/**
	 * Append Helping field if only one field is in list.
	 *
	 * @param orderFieldNamesList the order field names list
	 * @param orderDirectionsList the order directions list
	 * @param orders              the orders
	 */
	private static void appendHelpingFieldIfOnlyOneFieldIsInList(final List<String> orderFieldNamesList, final List<String> orderDirectionsList,
			final List<Order> orders) {

		final String helpingField = SupportedSortingField.ID.getFieldName();
		if (orderFieldNamesList.size() == ONE) {
			final Order order = new Order(Direction.fromString(orderDirectionsList.get(ZERO)), helpingField).ignoreCase();

			orders.add(order);
		}
	}
}
