/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;
import ch.post.it.evoting.configuration.core.binding.service.VotingCardSetsAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.assembly.VotingCardSetListResourceWithPaginationAssembly;

/**
 * The Class VotingCardsSetsBallotBoxesBindingProxyServiceImpl.
 */
@Service
public class VotingCardSetsAndBallotBoxesBindingProxyServiceImpl implements VotingCardSetsAndBallotBoxesBindingProxyService {

	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;

	/**
	 * The voting card sets ballot boxes binding service.
	 */
	@Autowired
	private VotingCardSetsAndBallotBoxesBindingService votingCardSetsBallotBoxesBindingService;

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * Gets the not bound voting card sets for ballot box.
	 *
	 * @param ballotBoxId              the ballot box id
	 * @param excludedVotingCardSetIds the excluded voting card set ids
	 * @param paginationInfo           the pagination info
	 * @return the not bound voting card sets for ballot box
	 */
	public VotingCardSetListResourceWithPagination getNotBoundVotingCardSetsForBallotBox(final String ballotBoxId,
			final List<String> excludedVotingCardSetIds, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		VotingCardSetPage votingCardSetPage = votingCardSetsBallotBoxesBindingService
				.getNotBoundVotingCardsForBallotBox(ballotBoxId, excludedVotingCardSetIds, paginationInfo.getFinalOffset(),
						paginationInfo.getFinalLimit(), paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		votingCardSetPage = validateVotingCardSets(votingCardSetPage);

		return new VotingCardSetListResourceWithPaginationAssembly(votingCardSetPage, paginationInfo, localeService.getCurrentUserLocale())
				.toResource();
	}

	/**
	 * Validate voting card sets.
	 *
	 * @param votingCardSetPage the voting card set page
	 * @return the voting card set page
	 */
	private VotingCardSetPage validateVotingCardSets(final VotingCardSetPage votingCardSetPage) {

		VotingCardSetPage vCardSetPage = votingCardSetPage;

		if (vCardSetPage == null || vCardSetPage.getVotingCardSets() == null) {
			vCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<VotingCardSet>(), "N/A", "N/A");
		}

		return vCardSetPage;
	}
}
