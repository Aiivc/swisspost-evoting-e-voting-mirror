/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.io.Serializable;
import java.util.Comparator;

import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;

/**
 * The Class AdministrationBoardMemberSort.
 */
public class AdministrationBoardMemberSort implements Comparator<AdministrationBoardMember>, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2951569163372102369L;

	/**
	 * Compares its two arguments for order. Returns a negative integer, zero, or a positive integer as the first argument is less than, equal to, or
	 * greater than the second.
	 *
	 * @param boardMember1 the board member1
	 * @param boardMember2 the board member2
	 * @return the int
	 */
	@Override
	public int compare(final AdministrationBoardMember boardMember1, final AdministrationBoardMember boardMember2) {

		return boardMember1.getOrder().compareTo(boardMember2.getOrder());
	}
}
