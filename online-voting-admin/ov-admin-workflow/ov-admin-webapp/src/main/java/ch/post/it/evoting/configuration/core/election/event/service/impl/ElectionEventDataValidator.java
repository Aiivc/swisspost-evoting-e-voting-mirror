/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import java.util.Calendar;
import java.util.Date;

import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.DateValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.joda.time.DateTimeZone;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest.MODE_TYPE;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.commons.validation.TimeZoneOffset;

/**
 * The Class CustomValidator.
 */
@Component
class ElectionEventDataValidator {

	/**
	 * The Constant TITLE_MAX_LENGTH.
	 */
	private static final int TITLE_MAX_LENGTH = 100;
	/**
	 * The Constant ALIAS_MAX_LENGTH.
	 */
	private static final int ALIAS_MAX_LENGTH = 50;
	/**
	 * The Constant DESCRIPTION_MAX_LENGTH.
	 */
	private static final int DESCRIPTION_MAX_LENGTH = 200;
	/**
	 * The Constant HTML_TAGS_REGEX.
	 */
	private static final String HTML_TAGS_REGEX = "<[^>]*>";
	/**
	 * The Constant EMPTY_STRING.
	 */
	private static final String EMPTY_STRING = "";
	/**
	 * The Constant THRESHOLD_MAX_NUMBER.
	 */
	private static final int GRACE_PERIOD_MAX = 99999;
	/**
	 * The Constant THRESHOLD_MAX_NUMBER.
	 */
	private static final int GRACE_PERIOD_MIN = 0;
	/**
	 * The locale service.
	 */
	private final LocaleService localeService;
	/**
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The administration authority service.
	 */
	private final AdministrationAuthorityService administrationAuthorityService;

	/**
	 * The election event service.
	 */
	private final ElectionEventService electionEventService;

	/**
	 * The field strictness validator.
	 */
	private final FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Instantiates a new election event data validator.
	 *
	 * @param localeService the locale service
	 */
	@Autowired
	public ElectionEventDataValidator(final LocaleService localeService, AdministrationAuthorityService administrationAuthorityService,
			ElectionEventService electionEventService, FieldStrictnessValidator fieldStrictnessValidator) {
		this.localeService = localeService;
		this.administrationAuthorityService = administrationAuthorityService;
		this.electionEventService = electionEventService;
		this.fieldStrictnessValidator = fieldStrictnessValidator;
	}

	/**
	 * Validate considering locks.
	 *
	 * @param createUpdateElectionEventRequest the create update election event request
	 * @param id                               the id
	 * @param errors                           the errors
	 */
	public void validateConsideringLocks(final CreateUpdateElectionEventRequest createUpdateElectionEventRequest, final String id,
			final Errors errors) {

		checkIfLocked(id, errors);
		validate(createUpdateElectionEventRequest, errors);
	}

	/**
	 * Validate.
	 *
	 * @param obj    the obj
	 * @param errors the errors
	 * @see org.springframework.validation.Validator#validate(java.lang.Object, org.springframework.validation.Errors)
	 */
	public void validate(final Object obj, final Errors errors) {

		final CreateUpdateElectionEventRequest createElectionEventRequest = (CreateUpdateElectionEventRequest) obj;

		validateTitle(createElectionEventRequest.getTitle(), errors);

		validateAlias(createElectionEventRequest.getAlias(), createElectionEventRequest.getMode(), errors);

		validateDescription(createElectionEventRequest.getDescription(), createElectionEventRequest.getMode(), errors);

		validateTimeZone(createElectionEventRequest.getTimeZone(), errors);

		final Date dateFrom = validateDate("dateFrom", createElectionEventRequest.getDateFrom(), errors);

		final Date dateTo = validateDate("dateTo", createElectionEventRequest.getDateTo(), errors);

		if (dateFrom != null && dateTo != null) {
			validateFromAndTo(dateFrom, dateTo, errors);
		}

		if (createElectionEventRequest.getMode().equals(MODE_TYPE.CREATE)) {
			validatePQGSeed(createElectionEventRequest, errors);
		}

		validateElectionEventGracePeriod(createElectionEventRequest.getGracePeriod(), errors);

		doBoundAdministrationAuthorityValidation(createElectionEventRequest.getBoundAdministrationAuthorityId(), createElectionEventRequest.getMode(),
				errors);
	}

