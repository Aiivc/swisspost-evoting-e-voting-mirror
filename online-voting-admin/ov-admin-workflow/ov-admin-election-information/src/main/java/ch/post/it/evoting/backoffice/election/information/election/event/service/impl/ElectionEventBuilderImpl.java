/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import static org.apache.commons.lang3.StringUtils.isEmpty;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventBuilder;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.exception.ElectionEventException;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Class ElectionEventBuilderImpl.
 */
class ElectionEventBuilderImpl implements ElectionEventBuilder {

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
	 * The election event.
	 */
	private ElectionEvent electionEvent;
	/**
	 * The election event settings.
	 */
	private ElectionEventSettings electionEventSettings;
	/**
	 * The tenant.
	 */
	private Tenant tenant;

	/**
	 * Instantiates a new election event builder impl.
	 *
	 * @param requestData           the request data
	 * @param languageTag           the language tag
	 * @param electionEventSettings the election event settings
	 * @param tenant                the tenant
	 */
	public ElectionEventBuilderImpl(final CreateUpdateElectionEventRequest requestData, final String languageTag,
			final ElectionEventSettings electionEventSettings, final Tenant tenant) {
		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		timeZone = requestData.getTimeZone();
		dateFrom = requestData.getDateFrom();
		dateTo = requestData.getDateTo();
		status = Status.NEW;
		gracePeriod = requestData.getGracePeriod();

		this.languageTag = languageTag;
		this.electionEventSettings = electionEventSettings;

		this.tenant = tenant;
	}

	/**
	 * Instantiates a new election event builder impl.
	 *
	 * @param electionEvent the election event
	 * @param requestData   the request data
	 * @param languageTag   the language tag
	 */
	public ElectionEventBuilderImpl(final ElectionEvent electionEvent, final CreateUpdateElectionEventRequest requestData, final String languageTag) {

		if (requestData == null) {
			throw new ElectionEventException("Election event is null");
		}

		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		timeZone = requestData.getTimeZone();
		dateFrom = requestData.getDateFrom();
		dateTo = requestData.getDateTo();
		status = Status.NEW;
		gracePeriod = requestData.getGracePeriod();
		this.electionEvent = electionEvent;
		this.languageTag = languageTag;
	}

	/**
	 * Builds the.
	 *
	 * @return the election event
	 * @see ElectionEventBuilder#build()
	 */
	@Override
	public ElectionEvent build() {

		validateFields();
		final Date now = new Date();

		if (electionEvent == null) {
			electionEvent = new ElectionEvent();
			electionEvent.setId(PrimaryKeyGenerator.generate());
			electionEvent.setCreated(now);

			/* Set the default tenant */
			electionEvent.setTenant(tenant);

			/* Set the default election event settings */
			electionEvent.setElectionEventSettings(electionEventSettings);
		}

		electionEvent.setTitle(title.trim());
		electionEvent.setAlias(alias);
		electionEvent.setDescription(description);
		electionEvent.setTimeZone(timeZone);
		electionEvent.setDateFrom(getDateForString(dateFrom, languageTag));
		electionEvent.setDateTo(getDateForString(dateTo, languageTag));
		electionEvent.setLastModified(now);
		electionEvent.setStatus(status);
		electionEvent.setGracePeriod(Integer.parseInt(gracePeriod));

		return electionEvent;
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		if (isEmpty(title)) {
			throw new ElectionEventException("Title must not be null/empty in election event");
		}

		if (isEmpty(dateFrom)) {
			throw new ElectionEventException("Date from must not be null/empty in election event");
		}

		if (isEmpty(dateTo)) {
			throw new ElectionEventException("Date to must not be null/empty in election event");
		}

		if (isEmpty(gracePeriod)) {
			throw new ElectionEventException("Grace period must not be null/empty in election event");
		}

		if (alias != null) {
			alias = alias.trim();
		}

		if (description != null) {
			description = description.trim();
		}
	}

	/**
	 * Gets the date for string.
	 *
	 * @param dateStr     the date str
	 * @param languageTag the language tag e.g. en-UK
	 * @return the date from string
	 */
	private Date getDateForString(final String dateStr, final String languageTag) {

		final String dateFormat = SupportedLocale.getDateAndTimeFormatForLanguageTag(languageTag);

		if (dateFormat == null) {
			throw new ElectionEventException("Unsupported language tag: " + languageTag);
		}

		final DateFormat df = new SimpleDateFormat(dateFormat, Locale.forLanguageTag(languageTag));
		Date date = null;

		try {
			date = df.parse(dateStr);
		} catch (final ParseException e) {
			throw new ElectionEventException("Parse date exception " + dateStr, e);
		}

		return date;
	}

}
