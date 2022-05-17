/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.joda.time.DateTimeZone;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.commons.validation.TimeZoneOffset;

/**
 * The Class BallotBoxDataValidator.
 */
@Component
public class BallotBoxDataValidator {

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
	 * The Constant UPDATE.
	 */
	private static final String UPDATE = "update";
	/**
	 * The Constant CREATE.
	 */
	private static final String CREATE = "create";
	/**
	 * The ballot box service.
	 */
	@Autowired
	private final BallotBoxService ballotBoxService;
	/**
	 * The election event service.
	 */
	@Autowired
	private final ElectionEventService electionEventService;
	/**
	 * The field strictness validator.
	 */
	@Autowired
	private final FieldStrictnessValidator fieldStrictnessValidator;
	/**
	 * The ballot service.
	 */
	private final BallotService ballotService;
	/**
	 * The electoral authority service.
	 */
	private final ElectoralAuthorityService electoralAuthorityService;
	/**
	 * The voting card set service.
	 */
	private final VotingCardSetService votingCardSetService;
	/**
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The ballot box bindings validator.
	 */
	private final BallotBoxBindingsValidator ballotBoxBindingsValidator;
	/**
	 * The ballot box date ranges validator.
	 */
	private final BallotBoxDateRangesValidator ballotBoxDateRangesValidator;

	/**
	 * Instantiates a new ballot box data validator.
	 *
	 * @param ballotService             the ballot service
	 * @param electoralAuthorityService the electoral authority service
	 * @param ballotBoxService          the ballot box service
	 * @param votingCardSetService      the voting card set service
	 * @param fieldStrictnessValidator  the field strictness validator
	 */
	@Autowired
	public BallotBoxDataValidator(final BallotService ballotService, final ElectoralAuthorityService electoralAuthorityService,
			final BallotBoxService ballotBoxService, final ElectionEventService electionEventService, final VotingCardSetService votingCardSetService,
			final FieldStrictnessValidator fieldStrictnessValidator, final BallotBoxBindingsValidator ballotBoxBindingsValidator,
			final BallotBoxDateRangesValidator ballotBoxDateRangesValidator) {

		this.ballotService = ballotService;
		this.electoralAuthorityService = electoralAuthorityService;
		this.ballotBoxService = ballotBoxService;
		this.electionEventService = electionEventService;
		this.votingCardSetService = votingCardSetService;
		this.fieldStrictnessValidator = fieldStrictnessValidator;
		this.ballotBoxBindingsValidator = ballotBoxBindingsValidator;
		this.ballotBoxDateRangesValidator = ballotBoxDateRangesValidator;
	}

	/**
	 * Validate considering locks.
	 *
	 * @param createUpdateBallotBoxRequest the create update ballot box request
	 * @param id                           the id
	 * @param errors                       the errors
	 * @param electionEventData
	 */
	public void validateConsideringLocks(final CreateUpdateBallotBoxRequest createUpdateBallotBoxRequest, final String id, final Errors errors,
			final ElectionEventData electionEventData) {

		checkIfLocked(id, errors);

		final List<String> boundVotingCardSetIds = createUpdateBallotBoxRequest.getBoundVotingCardSetIds();
		ballotBoxBindingsValidator.validateThatBoundVotingCardSetIdsContainLockedEntity(id, boundVotingCardSetIds, errors);

		validate(createUpdateBallotBoxRequest, errors, electionEventData);
	}

