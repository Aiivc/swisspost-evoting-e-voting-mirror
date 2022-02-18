/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.List;

import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class AdministrationAuthorityDataValidator.
 */
@Service
public class AdministrationAuthorityDataValidator {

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
	 * The Constant EMPTY_STRING.
	 */
	private static final String EMPTY_STRING = "";
	/**
	 * The Constant HTML_TAGS_REGEX.
	 */
	private static final String HTML_TAGS_REGEX = "<[^>]*>";

	/**
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The administration authority service.
	 */
	@Autowired
	private AdministrationAuthorityService administrationAuthorityService;

	/**
	 * The administration authority bindings validator.
	 */
	@Autowired
	private AdministrationAuthorityBindingsValidator administrationAuthorityBindingsValidator;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate considering locks.
	 *
	 * @param createUpdateAdministrationAuthorityRequest the create update administration authority request
	 * @param id                                         the id
	 * @param errors                                     the errors
	 */
	public void validateConsideringLocks(final CreateUpdateAdministrationAuthorityRequest createUpdateAdministrationAuthorityRequest, final String id,
			final Errors errors) {

		checkIfLocked(id, errors);

		final List<String> boundBallotBoxIds = createUpdateAdministrationAuthorityRequest.getBoundElectionEventIds();
		administrationAuthorityBindingsValidator.validateThatBoundAdministrationAuthorityIdsContainLockedEntity(id, boundBallotBoxIds, errors);

		validate(createUpdateAdministrationAuthorityRequest, errors);
	}

	/**
	 * Validate.
	 *
	 * @param createUpdateAdministrationAuthorityRequest the create update administration authority request
	 * @param errors                                     the errors
	 */
	public void validate(final CreateUpdateAdministrationAuthorityRequest createUpdateAdministrationAuthorityRequest, final Errors errors) {

		validateTitle(createUpdateAdministrationAuthorityRequest.getTitle(), errors);

		validateAlias(createUpdateAdministrationAuthorityRequest.getAlias(), createUpdateAdministrationAuthorityRequest.getMode(), errors);

		validateDescription(createUpdateAdministrationAuthorityRequest.getDescription(), createUpdateAdministrationAuthorityRequest.getMode(),
				errors);

		validateMinimumThreshold(createUpdateAdministrationAuthorityRequest.getMinimumThreshold(),
				createUpdateAdministrationAuthorityRequest.getAdministrationBoardMembers(), errors);

		validateAdministrationBoardMembersList(createUpdateAdministrationAuthorityRequest.getAdministrationBoardMembers(), errors);

		doBoundElectionEventIdsValidation(createUpdateAdministrationAuthorityRequest.getBoundElectionEventIds(), errors);
	}

	/**
	 * Validate administration board members list.
	 *
	 * @param boardMembers the board members
	 * @param errors       the errors
	 */
	private void validateAdministrationBoardMembersList(final List<BoardMember> boardMembers, final Errors errors) {

		if (boardMembers == null || boardMembers.isEmpty()) {
			LogUtil.error("Empty administration board members list");
			errors.rejectValue("members", "administrationAuthority.board.members.list.empty");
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
			LogUtil.error("Administration board member name is empty");
			errors.rejectValue("memberName", "administrationAuthority.board.member.name.empty");
		} else if (memberName.length() > MEMBER_NAME_MAX_LENGTH) {
			LogUtil.error("Administration board member name is too long");
			errors.rejectValue("memberName", "administrationAuthority.board.member.name.tooLong");
		} else {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(memberName)) {
				LogUtil.error("Field contains line change.");
				errors.rejectValue("memberName", "administrationAuthority.memberName.contains.illegal.character");
				return;
			}

			final String wihtoutHtmlTags = memberName.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);

