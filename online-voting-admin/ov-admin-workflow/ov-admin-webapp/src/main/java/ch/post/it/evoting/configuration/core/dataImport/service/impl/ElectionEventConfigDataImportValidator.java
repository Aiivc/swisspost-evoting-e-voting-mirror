/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.DateValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventConfigDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * Validator class for Election Events config Imports
 */
@Component
public class ElectionEventConfigDataImportValidator {

	/**
	 * The Constant THRESHOLD_MAX_NUMBER.
	 */
	private static final int GRACE_PERIOD_MAX = 99999;
	/**
	 * The Constant THRESHOLD_MAX_NUMBER.
	 */
	private static final int GRACE_PERIOD_MIN = 0;
	/**
	 * The import date pattern.
	 */
	private static final String importDatePattern = "yyyy-MM-dd HH:mm";
	/**
	 * The system date pattern.
	 */
	private static final String systemDatePattern = "dd/MM/yyyy HH:mm";
	/**
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The imported date format.
	 */
	SimpleDateFormat importDateFormat = new SimpleDateFormat(importDatePattern, Locale.getDefault());
	/**
	 * The expected date format.
	 */
	SimpleDateFormat systemDateFormat = new SimpleDateFormat(systemDatePattern, Locale.getDefault());
	/**
	 * The date validator.
	 */
	DateValidator dateValidator = DateValidator.getInstance();
	/**
	 * The import entity ids validator.
	 */
	@Autowired
	private ImportEntityIdsValidator importEntityIdsValidator;

	/**
	 * Validate Full Election Event Data Import Request.
	 *
	 * @param fullElectionEventDataImportRequest the full election event data import request
	 * @param errors                             the errors
	 */
	public void validate(final ElectionEventConfigDataImportRequest fullElectionEventDataImportRequest, final Errors errors) {

		if (fullElectionEventDataImportRequest.getElectionEvents() == null || fullElectionEventDataImportRequest.getElectionEvents().isEmpty()) {
			errors.rejectValue("ElectionEvents", "electionEvents.empty");
			return;
		}

		for (final ElectionEventImport electionEventImport : fullElectionEventDataImportRequest.getElectionEvents()) {
			validateEntityIds(electionEventImport, errors);
			validateElectionEventDates(electionEventImport, errors);
			loopAndValidateBallotBoxDates(electionEventImport, errors);
			validateElectionEventGracePeriod(electionEventImport, errors);
		}
	}

	/**
	 * Check ballot box grace period parameter.
	 *
	 * @param electionEventGracePeriod the minimum threshold
	 * @param errors                   the errors
	 * @return true, if successful
	 */
	private boolean checkEEGracePeriod(final String electionEventGracePeriod, final Errors errors) {

		boolean isNumberOk = true;

		if (electionEventGracePeriod.length() == 0) {
			LogUtil.error("Grace period minimum threshold field is empty.");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.empty");
			isNumberOk = false;
		} else if (integerValidator.validate(electionEventGracePeriod) == null) {
			LogUtil.error("Grace period minimum threshold is not a number.");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.notNumberOrNumberOutOfLimits");
			isNumberOk = false;
		}

		return isNumberOk;
	}

	/**
	 * Validate election event grace period
	 *
	 * @param electionEventImport the ballot box import
	 * @param errors              the errors
	 */
	private void validateElectionEventGracePeriod(final ElectionEventImport electionEventImport, final Errors errors) {

		final String gracePeriod = electionEventImport.getGracePeriod();

		if (gracePeriod == null) {
			LogUtil.error("Election event grace period is null.");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.null");
			return;
		}

		if (!checkEEGracePeriod(gracePeriod, errors)) {
			return;
		}

		final int integerElectionEventGracePeriod = Integer.parseInt(gracePeriod);

		if (integerElectionEventGracePeriod < GRACE_PERIOD_MIN) {
			LogUtil.error("Grace period minimum threshold is less than " + GRACE_PERIOD_MIN + ".");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.lessThanMinimum");
		} else if (integerElectionEventGracePeriod > GRACE_PERIOD_MAX) {
			LogUtil.error("Grace period minimum threshold is bigger than maximum: " + GRACE_PERIOD_MIN + ".");
			errors.rejectValue("threshold", "electionEvent.gracePeriod.biggerThanMaximum");
		}

		if (errors.getErrorCount() == 0) {
			loopAndValidateBallotBoxGracePeriod(electionEventImport, errors);
		}

	}

