/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.io.Serializable;
import java.util.Comparator;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;

/**
 * The Class ElectoralBoardMemberSort.
 */
public class ElectoralBoardMemberSort implements Comparator<ElectoralBoardMember>, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -8951444673373916157L;

	/*
	 * (non-Javadoc)
	 *
	 * @see java.util.Comparator#compare(java.lang.Object, java.lang.Object)
	 */
	@Override
	public int compare(final ElectoralBoardMember boardMember1, final ElectoralBoardMember boardMember2) {

		return boardMember1.getOrder().compareTo(boardMember2.getOrder());
	}

}