	/**
	 * Validate.
	 *
	 * @param createUpdateBallotBoxRequest the create update ballot box request
	 * @param errors                       the errors
	 * @param electionEventData
	 */
	public void validate(final CreateUpdateBallotBoxRequest createUpdateBallotBoxRequest, final Errors errors, final ElectionEventData electionEventData) {

		final String mode = createUpdateBallotBoxRequest.getMode();
		validateTitle(createUpdateBallotBoxRequest.getTitle(), errors);
		validateAlias(createUpdateBallotBoxRequest.getAlias(), mode, errors);
		validateDescription(createUpdateBallotBoxRequest.getDescription(), mode, errors);

		final String ballotBoxTimeZone = createUpdateBallotBoxRequest.getTimeZone();

		validateTimeZone(ballotBoxTimeZone, errors);

		validateTestBallotBox(createUpdateBallotBoxRequest.getTest(), errors);

		validateBallotBoxGracePeriod(createUpdateBallotBoxRequest, errors);

		final String electionEventId = createUpdateBallotBoxRequest.getElectionEventId();

		doBoundVotingCardSetIdsValidation(electionEventId, createUpdateBallotBoxRequest.getBoundVotingCardSetIds(), errors);

		// Validate that the "From" date is before the "To" date.
		final Date ballotBoxDateFrom = ballotBoxDateRangesValidator.validateDate("dateFrom", createUpdateBallotBoxRequest.getDateFrom(), errors);

		final Date ballotBoxDateTo = ballotBoxDateRangesValidator.validateDate("dateTo", createUpdateBallotBoxRequest.getDateTo(), errors);

		if (ballotBoxDateFrom == null || ballotBoxDateTo == null) {
			errors.rejectValue("date", "ballotBox.date.incorrect");
			return;
		} else {
			ballotBoxDateRangesValidator.validateFromAndTo(ballotBoxDateFrom, ballotBoxDateTo, errors);
			final List<ElectionEvent> electionEvents = electionEventData.getElectionEvents();
			final Date offsetAwareBallotBoxDateTo = new Date(LocalDateTime.ofInstant(ballotBoxDateTo.toInstant(), ZoneId.of(ZoneOffset.UTC.getId()))
					.toInstant(ZoneOffset.of(ballotBoxTimeZone)).toEpochMilli());
			for (final ElectionEvent electionEvent : electionEvents) {
				final Date offsetAwareElectionEventDateTo = new Date(
						LocalDateTime.ofInstant(electionEvent.getDateTo().toInstant(), ZoneId.of(ZoneOffset.UTC.getId()))
								.toInstant(ZoneOffset.of(electionEvent.getTimeZone())).toEpochMilli());
				ballotBoxDateRangesValidator
						.validateBallotBoxToAndElectionEventTo(offsetAwareBallotBoxDateTo, offsetAwareElectionEventDateTo, ballotBoxTimeZone, errors);
			}
		}

		doBoundBallotValidation(createUpdateBallotBoxRequest.getElectionEventId(), createUpdateBallotBoxRequest.getBoundBallotId(), mode, errors);

		doBoundElectoralAuthorityValidation(createUpdateBallotBoxRequest.getElectionEventId(),
				createUpdateBallotBoxRequest.getBoundElectoralAuthorityId(), mode, errors);
	}

	/**
	 * Do bound voting card set ids validation.
	 *
	 * @param electionEventId  the election event id
	 * @param votingCardSetIds the voting card set ids
	 * @param errors           the errors
	 */
	void doBoundVotingCardSetIdsValidation(final String electionEventId, final List<String> votingCardSetIds, final Errors errors) {

		for (final String boundVotingCardSetId : votingCardSetIds) {
			final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(boundVotingCardSetId);

			if (votingCardSetData.getErrors().isEmpty()) {

				final VotingCardSet votingCardSet = votingCardSetData.getVotingCardSets().get(0);
				if (!electionEventId.equals(votingCardSet.getElectionEvent().getId())) {
					LogUtil.error("Error getting voting card set. Id: " + boundVotingCardSetId);
					errors.rejectValue("id", "ballotBox.bind.votingCardSet.error.in.election.id");
					break;
				}
			} else {
				LogUtil.error("Error getting voting card set. Id: " + boundVotingCardSetId);
				errors.rejectValue("id", "ballotBox.bind.votingCardSet.error.in.finding");
				break;
			}
		}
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
			errors.rejectValue("timeZone", "ballotBox.timeZone.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(timeZone)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("timeZone", "ballotBox.timeZone.contains.illegal.character");
			return;
		}

		try {
			DateTimeZone.forID(timeZone);
		} catch (final IllegalArgumentException e) {
			LogUtil.error(e, "Time zone has invalid format.");
			errors.rejectValue("timeZone", "ballotBox.timeZone.invalid.format");
			return;
		}

		for (final TimeZoneOffset offset : TimeZoneOffset.values()) {

			if (offset.getTimeZoneOffset().equals(timeZone)) {
				return;
			}
		}

		LogUtil.error("Time zone is not available.");
		errors.rejectValue("timeZone", "ballotBox.timeZone.not.available");
	}

	/**
	 * Validate title.
	 *
	 * @param title  the title
	 * @param errors the errors
	 */
	private void validateTitle(final String title, final Errors errors) {

		if (title == null) {
			LogUtil.error("Title is null.");
			errors.rejectValue("title", "ballotBox.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("title", "ballotBox.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "ballotBox.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "ballotBox.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "ballotBox.title.htmlTags");
		}
	}

