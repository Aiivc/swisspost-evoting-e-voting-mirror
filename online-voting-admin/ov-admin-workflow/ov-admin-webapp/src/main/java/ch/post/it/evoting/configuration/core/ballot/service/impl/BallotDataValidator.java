/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotDataValidator.
 */
@Component
public class BallotDataValidator {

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
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;
	/**
	 * The contest service.
	 */
	@Autowired
	private ContestService contestService;
	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;
	/**
	 * The ballot bindings validator.
	 */
	@Autowired
	private BallotBindingsValidator ballotBindingsValidator;
	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate considering locks.
	 *
	 * @param createUpdateBallotRequest the create update ballot request
	 * @param id                        the id
	 * @param errors                    the errors
	 */
	public void validateConsideringLocks(final CreateUpdateBallotRequest createUpdateBallotRequest, final String id, final Errors errors) {

		checkIfLocked(id, errors);

		final List<String> boundBallotBoxIds = createUpdateBallotRequest.getBoundBallotBoxIds();
		ballotBindingsValidator.validateThatBoundBallotBoxIdsContainLockedEntity(id, boundBallotBoxIds, errors);

		validate(createUpdateBallotRequest, errors);
	}

	/**
	 * Validate.
	 *
	 * @param createUpdateBallotRequest the create update ballot request
	 * @param errors                    the errors
	 */
	public void validate(final CreateUpdateBallotRequest createUpdateBallotRequest, final Errors errors) {

		validateTitle(createUpdateBallotRequest.getTitle(), errors);

		validateAlias(createUpdateBallotRequest.getAlias(), createUpdateBallotRequest.getMode(), errors);

		validateDescription(createUpdateBallotRequest.getDescription(), createUpdateBallotRequest.getMode(), errors);

		doBoundContestIdsValidation(createUpdateBallotRequest.getElectionEventId(), createUpdateBallotRequest.getBoundContestIds(), errors);

		doBoundBallotBoxIdsValidation(createUpdateBallotRequest.getElectionEventId(), createUpdateBallotRequest.getBoundBallotBoxIds(), errors);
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
			errors.rejectValue("title", "ballot.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("title", "ballot.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "ballot.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "ballot.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "ballot.title.htmlTags");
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
				errors.rejectValue("alias", "ballot.alias.null");
			}
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("alias", "ballot.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "ballot.alias.tooLong");
		}

		final String wihtoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "ballot.alias.htmlTags");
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
				errors.rejectValue("description", "ballot.description.null");
			}
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "ballot.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "ballot.description.htmlTags");
		}
	}

	/**
	 * Do bound contest ids validation.
	 *
	 * @param electionEventId the election event id
	 * @param boundContestIds the bound contest ids
	 * @param errors          the errors
	 */
	private void doBoundContestIdsValidation(final String electionEventId, final List<String> boundContestIds, final Errors errors) {

		for (final String boundContestId : boundContestIds) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(boundContestId)) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("id", "contest.id.contains.illegal.character");
				return;
			}

			final ContestData contestData = contestService.getContestById(boundContestId);

			if (contestData.getErrors().isEmpty()) {

				final Contest contest = contestData.getContests().get(0);
				if (!electionEventId.equals(contest.getElectionEvent().getId())) {
					LogUtil.error("Error getting contest. Id: " + boundContestId);
					errors.rejectValue("id", "ballot.bind.contest.error.in.election.id");
					break;
				}
			} else {
				LogUtil.error("Error getting contest. Id: " + boundContestId);
				errors.rejectValue("id", "ballot.bind.contest.error.in.finding");
				break;
			}
		}
	}

	/**
	 * Do bound ballot box ids validation.
	 *
	 * @param electionEventId   the election event id
	 * @param boundBallotBoxIds the bound ballot box ids
	 * @param errors            the errors
	 */
	private void doBoundBallotBoxIdsValidation(final String electionEventId, final List<String> boundBallotBoxIds, final Errors errors) {

		for (final String boundBallotBoxId : boundBallotBoxIds) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(boundBallotBoxId)) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("id", "ballotBox.id.contains.illegal.character");
				return;
			}

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(boundBallotBoxId);

			if (ballotBoxData.getErrors().isEmpty()) {

				final BallotBox ballotBox = ballotBoxData.getBallotBoxes().get(0);
				if (!electionEventId.equals(ballotBox.getElectionEvent().getId())) {
					LogUtil.error("Error getting ballot box. Id: " + boundBallotBoxId);
					errors.rejectValue("id", "ballot.bind.ballotbox.error.in.election.id");
					break;
				}
			} else {
				LogUtil.error("Error getting ballot box. Id: " + boundBallotBoxId);
				errors.rejectValue("id", "ballot.bind.ballotbox.error.in.finding");
				break;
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
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("id", "ballot.id.contains.illegal.character");
			return;
		}

		final BallotData ballotData = ballotService.getBallotById(id);

		if (!ballotData.getErrors().isEmpty()) {
			return;
		}

		final Ballot ballot = ballotData.getBallots().get(0);

		if (ballot.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("Cannot update because ballot is locked. ID: " + ballot.getId());
			errors.rejectValue("id", "ballot.cannot.update.locked");
		}
	}
}