			if (wihtoutHtmlTags.length() != memberName.length()) {
				LogUtil.error("No html tags allowed: " + memberName);
				errors.rejectValue("memberName", "administrationAuthority.member.name.htmlTags");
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
			LogUtil.error("Administration board member order is empty");
			errors.rejectValue("order", "administrationAuthority.board.member.order.empty");
		} else if (boardMember.getOrder() > LEN_999999) {
			LogUtil.error("Administration board member order is too long");
			errors.rejectValue("order", "administrationAuthority.board.member.order.tooLong");
		}
	}

	/**
	 * Do bound election event ids validation.
	 *
	 * @param boundElectionEventIds the bound election event ids
	 * @param errors                the errors
	 */
	private void doBoundElectionEventIdsValidation(final List<String> boundElectionEventIds, final Errors errors) {

		for (final String boundElectionEventId : boundElectionEventIds) {
			final ElectionEventData electionEventData = electionEventService.getElectionEventById(boundElectionEventId);

			if (!electionEventData.getErrors().isEmpty()) {
				LogUtil.error("Error getting election event. Id: " + boundElectionEventId);
				errors.rejectValue("electionEventId", "administrationAuthority.bind.electionEvent.error.in.finding");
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

		final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService.getAdministrationAuthorityById(id);

		if (!administrationAuthorityData.getErrors().isEmpty()) {
			return;
		}

		final AdministrationAuthority administrationAuthority = administrationAuthorityData.getAdministrationAuthorities().get(0);

		if (administrationAuthority.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("Cannot update because administration authority is locked. ID: " + administrationAuthority.getId());
			errors.rejectValue("id", "administrationAuthority.cannot.update.locked");
		}
	}

	/**
	 * Validate title.
	 *
	 * @param title  the title
	 * @param errors the errors
	 */
	protected void validateTitle(final String title, final Errors errors) {

		if (title == null) {
			LogUtil.error("Title is null.");
			errors.rejectValue("title", "administrationAuthority.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("timeZone", "administrationAuthority.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "administrationAuthority.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "administrationAuthority.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "administrationAuthority.title.htmlTags");
		}
	}

	/**
	 * Validate alias.
	 *
	 * @param alias  the alias
	 * @param mode   the mode
	 * @param errors the errors
	 */
	protected void validateAlias(final String alias, final String mode, final Errors errors) {

		if (alias == null) {
			if (mode.equals(UPDATE)) {
				LogUtil.error("Alias is null.");
				errors.rejectValue("alias", "administrationAuthority.alias.null");
			}
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("alias", "administrationAuthority.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "administrationAuthority.alias.tooLong");
		}

		final String wihtoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "administrationAuthority.alias.htmlTags");
		}
	}

	/**
	 * Validate description.
	 *
	 * @param description the description
	 * @param mode        the mode
	 * @param errors      the errors
	 */
	protected void validateDescription(final String description, final String mode, final Errors errors) {

		if (description == null) {
			if (mode.equals(UPDATE)) {
				LogUtil.error("Description is null.");
				errors.rejectValue("description", "administrationAuthority.description.null");
			}
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "administrationAuthority.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "administrationAuthority.description.htmlTags");
		}
	}

	/**
	 * Validate minimum threshold.
	 *
	 * @param minimumThreshold the minimum threshold
	 * @param boardMembers     the board members
	 * @param errors           the errors
	 */
	protected void validateMinimumThreshold(final String minimumThreshold, final List<BoardMember> boardMembers, final Errors errors) {

		if (minimumThreshold == null) {
			LogUtil.error("Administration Authority minimum threshold is null.");
			errors.rejectValue("threshold", "administrationAuthority.threshold.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(minimumThreshold)) {
			LogUtil.error("Field contains line change.");
			errors.rejectValue("minimumThreshold", "administrationAuthority.minimumThreshold.contains.illegal.character");
			return;
		}

		if (!checkAndExtractThresholdNumber(minimumThreshold, errors)) {
			return;
		}

		final int minimumThresholdNumber = Integer.parseInt(minimumThreshold);

		if (minimumThresholdNumber < ONE) {
			LogUtil.error("Administration Authority minimum threshold is less than 1.");
			errors.rejectValue("threshold", "administrationAuthority.threshold.less.than.one");
		} else if (minimumThresholdNumber > THRESHOLD_MAX_NUMBER) {
			LogUtil.error("Administration Authority minimum threshold is too big.");
			errors.rejectValue("threshold", "administrationAuthority.threshold.tooBig");
		} else if (minimumThresholdNumber > boardMembers.size()) {
			LogUtil.error("Administration Authority minimum threshold is more than members.");
			errors.rejectValue("threshold", "administrationAuthority.threshold.more.than.members");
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
			LogUtil.error("Administration Authority minimum threshold field is empty.");
			errors.rejectValue("threshold", "administrationAuthority.threshold.empty");
			isNumberOk = false;
		} else if (integerValidator.validate(minimumThreshold) == null) {
			LogUtil.error("Administration Authority minimum threshold is not a number.");
			errors.rejectValue("threshold", "administrationAuthority.threshold.notNumberOrNumberOutOfLimits");
			isNumberOk = false;
		}

		return isNumberOk;
	}
}
