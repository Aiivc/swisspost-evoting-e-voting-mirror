/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.List;

import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class ElectoralAuthorityDataValidator.
 */
@Component
public class ElectoralAuthorityDataValidator {

	/**
	 * The Constant MEMBER_NAME_MAX_LENGTH.
	 */
	private static final int MEMBER_NAME_MAX_LENGTH = 100;
	/**
	 * The Constant LEN_999999.
	 */
	private static final int LEN_999999 = 999999;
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
	 * The Constant ONE.
	 */
	private static final int ONE = 1;
	/**
	 * The Constant THRESHOLD_MAX_NUMBER.
	 */
	private static final int THRESHOLD_MAX_NUMBER = 99;
	/**
	 * The Constant UPDATE.
	 */
	private static final String UPDATE = "update";
	/**
	 * The Constant HTML_TAGS_REGEX.
	 */
	private static final String HTML_TAGS_REGEX = "<[^>]*>";
	/**
	 * The Constant EMPTY_STRING.
	 */
	private static final String EMPTY_STRING = "";
	/**
	 * Property that defines if the locks of the related entities can be ignored
	 */
	private static final String IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY = "locked.ignore.strategy";
	private static final Boolean lockedIgnoreStrategy = Boolean.valueOf(PropertiesLoader.getProperty(IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY));
	/**
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The electoral authority service.
	 */
	@Autowired
	private ElectoralAuthorityService electoralAuthorityService;
	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;
	/**
	 * The electoral authority bindings validator.
	 */
	@Autowired
	private ElectoralAuthorityBindingsValidator electoralAuthorityBindingsValidator;

	/**
	 * Validate considering locks.
	 *
	 * @param createUpdateElectoralAuthorityRequest the create update electoral authority request
	 * @param id                                    the id
	 * @param errors                                the errors
	 */
	public void validateConsideringLocks(final CreateUpdateElectoralAuthorityRequest createUpdateElectoralAuthorityRequest, final String id,
			final Errors errors) {

		checkIfLocked(id, errors);

		if (!lockedIgnoreStrategy) {
			final List<String> boundBallotBoxIds = createUpdateElectoralAuthorityRequest.getBoundBallotBoxIds();
			electoralAuthorityBindingsValidator.validateThatBoundElectoralAuthorityIdsContainLockedEntity(id, boundBallotBoxIds, errors);
		}
		validate(createUpdateElectoralAuthorityRequest, errors);
	}

	/**
	 * Validate.
	 *
	 * @param createUpdateElectoralAuthorityRequest the create update electoral authority request
	 * @param errors                                the errors
	 */
	public void validate(final CreateUpdateElectoralAuthorityRequest createUpdateElectoralAuthorityRequest, final Errors errors) {

		validateTitle(createUpdateElectoralAuthorityRequest.getTitle(), errors);

		validateAlias(createUpdateElectoralAuthorityRequest.getAlias(), createUpdateElectoralAuthorityRequest.getMode(), errors);

		validateDescription(createUpdateElectoralAuthorityRequest.getDescription(), createUpdateElectoralAuthorityRequest.getMode(), errors);

		validateMinimumThreshold(createUpdateElectoralAuthorityRequest.getMinimumThreshold(),
				createUpdateElectoralAuthorityRequest.getElectoralBoardMembers(), errors);

		validateElectoralBoardMembersList(createUpdateElectoralAuthorityRequest.getElectoralBoardMembers(), errors);

		doBoundBallotBoxIdsValidation(createUpdateElectoralAuthorityRequest.getElectionEventId(),
				createUpdateElectoralAuthorityRequest.getBoundBallotBoxIds(), errors);
	}

	/**
	 * Validate electoral board members list.
	 *
	 * @param boardMembers the board members
	 * @param errors       the errors
	 */
	private void validateElectoralBoardMembersList(final List<BoardMember> boardMembers, final Errors errors) {

		if (boardMembers == null || boardMembers.isEmpty()) {
			LogUtil.error("Empty electoral board members list");
			errors.rejectValue("members", "electoralAuthority.board.members.list.empty");
		} else {
			for (final BoardMember boardMember : boardMembers) {
				validateBoardMemberName(boardMember, errors);
				validateBoardMemberOrder(boardMember, errors);
			}
		}
	}