	/**
	 * Validate time zone.
	 *
	 * @param timeZone the time zone
	 * @param errors   the errors
	 */
	void validateTimeZone(final String timeZone, final Errors errors) {

		if (timeZone == null) {
			LogUtil.error("Time zone is null.");
			errors.rejectValue("timeZone", "election.event.timeZone.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(timeZone)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("timeZone", "election.event.timeZone.contains.illegal.character");
			return;
		}

		try {
			DateTimeZone.forID(timeZone);
		} catch (final IllegalArgumentException ex) {
			LogUtil.error(ex, "Time zone has invalid format.");
			errors.rejectValue("timeZone", "election.event.timeZone.invalid.format");
			return;
		}

		for (final TimeZoneOffset offset : TimeZoneOffset.values()) {

			if (offset.getTimeZoneOffset().equals(timeZone)) {
				return;
			}
		}

		LogUtil.error("Time zone is not available.");
		errors.rejectValue("timeZone", "election.event.timeZone.not.available");
	}

	/**
	 * Validate title.
	 *
	 * @param title  the title
	 * @param errors the errors
	 */
	void validateTitle(final String title, final Errors errors) {

		if (title == null) {
			LogUtil.error("Title is null.");
			errors.rejectValue("title", "election.event.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("title", "election.event.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "election.event.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "election.event.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "election.event.title.htmlTags");
		}
	}

	/**
	 * Validate alias.
	 *
	 * @param alias  the alias
	 * @param mode   the mode
	 * @param errors the errors
	 */
	void validateAlias(final String alias, final MODE_TYPE mode, final Errors errors) {

		if (alias == null) {
			if (mode.equals(MODE_TYPE.UPDATE)) {
				LogUtil.error("Alias is null.");
				errors.rejectValue("alias", "election.event.alias.null");
			}
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("alias", "election.event.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "election.event.alias.tooLong");
		}

		final String wihtoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "election.event.alias.htmlTags");
		}
	}

	/**
	 * Validate description.
	 *
	 * @param description the description
	 * @param mode        the mode
	 * @param errors      the errors
	 */
	void validateDescription(final String description, final MODE_TYPE mode, final Errors errors) {

		if (description == null) {
			if (mode.equals(MODE_TYPE.UPDATE)) {
				LogUtil.error("Description is null.");
				errors.rejectValue("description", "election.event.description.null");
			}
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "election.event.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "election.event.description.htmlTags");
		}
	}

	/**
	 * Validate date.
	 *
	 * @param field   the field
	 * @param dateStr the date str
	 * @param errors  the errors
	 * @return the date
	 */
	Date validateDate(final String field, final String dateStr, final Errors errors) {

		final DateValidator dateValidator = DateValidator.getInstance();

		if (dateStr == null) {
			LogUtil.error(field + " is null.");
			errors.rejectValue(field, "election.event." + field + ".null");
			return null;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(dateStr)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue(field, "election.event" + field + "contains.illegal.character");
			return null;
		}

		final String trimDateStr = dateStr.trim();

		final String dateFormat = SupportedLocale.getDateAndTimeFormatForLanguageTag(localeService.getCurrentUserLocale().toLanguageTag());

		if (dateFormat == null) {
			LogUtil.error("Not supported date format");
			errors.rejectValue(field, "election.event." + field + ".invalidFormat");
			return null;
		}

		if (!localeService.isValidDateString(trimDateStr, localeService.getCurrentUserLocale().toLanguageTag())) {
			LogUtil.error("Invalid date format." + trimDateStr);
			errors.rejectValue(field, "election.event." + field + ".invalidFormat");
			return null;
		}

		final Date date = dateValidator.validate(trimDateStr, dateFormat, localeService.getCurrentUserLocale());

		if (date == null) {
			LogUtil.error("Invalid date format." + trimDateStr);
			errors.rejectValue(field, "election.event." + field + ".invalidFormat");
		}

		return date;
	}

	/**
	 * Validate from and to.
	 *
	 * @param dateFrom the date from
	 * @param dateTo   the date to
	 * @param errors   the errors
	 */
	void validateFromAndTo(final Date dateFrom, final Date dateTo, final Errors errors) {

		final Calendar calendarFrom = Calendar.getInstance(localeService.getCurrentUserLocale());
		calendarFrom.setTime(dateFrom);

		final Calendar calendarTo = Calendar.getInstance(localeService.getCurrentUserLocale());
		calendarTo.setTime(dateTo);

		if (calendarTo.before(calendarFrom)) {
			LogUtil.error("DateTo is before DateFrom.");
			errors.rejectValue("dateTo", "election.event.dateTo.beforeDateFrom");
		}

		if (calendarTo.equals(calendarFrom)) {
			LogUtil.error("DateTo is equal to DateFrom.");
			errors.rejectValue("dateTo", "election.event.dateTo.equals.dateFrom");
		}
	}

