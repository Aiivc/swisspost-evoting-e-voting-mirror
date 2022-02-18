/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.BusinessObjectCounters;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class CustomValidator.
 */
@Component
public class ElectionEventOverviewValidator {

	/**
	 * The Constant ELECTION_EVENT_NOT_FOUND.
	 */
	private static final String ELECTION_EVENT_NOT_FOUND = "system.election.event.not.found";

	/**
	 * Validate.
	 *
	 * @param electionEventOverview the election event overview
	 * @param errors                the errors
	 */
	public void validate(final ElectionEventOverview electionEventOverview, final Errors errors) {

		final List<ResponseError> listResponseErrors = electionEventOverview.getErrors();

		if (!listResponseErrors.isEmpty() && listResponseErrors.get(0).getCode().equals(ELECTION_EVENT_NOT_FOUND)) {
			LogUtil.error("Invalid election event id.");

			errors.rejectValue("id", ELECTION_EVENT_NOT_FOUND);
			return;
		}

		final BusinessObjectCounters businessObjectCounters = electionEventOverview.getCounters();

		validateNonNegative(businessObjectCounters.getBallotsCount(), "ballotsCount", errors);
		validateNonNegative(businessObjectCounters.getBallotBoxesCount(), "ballotBoxesCount", errors);
		validateNonNegative(businessObjectCounters.getVotationsCount(), "votationsCount", errors);
		validateNonNegative(businessObjectCounters.getVotingCardSetsCount(), "votingCardSetsCount", errors);
		validateNonNegative(businessObjectCounters.getVotingCardsCount(), "votingCardsCount", errors);
		validateNonNegative(businessObjectCounters.getElectionAuthoritiesCount(), "electionAuthoritiesCount", errors);
		validateNonNegative(businessObjectCounters.getReportsCount(), "reportsCount", errors);
	}

	/**
	 * Validate non negative.
	 *
	 * @param count  the count
	 * @param field  the field
	 * @param errors the errors
	 */
	void validateNonNegative(final int count, final String field, final Errors errors) {

		if (count < 0) {
			LogUtil.error(field + " is negative");
			errors.rejectValue(field, "election.event.counters." + field + ".negative");
		}
	}
}
