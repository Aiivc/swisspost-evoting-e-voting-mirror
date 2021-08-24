/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class ExcludedVotingCardSets.
 */
public class ExcludedVotingCardSets {

	/**
	 * The excluded ballot box ids.
	 */
	private List<String> excludedVotingCardSetIds = new ArrayList<String>();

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

	/**
	 * Gets the excluded voting card set ids.
	 *
	 * @return Returns the excludedVotingCardSetIds.
	 */
	public List<String> getExcludedVotingCardSetIds() {
		return excludedVotingCardSetIds;
	}

	/**
	 * Sets the excluded voting card set ids.
	 *
	 * @param excludedVotingCardSetIds The excludedVotingCardSetIds to set.
	 */
	public void setExcludedVotingCardSetIds(final List<String> excludedVotingCardSetIds) {
		this.excludedVotingCardSetIds = excludedVotingCardSetIds;
	}
}
