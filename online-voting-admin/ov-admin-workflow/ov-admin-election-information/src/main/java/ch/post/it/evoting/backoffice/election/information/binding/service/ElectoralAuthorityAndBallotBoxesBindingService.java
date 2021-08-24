/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;

/**
 * The Interface ElectoralAuthorityAndBallotBoxesBindingService.
 */
public interface ElectoralAuthorityAndBallotBoxesBindingService {

	/**
	 * Gets the not bound ballot boxes for electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param pageNumber           the page number
	 * @param pageSize             the page size
	 * @param orderFieldNames      the order field names
	 * @param orderDirections      the order directions
	 * @return the not bound ballot boxes for electoral authority
	 */
	BallotBoxPage getNotBoundBallotBoxesForElectoralAuthority(final String electoralAuthorityId, final List<String> excludedBallotBoxIds,
			final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Bind ballot boxes to electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param ballotBoxIds         the ballot box ids
	 * @return the sets the
	 */
	Set<BallotBox> bindBallotBoxesToElectoralAuthority(final String electoralAuthorityId, final List<String> ballotBoxIds);

	/**
	 * Unbind ballot boxes from electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 */
	void unbindBallotBoxesFromElectoralAuthority(final String electoralAuthorityId);

	/**
	 * Bind electoral authority to ballot box.
	 *
	 * @param ballotBox                 the ballot box
	 * @param boundElectoralAuthorityId the bound electoral authority id
	 */
	void bindElectoralAuthorityToBallotBox(final BallotBox ballotBox, final String boundElectoralAuthorityId);
}
