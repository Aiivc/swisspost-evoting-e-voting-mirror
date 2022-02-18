/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.pagination;

import java.util.Arrays;

/**
 * The Class PaginationInfo.
 */
public class PaginationInfo {

	/**
	 * The offset.
	 */
	private final String offset;

	/**
	 * The limit.
	 */
	private final String limit;

	/**
	 * The order field names.
	 */
	private final String orderFieldNames;

	/**
	 * The order directions.
	 */
	private final String orderDirections;

	/**
	 * The final offset.
	 */
	private int finalOffset;

	/**
	 * The final limit.
	 */
	private int finalLimit;

	/**
	 * The order field names str array.
	 */
	private String[] orderFieldNamesStrArray;

	/**
	 * The order directions str array.
	 */
	private String[] orderDirectionsStrArray;

	/**
	 * Instantiates a new pagination info.
	 *
	 * @param offset          the offset
	 * @param limit           the limit
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 */
	public PaginationInfo(final String offset, final String limit, final String orderFieldNames, final String orderDirections) {
		this.offset = offset;
		this.limit = limit;
		this.orderFieldNames = orderFieldNames;
		this.orderDirections = orderDirections;
	}

	/**
	 * Instantiates a new pagination info.
	 *
	 * @param offset the offset
	 * @param limit  the limit
	 */
	public PaginationInfo(final String offset, final String limit) {
		this.offset = offset;
		this.limit = limit;
		orderFieldNames = null;
		orderDirections = null;
	}

	/**
	 * Gets the offset.
	 *
	 * @return Returns the offset.
	 */
	public String getOffset() {
		return offset;
	}

	/**
	 * Gets the limit.
	 *
	 * @return Returns the limit.
	 */
	public String getLimit() {
		return limit;
	}

	/**
	 * Gets the order field names.
	 *
	 * @return Returns the orderFieldNames.
	 */
	public String getOrderFieldNames() {
		return orderFieldNames;
	}

	/**
	 * Gets the order directions.
	 *
	 * @return Returns the orderDirections.
	 */
	public String getOrderDirections() {
		return orderDirections;
	}

	/**
	 * Gets the final offset.
	 *
	 * @return Returns the finalOffset.
	 */
	public int getFinalOffset() {
		return finalOffset;
	}

	/**
	 * Sets the final offset.
	 *
	 * @param finalOffset The finalOffset to set.
	 */
	public void setFinalOffset(final int finalOffset) {
		this.finalOffset = finalOffset;
	}

	/**
	 * Gets the final limit.
	 *
	 * @return Returns the finalLimit.
	 */
	public int getFinalLimit() {
		return finalLimit;
	}

	/**
	 * Sets the final limit.
	 *
	 * @param finalLimit The finalLimit to set.
	 */
	public void setFinalLimit(final int finalLimit) {
		this.finalLimit = finalLimit;
	}

	/**
	 * Gets the order field names str array.
	 *
	 * @return Returns the orderFieldNamesStrArray.
	 */
	public String[] getOrderFieldNamesStrArray() {
		return Arrays.copyOf(orderFieldNamesStrArray, orderFieldNamesStrArray.length);
	}

	/**
	 * Sets the order field names str array.
	 *
	 * @param orderFieldNamesStrArray The orderFieldNamesStrArray to set.
	 */
	public void setOrderFieldNamesStrArray(final String[] orderFieldNamesStrArray) {
		this.orderFieldNamesStrArray = Arrays.copyOf(orderFieldNamesStrArray, orderFieldNamesStrArray.length);
	}

	/**
	 * Gets the order directions str array.
	 *
	 * @return Returns the orderDirectionsStrArray.
	 */
	public String[] getOrderDirectionsStrArray() {
		return Arrays.copyOf(orderDirectionsStrArray, orderDirectionsStrArray.length);
	}

	/**
	 * Sets the order directions str array.
	 *
	 * @param orderDirectionsStrArray The orderDirectionsStrArray to set.
	 */
	public void setOrderDirectionsStrArray(final String[] orderDirectionsStrArray) {
		this.orderDirectionsStrArray = Arrays.copyOf(orderDirectionsStrArray, orderDirectionsStrArray.length);
	}
}
