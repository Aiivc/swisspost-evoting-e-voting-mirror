/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class VotingCardSetDataValidator.
 */
@Component
public class VotingCardSetDataValidator {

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
	 * The Constant LEN_9.
	 */
	private static final int LEN_9 = 9;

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
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;
	/**
	 * The voting card set service.
	 */
	@Autowired
	private VotingCardSetService votingCardSetService;
	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate considering locks.
	 *
	 * @param createUpdateVotingCardSetRequest the create update voting card set request
	 * @param id                               the id
	 * @param errors                           the errors
	 */
	public void validateConsideringLocks(final CreateUpdateVotingCardSetRequest createUpdateVotingCardSetRequest, final String id,
			final Errors errors) {

		checkIfLocked(id, errors);
		validate(createUpdateVotingCardSetRequest, errors);
	}

	/**
	 * Validate.
	 *
	 * @param createUpdateVotingCardSetRequest the create update voting card set request
	 * @param errors                           the errors
	 */
	public void validate(final CreateUpdateVotingCardSetRequest createUpdateVotingCardSetRequest, final Errors errors) {

		final String mode = createUpdateVotingCardSetRequest.getMode();

		validateTitle(createUpdateVotingCardSetRequest.getTitle(), errors);

		validateAlias(createUpdateVotingCardSetRequest.getAlias(), mode, errors);

		validateDescription(createUpdateVotingCardSetRequest.getDescription(), mode, errors);

		validateRequestedVotingCardsNumber(createUpdateVotingCardSetRequest.getRequestedVotingCardsNumber(), errors);

		doBoundBallotBoxValidation(createUpdateVotingCardSetRequest.getElectionEventId(), createUpdateVotingCardSetRequest.getBoundBallotBoxId(),
				mode, errors);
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
			errors.rejectValue("title", "votingCardSet.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("title", "votingCardSet.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "votingCardSet.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "votingCardSet.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "votingCardSet.title.htmlTags");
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
				errors.rejectValue("alias", "votingCardSet.alias.null");
			}
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("alias", "votingCardSet.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "votingCardSet.alias.tooLong");
		}

		final String wihtoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "votingCardSet.alias.htmlTags");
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
				errors.rejectValue("description", "votingCardSet.description.null");
			}
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "votingCardSet.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "votingCardSet.description.htmlTags");
		}
	}

	/**
	 * Do bound ballot box validation.
	 *
	 * @param electionEventId  the election event id
	 * @param boundBallotBoxId the bound ballot box id
	 * @param mode             the mode
	 * @param errors           the errors
	 */
	private void doBoundBallotBoxValidation(final String electionEventId, final String boundBallotBoxId, final String mode, final Errors errors) {

		if (boundBallotBoxId == null) {
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(boundBallotBoxId)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("boundBallotBoxId", "votingCardSet.boundBallotBoxId.contains.illegal.character");
			return;
		}

		if (mode.equals(CREATE)) {
			LogUtil.error("Cannot bind ballot box on create of ballotBox");
			errors.rejectValue("ballotBoxId", "votingCardSet.bound.ballotBox.should.not.be.on.create");
		}

		validateBoundBallotBoxUpdate(mode, boundBallotBoxId, electionEventId, errors);

	}

	/**
	 * Validate bound ballot box update.
	 *
	 * @param mode             the mode
	 * @param boundBallotBoxId the bound ballot box id
	 * @param electionEventId  the election event id
	 * @param errors           the errors
	 */
	private void validateBoundBallotBoxUpdate(final String mode, final String boundBallotBoxId, final String electionEventId, final Errors errors) {

		if (mode.equals(UPDATE)) {

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(boundBallotBoxId);

			if (ballotBoxData == null) {
				LogUtil.error("Invalid ballot box id to bound: " + boundBallotBoxId);
				errors.rejectValue("ballotBoxId", "votingCardSet.bind.ballotBox.error.in.finding");
				return;
			}

			if (ballotBoxData.getErrors().isEmpty()) {
				final String returnedElectionEventId = ballotBoxData.getBallotBoxes().get(0).getElectionEvent().getId();
				checkElectionEventOfBoundObject(electionEventId, returnedElectionEventId, "ballotBox", errors);
				return;
			}

			LogUtil.error("Invalid ballot box id to bound: " + boundBallotBoxId);
			errors.rejectValue("ballotBoxId", "votingCardSet.bind.ballotBox.error.in.finding");

		}
	}

	/**
	 * Validate requested voting cards number.
	 *
	 * @param requestedVotingCardsNumber the requested voting cards number
	 * @param errors                     the errors
	 */
	private void validateRequestedVotingCardsNumber(final String requestedVotingCardsNumber, final Errors errors) {

		if (requestedVotingCardsNumber == null) {
			LogUtil.error("Requested voting cards number is null.");
			errors.rejectValue("requestedVotingCardsNumber", "votingCardSet.requestedVotingCardsNumber.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(requestedVotingCardsNumber)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("requestedVotingCardsNumber", "votingCardSet.requestedVotingCardsNumber.contains.illegal.character");
			return;
		}

		final String trimRequestedVotingCardsNumber = requestedVotingCardsNumber.trim();

		if (trimRequestedVotingCardsNumber.length() == 0) {
			LogUtil.error("Requested voting cards number field is empty.");
			errors.rejectValue("requestedVotingCardsNumber", "votingCardSet.requestedVotingCardsNumber.empty");
		} else if (integerValidator.validate(trimRequestedVotingCardsNumber) == null) {
			LogUtil.error("Requested voting cards number is not a number.");
			errors.rejectValue("requestedVotingCardsNumber", "votingCardSet.requestedVotingCardsNumber.notNumberOrNumberOutOfLimits");

		} else {
			if (trimRequestedVotingCardsNumber.length() > LEN_9) {
				LogUtil.error("Requested voting cards number is too big.");
				errors.rejectValue("requestedVotingCardsNumber", "votingCardSet.requestedVotingCardsNumber.tooBig");
			} else {
				final int num = Integer.parseInt(trimRequestedVotingCardsNumber);

				if (num <= 0) {
					LogUtil.error("Requested voting cards number is not positive.");
					errors.rejectValue("requestedVotingCardsNumber", "votingCardSet.requestedVotingCardsNumber.notPositive");
				}
			}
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
			errors.rejectValue(fieldName + "Id", "votingCardSet.bind." + fieldName + ".error.in.election.id");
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
			errors.rejectValue("id", "votingCardSet.id.contains.illegal.character");
			return;
		}

		final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(id);

		if (!votingCardSetData.getErrors().isEmpty()) {
			return;
		}

		final VotingCardSet votingCardSet = votingCardSetData.getVotingCardSets().get(0);

		if (votingCardSet.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("Cannot update because Voting Card Set is locked. ID: " + votingCardSet.getId());
			errors.rejectValue("id", "votingCardSet.cannot.update.locked");
		}
	}
}
