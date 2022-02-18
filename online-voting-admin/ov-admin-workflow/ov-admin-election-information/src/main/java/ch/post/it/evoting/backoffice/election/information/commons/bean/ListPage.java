/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

/**
 * The Class ListPage.
 */
public class ListPage {
	/**
	 * The size.
	 */
	protected final int size;

	/**
	 * The total pages.
	 */
	protected final int totalPages;

	/**
	 * The total elements.
	 */
	protected final long totalElements;

	/**
	 * The number.
	 */
	protected final int number;

	/**
	 * The number of elements.
	 */
	protected final int numberOfElements;

	/**
	 * Instantiates a new list page.
	 *
	 * @param size             the size
	 * @param totalPages       the total pages
	 * @param totalElements    the total elements
	 * @param number           the number
	 * @param numberOfElements the number of elements
	 */
	public ListPage(final int size, final int totalPages, final long totalElements, final int number, final int numberOfElements) {
		this.size = size;
		this.totalPages = totalPages;
		this.totalElements = totalElements;
		this.number = number;
		this.numberOfElements = numberOfElements;
	}

	/**
	 * Gets the size.
	 *
	 * @return Returns the size.
	 */
	public int getSize() {
		return size;
	}

	/**
	 * Gets the total pages.
	 *
	 * @return Returns the totalPages.
	 */
	public int getTotalPages() {
		return totalPages;
	}

	/**
	 * Gets the total elements.
	 *
	 * @return Returns the totalElements.
	 */
	public long getTotalElements() {
		return totalElements;
	}

	/**
	 * Gets the number.
	 *
	 * @return Returns the number.
	 */
	public int getNumber() {
		return number;
	}

	/**
	 * Gets the number of elements.
	 *
	 * @return Returns the numberOfElements.
	 */
	public int getNumberOfElements() {
		return numberOfElements;
	}
}