	/**
	 * Loop and validate ballot box dates.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void loopAndValidateBallotBoxDates(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getBallotBoxes() != null) {
			for (final BallotBoxImport ballotBoxImport : electionEventImport.getBallotBoxes()) {
				validateBallotBoxDates(ballotBoxImport, errors);
			}
		}
	}

	/**
	 * Loop and validate ballot box dates.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void loopAndValidateBallotBoxGracePeriod(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getBallotBoxes() != null) {
			for (final BallotBoxImport ballotBoxImport : electionEventImport.getBallotBoxes()) {
				validateBallotBoxGracePeriod(ballotBoxImport, electionEventImport, errors);
			}
		}
	}

	/**
	 * Validate entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateEntityIds(final ElectionEventImport electionEventImport, final Errors errors) {
		importEntityIdsValidator.validateIdsForElectionEventConfig(electionEventImport, errors);
	}

	/**
	 * Validate election event dates.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateElectionEventDates(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getDateFrom() == null) {
			errors.rejectValue("dateFrom", "election.event.dateFrom.null");
		} else {
			validateElectionEventFromDate(electionEventImport, errors);
		}

		if (electionEventImport.getDateTo() == null) {
			errors.rejectValue("dateTo", "election.event.dateTo.null");
		} else {
			validateElectionEventToDate(electionEventImport, errors);
		}
	}

	/**
	 * Validate election event from date.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateElectionEventFromDate(final ElectionEventImport electionEventImport, final Errors errors) {

		Date fromDate = null;
		try {
			if (dateValidator.validate(electionEventImport.getDateFrom(), importDatePattern) == null) {
				errors.rejectValue("dateFrom", "election.event.dateFrom.invalid");
				return;
			}
			fromDate = importDateFormat.parse(electionEventImport.getDateFrom());

			electionEventImport.setDateFrom(systemDateFormat.format(fromDate));
		} catch (final ParseException e) {
			errors.rejectValue("dateFrom", "election.event.dateFrom.invalidFormat");
		}
	}

	/**
	 * Validate election event to date.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateElectionEventToDate(final ElectionEventImport electionEventImport, final Errors errors) {
		Date toDate = null;
		try {
			if (dateValidator.validate(electionEventImport.getDateTo(), importDatePattern) == null) {
				errors.rejectValue("dateTo", "election.event.dateTo.invalid");
				return;
			}

			toDate = importDateFormat.parse(electionEventImport.getDateTo());

			electionEventImport.setDateTo(systemDateFormat.format(toDate));
		} catch (final ParseException e) {
			errors.rejectValue("dateTo", "election.event.dateTo.invalidFormat");
		}
	}

	/**
	 * Validate ballot box dates.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @param errors          the errors
	 */
	private void validateBallotBoxDates(final BallotBoxImport ballotBoxImport, final Errors errors) {

		if (ballotBoxImport.getDateFrom() == null) {
			errors.rejectValue("dateFrom", "ballotBox.dateFrom.null");
		} else {
			validateBallotBoxFromDate(ballotBoxImport, errors);
		}

		if (ballotBoxImport.getDateTo() == null) {
			errors.rejectValue("dateTo", "ballotBox.dateTo.null");
		} else {
			validateBallotBoxToDate(ballotBoxImport, errors);
		}
	}

	/**
	 * Validate ballot box from date.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @param errors          the errors
	 */
	private void validateBallotBoxFromDate(final BallotBoxImport ballotBoxImport, final Errors errors) {

		Date fromDate = null;
		try {
			if (dateValidator.validate(ballotBoxImport.getDateFrom(), importDatePattern) == null) {
				errors.rejectValue("dateFrom", "ballotBox.dateFrom.invalid");
				return;
			}
			fromDate = importDateFormat.parse(ballotBoxImport.getDateFrom());

			ballotBoxImport.setDateFrom(systemDateFormat.format(fromDate));
		} catch (final ParseException e) {
			errors.rejectValue("dateFrom", "ballotBox.dateFrom.invalidFormat");
		}
	}

	/**
	 * Validate ballot box to date.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @param errors          the errors
	 */
	private void validateBallotBoxToDate(final BallotBoxImport ballotBoxImport, final Errors errors) {
		Date toDate = null;
		try {
			if (dateValidator.validate(ballotBoxImport.getDateTo(), importDatePattern) == null) {
				errors.rejectValue("dateTo", "ballotBox.dateTo.invalid");
				return;
			}

			toDate = importDateFormat.parse(ballotBoxImport.getDateTo());

			ballotBoxImport.setDateTo(systemDateFormat.format(toDate));
		} catch (final ParseException e) {
			errors.rejectValue("dateTo", "ballotBox.dateTo.invalidFormat");
		}
	}

	/**
	 * Validate ballot box grace period.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @param errors          the errors
	 */
	private void validateBallotBoxGracePeriod(final BallotBoxImport ballotBoxImport, final ElectionEventImport electionEventImport, final Errors errors) {

		final String bbGracePeriod = ballotBoxImport.getGracePeriod();

		if (bbGracePeriod == null || bbGracePeriod.isEmpty()) {
			ballotBoxImport.setGracePeriod(electionEventImport.getGracePeriod());
		} else {

			if (!checkBBGracePeriod(bbGracePeriod, errors)) {
				return;
			}

			final int integerBBGracePeriod = Integer.parseInt(bbGracePeriod);

			if (integerBBGracePeriod < GRACE_PERIOD_MIN) {
				LogUtil.error("Grace period is less than minimum " + GRACE_PERIOD_MIN + ".");
				errors.rejectValue("gracePeriod", "ballotBox.gracePeriod.lessThanMinimum");
				return;
			}

			final int integerEEGracePeriod = Integer.parseInt(electionEventImport.getGracePeriod());

			if (integerBBGracePeriod > integerEEGracePeriod) {
				LogUtil.error("Ballot box grace period is longer than election event one");
				errors.rejectValue("gracePeriod", "ballotBox.gracePeriod.longerThanElectionEventGracePeriod");
			}
		}
	}

	/**
	 * Check ballot box grace period parameter.
	 *
	 * @param ballotBoxGracePeriod the minimum threshold
	 * @param errors               the errors
	 * @return true, if successful
	 */
	private boolean checkBBGracePeriod(final String ballotBoxGracePeriod, final Errors errors) {

		boolean isNumberOk = true;

		if (ballotBoxGracePeriod.length() == 0) {
			LogUtil.error("Grace period minimum threshold field is empty.");
			errors.rejectValue("gracePeriod", "ballotBox.gracePeriod.empty");
			isNumberOk = false;
		} else if (integerValidator.validate(ballotBoxGracePeriod) == null) {
			LogUtil.error("Grace period minimum threshold is not a number.");
			errors.rejectValue("gracePeriod", "ballotBox.gracePeriod.notNumberOrNumberOutOfLimits");
			isNumberOk = false;
		}

		return isNumberOk;
	}
}
