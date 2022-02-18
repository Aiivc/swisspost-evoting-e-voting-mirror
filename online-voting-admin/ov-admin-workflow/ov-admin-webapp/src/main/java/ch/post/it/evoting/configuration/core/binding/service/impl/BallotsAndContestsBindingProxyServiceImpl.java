/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly.BallotListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.binding.service.BallotsAndContestsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.rest.resource.assembly.ContestListResourceWithPaginationAssembly;

/**
 * The Class BallotsContestsBindingServiceImpl.
 */
@Service
public class BallotsAndContestsBindingProxyServiceImpl implements BallotsAndContestsBindingProxyService {

	/**
	 * The ballots contests binding service.
	 */
	@Autowired
	private BallotsAndContestsBindingService ballotsContestsBindingService;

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
	 * Gets the not bound ballots with pagination for contest.
	 *
	 * @param electionEventId    the election event id
	 * @param excludedBallotsIds the excluded ballots ids
	 * @param paginationInfo     the pagination info
	 * @return the not bound ballots with pagination for contest
	 */
	public BallotListResourceWithPagination getNotBoundBallotsWithPaginationForContest(final String electionEventId,
			final List<String> excludedBallotsIds, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		BallotPage ballotPage = ballotsContestsBindingService
				.getNotBoundBallotsForContest(electionEventId, excludedBallotsIds, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		ballotPage = validateBallots(ballotPage);

		return new BallotListResourceWithPaginationAssembly(ballotPage, paginationInfo, localeService.getCurrentUserLocale()).toResource();
	}

	/**
	 * Gets the not bound contests with pagination for ballot.
	 *
	 * @param electionEventId     the election event id
	 * @param excludedContestsIds the excluded contests ids
	 * @param paginationInfo      the pagination info
	 * @return the not bound contests with pagination for ballot
	 */
	@Override
	public ContestListRESTResourceWithPagination getNotBoundContestsWithPaginationForBallot(final String electionEventId,
			final List<String> excludedContestsIds, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		ContestPage contestPage = ballotsContestsBindingService
				.getNotBoundContestsForBallot(electionEventId, excludedContestsIds, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		contestPage = validateContests(contestPage);

		return new ContestListResourceWithPaginationAssembly(contestPage, paginationInfo, localeService.getCurrentUserLocale()).toResource();
	}

	/**
	 * Validate ballots.
	 *
	 * @param ballotPage the ballot page
	 * @return the ballot page
	 */
	private BallotPage validateBallots(final BallotPage ballotPage) {

		BallotPage bPage = ballotPage;

		if (bPage == null || bPage.getBallots() == null) {
			bPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");
		}

		return bPage;
	}

	/**
	 * Validate contests.
	 *
	 * @param contestPage the contest page
	 * @return the contest page
	 */
	private ContestPage validateContests(final ContestPage contestPage) {

		ContestPage cPage = contestPage;

		if (cPage == null || cPage.getContests() == null) {
			cPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
		}

		return cPage;
	}
}