	/**
	 * Validate alias.
	 *
	 * @param alias  the alias
	 * @param mode   the mode
	 * @param errors the errors
	 */
	private void validateAlias(final String alias, final String mode, final Errors errors) {

		if (alias == null) {
			if (mode.equals(UPDATE)) {
				LogUtil.error("Alias is null.");
				errors.rejectValue("alias", "ballotBox.alias.null");
			}
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("alias", "ballotBox.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "ballotBox.alias.tooLong");
		}

		final String wihtoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "ballotBox.alias.htmlTags");
		}
	}

	/**
	 * Validate description.
	 *
	 * @param description the description
	 * @param mode        the mode
	 * @param errors      the errors
	 */
	private void validateDescription(final String description, final String mode, final Errors errors) {

		if (description == null) {
			if (mode.equals(UPDATE)) {
				LogUtil.error("Description is null.");
				errors.rejectValue("description", "ballotBox.description.null");
			}
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "ballotBox.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "ballotBox.description.htmlTags");
		}
	}

	/**
	 * Validate test ballot box.
	 *
	 * @param testBallotBox the test ballot box
	 * @param errors        the errors
	 */
	private void validateTestBallotBox(final String testBallotBox, final Errors errors) {

		if (testBallotBox == null) {
			LogUtil.error("Test field of ballot box is null.");
			errors.rejectValue("test", "ballotBox.test.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(testBallotBox)) {
			LogUtil.error("Test field of ballot box contains illegal character.");
			errors.rejectValue("test", "ballotBox.test.contains.illegal.character");
			return;
		}

		if (!"true".equals(testBallotBox) && !"false".equals(testBallotBox)) {
			LogUtil.error("test Ballot Box flag is invalid.");
			errors.rejectValue("test", "ballotBox.test.flag.invalid");
		}
	}

	/**
	 * Do bound ballot validation.
	 *
	 * @param electionEventId the election event id
	 * @param boundBallotId   the bound ballot id
	 * @param mode            the mode
	 * @param errors          the errors
	 */
	private void doBoundBallotValidation(final String electionEventId, final String boundBallotId, final String mode, final Errors errors) {

		if (boundBallotId == null) {
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(boundBallotId)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("id", "ballot.id.contains.illegal.character");
			return;
		}

		if (mode.equals(CREATE)) {
			LogUtil.error("Cannot bind ballot on create of ballotBox");
			errors.rejectValue("ballotId", "ballotBox.bound.ballotId.should.not.be.on.create");
		}

		validateBoundBallotUpdate(mode, boundBallotId, electionEventId, errors);

	}

	/**
	 * Validate bound ballot update.
	 *
	 * @param mode            the mode
	 * @param boundBallotId   the bound ballot id
	 * @param electionEventId the election event id
	 * @param errors          the errors
	 */
	private void validateBoundBallotUpdate(final String mode, final String boundBallotId, final String electionEventId, final Errors errors) {

		if (mode.equals(UPDATE)) {

			final BallotData ballotData = ballotService.getBallotById(boundBallotId);

			if (ballotData == null) {
				LogUtil.error("Invalid ballot id to bound: " + boundBallotId);
				errors.rejectValue("ballotId", "ballotBox.bind.ballot.error.in.finding");
				return;
			}

			if (ballotData.getErrors().isEmpty()) {
				final String returnedElectionEventId = ballotData.getBallots().get(0).getElectionEvent().getId();
				checkElectionEventOfBoundObject(electionEventId, returnedElectionEventId, "ballot", errors);
				return;
			}

			LogUtil.error("Invalid ballot id to bound: " + boundBallotId);
			errors.rejectValue("ballotId", "ballotBox.bind.ballot.error.in.finding");

		}
	}

	/**
	 * Do bound electoral authority validation.
	 *
	 * @param electionEventId      the election event id
	 * @param electoralAuthorityId the electoral authority id
	 * @param mode                 the mode
	 * @param errors               the errors
	 */
	private void doBoundElectoralAuthorityValidation(final String electionEventId, final String electoralAuthorityId, final String mode,
			final Errors errors) {

		if (electoralAuthorityId == null) {
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(electoralAuthorityId)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("id", "electoralAuthority.id.contains.illegal.character");
			return;
		}

		if (mode.equals(CREATE)) {
			LogUtil.error("Cannot bind electoral authority on create of ballotBox");
			errors.rejectValue("electoralAuthorityId", "ballotBox.bound.electoralAuthority.should.not.be.on.create");
		}

		validateBoundElectoralAuthorityUpdate(mode, electoralAuthorityId, electionEventId, errors);
	}

	/**
	 * Validate bound electoral authority update.
	 *
	 * @param mode                 the mode
	 * @param electoralAuthorityId the electoral authority id
	 * @param electionEventId      the election event id
	 * @param errors               the errors
	 */
	private void validateBoundElectoralAuthorityUpdate(final String mode, final String electoralAuthorityId, final String electionEventId,
			final Errors errors) {

		if (mode.equals(UPDATE)) {

			final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId);

			if (electoralAuthorityData == null) {
				LogUtil.error("Invalid electoralAuthorityId id to bound: " + electoralAuthorityId);
				errors.rejectValue("electoralAuthorityId", "ballotBox.bind.electoralAuthority.error.in.finding");
				return;
			}

			if (electoralAuthorityData.getErrors().isEmpty()) {
				final String returnedElectionEventId = electoralAuthorityData.getElectoralAuthorities().get(0).getElectionEvent().getId();
				checkElectionEventOfBoundObject(electionEventId, returnedElectionEventId, "electoralAuthority", errors);
				return;
			}

			LogUtil.error("Invalid electoralAuthorityId id to bound: " + electoralAuthorityId);
			errors.rejectValue("electoralAuthorityId", "ballotBox.bind.electoralAuthority.error.in.finding");

		}
	}

	/**
	 * Check election event of bound object.
	 *
	 * @param electionEventId         the election event id
	 * @param returnedElectionEventId the returned election event id
	 * @param fieldName               the field name
	 * @param errors                  the errors
	 */
	private void checkElectionEventOfBoundObject(final String electionEventId, final String returnedElectionEventId, final String fieldName,
			final Errors errors) {

		if (!electionEventId.equals(returnedElectionEventId)) {
			LogUtil.error("Invalid election event id to for " + fieldName + " to bind: " + electionEventId);
			errors.rejectValue(fieldName + "Id", "ballotBox.bind." + fieldName + ".error.in.election.id");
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
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("id", "ballotBox.id.contains.illegal.character");
			return;
		}

		final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(id);

		if (!ballotBoxData.getErrors().isEmpty()) {
			return;
		}

		final BallotBox ballotBox = ballotBoxData.getBallotBoxes().get(0);

		if (ballotBox.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("Cannot update because Ballox Box is locked. ID: " + ballotBox.getId());
			errors.rejectValue("id", "ballotBox.cannot.update.locked");
		}
	}

	/**
	 * Validate election event grace period
	 *
	 * @param createUpdateBallotBoxRequest the electoin event to import
	 * @param errors                       the errors
	 */
	private void validateBallotBoxGracePeriod(final CreateUpdateBallotBoxRequest createUpdateBallotBoxRequest, final Errors errors) {

		final String bbGracePeriod = createUpdateBallotBoxRequest.getGracePeriod();
		final String eeId = createUpdateBallotBoxRequest.getElectionEventId();

		if (!checkBallotBoxGracePeriod(createUpdateBallotBoxRequest.getGracePeriod(), errors)) {
			return;
		}

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(eeId);

		if (!electionEventData.getErrors().isEmpty()) {
			LogUtil.error("Error trying to obtain election event with ID " + eeId);
			errors.addAllErrors((Errors) electionEventData.getErrors());
			return;
		}
		final ElectionEvent ee = electionEventData.getElectionEvents().get(0);
		final Integer eeGracePeriod = ee.getGracePeriod();

		final int intBBGracePeriod = Integer.parseInt(bbGracePeriod);
		if (intBBGracePeriod > eeGracePeriod) {
			LogUtil.error("Ballot box grace period is longer than election event one.");
			errors.rejectValue("ballotBoxGracePeriod", "ballotBox.gracePeriod.longerThanElectionEventGracePeriod");
			errors.rejectValue("electionEventGracePeriod", ee.getGracePeriod().toString());
		}

	}

	/**
	 * Check and extract grace period.
	 *
	 * @param gracePeriod the minimum threshold
	 * @param errors      the errors
	 * @return true, if successful
	 */
	private boolean checkBallotBoxGracePeriod(final String gracePeriod, final Errors errors) {

		boolean isNumberOk = true;

		if (gracePeriod == null) {
			LogUtil.error("Ballot box grace period is null");
			errors.rejectValue("gracePeriod", "ballotBox.gracePeriod.null");
			isNumberOk = false;
		} else if (gracePeriod.length() == 0) {
			LogUtil.error("Ballot box grace period is empty.");
			errors.rejectValue("gracePeriod", "ballotBox.gracePeriod.empty");
			isNumberOk = false;
		}
		if (integerValidator.validate(gracePeriod) == null) {
			LogUtil.error("Ballot box grace period is not a number.");
			errors.rejectValue("threshold", "ballotBox.gracePeriod.notNumberOrNumberOutOfLimits");
			isNumberOk = false;
		}

		return isNumberOk;
	}
}
