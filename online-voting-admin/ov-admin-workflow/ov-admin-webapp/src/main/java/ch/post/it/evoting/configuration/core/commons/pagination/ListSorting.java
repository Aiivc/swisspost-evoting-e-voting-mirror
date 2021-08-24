/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.pagination;

/**
 * The Class ElectionEventListSorting.
 */
public class ListSorting {

	/**
	 * The order direction.
	 */
	private String orderDirection;

	/**
	 * The order field name.
	 */
	private String orderFieldName;

	/**
	 * Gets the order direction.
	 *
	 * @return Returns the orderDirection.
	 */
	public String getOrderDirection() {
		return orderDirection;
	}

	/**
	 * Sets the order direction.
	 *
	 * @param orderDirection The orderDirection to set.
	 */
	public void setOrderDirection(final String orderDirection) {
		this.orderDirection = orderDirection;
	}

	/**
	 * Gets the order field name.
	 *
	 * @return Returns the orderFieldName.
	 */
	public String getOrderFieldName() {
		return orderFieldName;
	}

	/**
	 * Sets the order field name.
	 *
	 * @param orderFieldName The orderFieldName to set.
	 */
	public void setOrderFieldName(final String orderFieldName) {
		this.orderFieldName = orderFieldName;
	}
}
