/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxBuilder;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.exception.BallotBoxException;
import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotBoxBuilderImpl.
 */
public class BallotBoxBuilderImpl implements BallotBoxBuilder {

	/**
	 * The title.
	 */
	private final String title;
	/**
	 * The time zone.
	 */
	private final String timeZone;
	/**
	 * The date from.
	 */
	private final String dateFrom;
	/**
	 * The date to.
	 */
	private final String dateTo;
	/**
	 * The status.
	 */
	private final Status status;
	/**
	 * The language tag.
	 */
	private final String languageTag;
	/**
	 * The election event.
	 */
	private final ElectionEvent electionEvent;
	/**
	 * If the ballot box is a test.
	 */
	private final String test;
	/**
	 * The grace period.
	 */
	private final String gracePeriod;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The ballotBox.
	 */
	private BallotBox ballotBox;

	/**
	 * Instantiates a new ballot box builder impl.
	 *
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 * @param languageTag   the language tag
	 */
	public BallotBoxBuilderImpl(final CreateUpdateBallotBoxRequest requestData, final ElectionEvent electionEvent, final String languageTag) {
		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		timeZone = requestData.getTimeZone();
		dateFrom = requestData.getDateFrom();
		dateTo = requestData.getDateTo();
		test = requestData.getTest();
		status = Status.NEW;
		gracePeriod = requestData.getGracePeriod();
		this.languageTag = languageTag;
		this.electionEvent = electionEvent;
	}

	/**
	 * Instantiates a new ballot box builder impl.
	 *
	 * @param ballotBox     the ballot box
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 * @param languageTag   the language tag
	 */
	public BallotBoxBuilderImpl(final BallotBox ballotBox, final CreateUpdateBallotBoxRequest requestData, final ElectionEvent electionEvent,
			final String languageTag) {

		if (requestData == null) {
			throw new BallotBoxException("Ballot box is null");
		}

		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		timeZone = requestData.getTimeZone();
		dateFrom = requestData.getDateFrom();
		dateTo = requestData.getDateTo();
		test = requestData.getTest();
		status = Status.NEW;
		gracePeriod = requestData.getGracePeriod();
		this.ballotBox = ballotBox;
		this.languageTag = languageTag;
		this.electionEvent = electionEvent;
	}

	/**
	 * Builds the ballot box.
	 *
	 * @return the ballot box
	 * @see BallotBoxBuilder#build()
	 */
	@Override
	public BallotBox build() {

		validateFields();
		Date now = new Date();

		if (ballotBox == null) {
			ballotBox = new BallotBox();
			ballotBox.setId(PrimaryKeyGenerator.generate());
			ballotBox.setCreated(now);
		}

		ballotBox.setTitle(title.trim());
		ballotBox.setAlias(alias);
		ballotBox.setDescription(description);
		ballotBox.setTimeZone(timeZone);
		ballotBox.setDateFrom(getDateForString(dateFrom, languageTag));
		ballotBox.setDateTo(getDateForString(dateTo, languageTag));
		ballotBox.setLastModified(now);
		ballotBox.setStatus(status);
		ballotBox.setElectionEvent(electionEvent);
		ballotBox.setGracePeriod(Integer.parseInt(gracePeriod));
		if (test != null) {
			ballotBox.setTest("true".equals(test));
		}

		return ballotBox;
	}

	/**
	 * Gets the date for string.
	 *
	 * @param dateStr     the date str
	 * @param languageTag the language tag e.g. en-UK
	 * @return the date from string
	 */
	private Date getDateForString(final String dateStr, final String languageTag) {

		String dateFormat = SupportedLocale.getDateAndTimeFormatForLanguageTag(languageTag);

		if (dateFormat == null) {
			throw new BallotBoxException("Unsupported language tag: " + languageTag);
		}

		DateFormat df = new SimpleDateFormat(dateFormat, Locale.forLanguageTag(languageTag));
		Date date = null;

		try {
			date = df.parse(dateStr);
		} catch (ParseException e) {
			throw new BallotBoxException("Parse date exception " + dateStr);
		}

		return date;
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		confirmFieldsNotNullOrEmpty();

		trimFieldsIfNecessary();
	}

	/**
	 * Confirm that certain fields are not null or empty.
	 */
	private void confirmFieldsNotNullOrEmpty() {

		if (electionEvent == null) {
			LogUtil.error("Election event is null");
			throw new BallotBoxException("Election event is null");
		}

		if (title == null || title.isEmpty()) {
			LogUtil.error("Title must not be null in ballot box");
			throw new BallotBoxException("Title must not be null in ballot box");
		}

		if (test == null || test.isEmpty()) {
			LogUtil.error("Test flag must not be null or empty in ballot box");
			throw new BallotBoxException("Test flag must not be null or empty in ballot box");
		}
	}

	/**
	 * Trim fields if necessary.
	 */
	private void trimFieldsIfNecessary() {

		if (alias != null) {
			alias = alias.trim();
		}

		if (description != null) {
			description = description.trim();
		}
	}
}
