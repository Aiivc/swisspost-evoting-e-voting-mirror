/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly.BallotBoxListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.binding.service.BallotAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class BallotToBallotBoxesBindingProxyServiceImpl.
 */
@Service
public class BallotAndBallotBoxesBindingProxyServiceImpl implements BallotAndBallotBoxesBindingProxyService {

	/**
	 * The ballot to ballot boxes binding service.
	 */
	@Autowired
	private BallotAndBallotBoxesBindingService ballotToBallotBoxesBindingService;

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;

	/**
	 * Gets the not bound ballot boxes with pagination for ballot.
	 *
	 * @param ballotId              the ballot id
	 * @param excludedBallotBoxeIds the excluded ballot box ids
	 * @param paginationInfo        the pagination info
	 * @return the not bound ballot boxes with pagination for ballot
	 */
	@Override
	public BallotBoxListResourceWithPagination getNotBoundBallotBoxesWithPaginationForBallot(final String ballotId,
			final List<String> excludedBallotBoxIds, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		BallotBoxPage ballotBoxPage = ballotToBallotBoxesBindingService
				.getNotBoundBallotBoxesForBallot(ballotId, excludedBallotBoxIds, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		ballotBoxPage = validateBallotBoxes(ballotBoxPage);

		return new BallotBoxListResourceWithPaginationAssembly(ballotBoxPage, paginationInfo, localeService.getCurrentUserLocale()).toResource();
	}

	/**
	 * Validate ballot boxes.
	 *
	 * @param ballotBoxPage the ballot box page
	 * @return the ballot box page
	 */
	private BallotBoxPage validateBallotBoxes(final BallotBoxPage ballotBoxPage) {

		BallotBoxPage bBoxPage = ballotBoxPage;

		if (bBoxPage == null || bBoxPage.getBallotBoxes() == null) {
			bBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<BallotBox>(), "N/A", "N/A");
		}

		return bBoxPage;
	}
}