	/**
	 * Validate the encryption parameters
	 *
	 * @param p
	 * @param q
	 * @param g
	 * @param seed
	 */
	void validatePQGSeed(final CreateUpdateElectionEventRequest request, final Errors errors) {
		if (request.getP() == null || request.getP().isEmpty()) {
			LogUtil.error("Invalid empty p value");
			errors.rejectValue("p", "election.event.p.empty");
		}
		if (request.getQ() == null || request.getQ().isEmpty()) {
			LogUtil.error("Invalid empty q value");
			errors.rejectValue("q", "election.event.q.empty");
		}
		if (request.getG() == null || request.getG().isEmpty()) {
			LogUtil.error("Invalid empty g value");
			errors.rejectValue("g", "election.event.g.empty");
		}

		if (request.getSeed() == null || request.getSeed().isEmpty()) {
			LogUtil.error("Invalid empty initialSeed value");
			errors.rejectValue("seed", "election.event.seed.empty");
		}

		if (request.getRepresentations() == null) {
			LogUtil.error("Invalid empty representations value");
			errors.rejectValue("representations", "election.event.representations.empty");
		}
	}

	/**
	 * Validate election event grace period
	 *
	 * @param gracePeriod the electoin event to import
	 * @param errors      the errors
	 */
	void validateElectionEventGracePeriod(final String gracePeriod, final Errors errors) {

		if (gracePeriod == null) {
			LogUtil.error("Election event grace period is null.");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.null");
			return;
		}

		if (!checkElectionEventGracePeriod(gracePeriod, errors)) {
			return;
		}

		final int integerElectionEventGracePeriod = Integer.parseInt(gracePeriod);

		if (integerElectionEventGracePeriod < GRACE_PERIOD_MIN) {
			LogUtil.error("Grace period is less than " + GRACE_PERIOD_MIN + ".");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.lessThanMinimum");
		} else if (integerElectionEventGracePeriod > GRACE_PERIOD_MAX) {
			LogUtil.error("Grace period is bigger than maximum: " + GRACE_PERIOD_MIN + ".");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.biggerThanMaximum");
		}

	}

	/**
	 * Do bound administration authority validation.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param mode                      the mode
	 * @param errors                    the errors
	 */
	private void doBoundAdministrationAuthorityValidation(final String administrationAuthorityId, final MODE_TYPE mode, final Errors errors) {

		if (administrationAuthorityId == null) {
			return;
		}

		if (mode.equals(MODE_TYPE.CREATE)) {
			LogUtil.error("Cannot bind administration authority on create of electionEvent");
			errors.rejectValue("administrationAuthorityId", "electionEvent.bound.administrationAuthority.should.not.be.on.create");
		}

		if (mode.equals(MODE_TYPE.UPDATE)) {
			final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService
					.getAdministrationAuthorityById(administrationAuthorityId);

			if (!administrationAuthorityData.getErrors().isEmpty()) {
				LogUtil.error("Invalid administrationAuthorityId id to bound: " + administrationAuthorityId);
				errors.rejectValue("administrationAuthorityId", "electionEvent.bind.administrationAuthority.error.in.finding");
				return;
			}
		}
	}

	/**
	 * Check if locked.
	 *
	 * @param id     the id
	 * @param errors the errors
	 */
	private void checkIfLocked(final String id, final Errors errors) {

		if (id == null) {
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(id)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("id", "election.event.id.contains.illegal.character");
			return;
		}

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(id);

		if (!electionEventData.getErrors().isEmpty()) {
			return;
		}

		final ElectionEvent electionEvent = electionEventData.getElectionEvents().get(0);

		if (electionEvent.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("Cannot update because Election  Event is locked. ID: " + electionEvent.getId());
			errors.rejectValue("id", "electionEvent.cannot.update.locked");
		}
	}

	/**
	 * Check and extract grace period.
	 *
	 * @param electionEventGracePeriod the minimum grace period
	 * @param errors                   the errors
	 * @return true, if successful
	 */
	private boolean checkElectionEventGracePeriod(final String electionEventGracePeriod, final Errors errors) {

		boolean isNumberOk = true;

		if (electionEventGracePeriod.length() == 0) {
			LogUtil.error("Election event grace period is empty.");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.empty");
			isNumberOk = false;
		} else if (integerValidator.validate(electionEventGracePeriod) == null) {
			LogUtil.error("Election event grace period is not a number.");
			errors.rejectValue("gracePeriod", "electionEvent.gracePeriod.notNumberOrNumberOutOfLimits");
			isNumberOk = false;
		}

		return isNumberOk;
	}
}