	/**
	 * Validate board member name.
	 *
	 * @param boardMember the board member
	 * @param errors      the errors
	 */
	private void validateBoardMemberName(final BoardMember boardMember, final Errors errors) {

		final String memberName = boardMember.getMemberName();

		if (memberName == null || memberName.trim().length() < 1) {
			LogUtil.error("Electoral board member name is empty");
			errors.rejectValue("memberName", "electoralAuthority.board.member.name.empty");
		} else if (memberName.length() > MEMBER_NAME_MAX_LENGTH) {
			LogUtil.error("Electoral board member name is too long");
			errors.rejectValue("memberName", "electoralAuthority.board.member.name.tooLong");
		} else {
			final String wihtoutHtmlTags = memberName.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);

			if (wihtoutHtmlTags.length() != memberName.length()) {
				LogUtil.error("No html tags allowed: " + memberName);
				errors.rejectValue("memberName", "electoralAuthority.member.name.htmlTags");
			}
		}
	}

	/**
	 * Validate board member order.
	 *
	 * @param boardMember the board member
	 * @param errors      the errors
	 */
	private void validateBoardMemberOrder(final BoardMember boardMember, final Errors errors) {

		if (boardMember.getOrder() == null) {
			LogUtil.error("Electoral board member order is empty");
			errors.rejectValue("order", "electoralAuthority.board.member.order.empty");
		} else if (boardMember.getOrder() > LEN_999999) {
			LogUtil.error("Electoral board member order is too long");
			errors.rejectValue("order", "electoralAuthority.board.member.order.tooLong");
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
			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(boundBallotBoxId);

			if (ballotBoxData.getErrors().isEmpty()) {

				final BallotBox ballotBox = ballotBoxData.getBallotBoxes().get(0);
				if (!electionEventId.equals(ballotBox.getElectionEvent().getId())) {
					LogUtil.error("Error getting ballot box. Id: " + boundBallotBoxId);
					errors.rejectValue("ballotBoxId", "electoralAuthority.bind.ballotBox.error.in.election.id");
					break;
				}
			} else {
				LogUtil.error("Error getting ballot box. Id: " + boundBallotBoxId);
				errors.rejectValue("ballotBoxId", "electoralAuthority.bind.ballotBox.error.in.finding");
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

		final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(id);

		if (!electoralAuthorityData.getErrors().isEmpty()) {
			return;
		}

		final ElectoralAuthority electoralAuthority = electoralAuthorityData.getElectoralAuthorities().get(0);

		if (electoralAuthority.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("Cannot update because electoral authority is locked. ID: " + electoralAuthority.getId());
			errors.rejectValue("id", "electoralAuthority.cannot.update.locked");
		}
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
			errors.rejectValue("title", "electoralAuthority.title.null");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "electoralAuthority.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "electoralAuthority.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "electoralAuthority.title.htmlTags");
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
				errors.rejectValue("alias", "electoralAuthority.alias.null");
			}
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "electoralAuthority.alias.tooLong");
		}

		final String wihtoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "electoralAuthority.alias.htmlTags");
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
				errors.rejectValue("description", "electoralAuthority.description.null");
			}
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "electoralAuthority.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "electoralAuthority.description.htmlTags");
		}
	}

	/**
	 * Validate minimum threshold.
	 *
	 * @param minimumThreshold the minimum threshold
	 * @param boardMembers     the board members
	 * @param errors           the errors
	 */
	private void validateMinimumThreshold(final String minimumThreshold, final List<BoardMember> boardMembers, final Errors errors) {

		if (minimumThreshold == null) {
			LogUtil.error("Electoral Authority minimum threshold is null.");
			errors.rejectValue("threshold", "electoralAuthority.threshold.null");
			return;
		}

		if (!checkAndExtractThresholdNumber(minimumThreshold, errors)) {
			return;
		}

		final int minimumThresholdNumber = Integer.parseInt(minimumThreshold);

		if (minimumThresholdNumber < ONE) {
			LogUtil.error("Electoral Authority minimum threshold is less than 1.");
			errors.rejectValue("threshold", "electoralAuthority.threshold.less.than.one");
		} else if (minimumThresholdNumber > THRESHOLD_MAX_NUMBER) {
			LogUtil.error("Electoral Authority minimum threshold is too big.");
			errors.rejectValue("threshold", "electoralAuthority.threshold.tooBig");
		} else if (minimumThresholdNumber > boardMembers.size()) {
			LogUtil.error("Electoral Authority minimum threshold is more than members.");
			errors.rejectValue("threshold", "electoralAuthority.threshold.more.than.members");
		}
	}

	/**
	 * Check and extract threshold number.
	 *
	 * @param minimumThreshold the minimum threshold
	 * @param errors           the errors
	 * @return true, if successful
	 */
	private boolean checkAndExtractThresholdNumber(final String minimumThreshold, final Errors errors) {

		boolean isNumberOk = true;

		if (minimumThreshold.length() == 0) {
			LogUtil.error("Electoral Authority minimum threshold field is empty.");
			errors.rejectValue("threshold", "electoralAuthority.threshold.empty");
			isNumberOk = false;
		} else if (integerValidator.validate(minimumThreshold) == null) {
			LogUtil.error("Electoral Authority minimum threshold is not a number.");
			errors.rejectValue("threshold", "electoralAuthority.threshold.notNumberOrNumberOutOfLimits");
			isNumberOk = false;
		}

		return isNumberOk;
	}
}
