/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

/**
 * The Enum OrderDirection.
 */
public enum OrderDirection {

	/**
	 * The asc.
	 */
	ASC("asc"),
	/**
	 * The desc.
	 */
	DESC("desc");

	/**
	 * The direction.
	 */
	private final String direction;

	/**
	 * Instantiates a new order direction.
	 *
	 * @param direction the direction
	 */
	OrderDirection(final String direction) {
		this.direction = direction;
	}

	/**
	 * From string.
	 *
	 * @param direction the direction
	 * @return the order direction
	 */
	public static OrderDirection fromString(final String direction) {
		if (direction != null) {
			for (final OrderDirection b : OrderDirection.values()) {
				if (direction.equalsIgnoreCase(b.direction)) {
					return b;
				}
			}
		}
		return null;
	}

	/**
	 * Gets the default ordering.
	 *
	 * @return the default ordering
	 */
	public static OrderDirection getDefaultOrdering() {
		return ASC;
	}

	/**
	 * Gets the direction name.
	 *
	 * @return Returns the direction name.
	 */
	public String getDirectionName() {
		return direction;
	}
}
