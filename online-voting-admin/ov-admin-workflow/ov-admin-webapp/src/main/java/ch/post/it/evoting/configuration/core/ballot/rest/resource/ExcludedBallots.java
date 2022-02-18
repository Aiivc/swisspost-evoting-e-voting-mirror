/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.resource;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class ExcludedBallots.
 */
public class ExcludedBallots {

	/**
	 * The excluded ballot ids.
	 */
	private List<String> excludedBallotIds = new ArrayList<String>();

	/**
	 * The offset.
	 */
	private String offset;

	/**
	 * The order direction.
	 */
	private String orderDirection;

	/**
	 * The order field name.
	 */
	private String orderFieldName;

	/**
	 * The size.
	 */
	private String size;

	/**
	 * Gets the excluded ballot ids.
	 *
	 * @return Returns the excludedBallotIds.
	 */
	public List<String> getExcludedBallotIds() {
		return excludedBallotIds;
	}

	/**
	 * Sets the excluded ballot ids.
	 *
	 * @param excludedBallotIds The excludedBallotIds to set.
	 */
	public void setExcludedBallotIds(final List<String> excludedBallotIds) {
		this.excludedBallotIds = excludedBallotIds;
	}

	/**
	 * Gets the offset.
	 *
	 * @return the offset
	 */
	public String getOffset() {
		return offset;
	}

	/**
	 * Sets the offset.
	 *
	 * @param offset the offset to set
	 */
	public void setOffset(final String offset) {
		this.offset = offset;
	}

	/**
	 * Gets the order direction.
	 *
	 * @return the orderDirection
	 */
	public String getOrderDirection() {
		return orderDirection;
	}

	/**
	 * Sets the order direction.
	 *
	 * @param orderDirection the orderDirection to set
	 */
	public void setOrderDirection(final String orderDirection) {
		this.orderDirection = orderDirection;
	}

	/**
	 * Gets the order field name.
	 *
	 * @return the orderFieldName
	 */
	public String getOrderFieldName() {
		return orderFieldName;
	}

	/**
	 * Sets the order field name.
	 *
	 * @param orderFieldName the orderFieldName to set
	 */
	public void setOrderFieldName(final String orderFieldName) {
		this.orderFieldName = orderFieldName;
	}

	/**
	 * Gets the size.
	 *
	 * @return the size
	 */
	public String getSize() {
		return size;
	}

	/**
	 * Sets the size.
	 *
	 * @param size the size to set
	 */
	public void setSize(final String size) {
		this.size = size;
	}
}
