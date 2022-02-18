/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * The Class ProfileValidator.
 */
@Component
public class ProfileValidator {

	private static final String PW_EQUAL_CONSECUTIVE_CHARACTERS_REGEX = "(.)\\1";

	private static final String PW_ONE_LETTER_MINIMUM_REGEX = "(?i)[a-z]+";

	private static final String PW_ONE_DIGIT_MINIMUM_REGEX = "\\d+";

	private static final String PW_ONE_SPECIAL_CHARACTER_MINIMUM_REGEX = "[\\p{Punct}]+";

	/**
	 * The minimum password length.
	 */
	private static final int MINIMUM_PASSWORD_LENGTH = 10;

	/**
	 * The maximum password length.
	 */
	private static final int MAXIMUM_PASSWORD_LENGTH = 128;

	/**
	 * The user service.
	 */
	@Autowired
	private UserService userService;

	/**
	 * The pkbdf proxy.
	 */
	@Autowired
	private PKBDFProxy pkbdfProxy;

	/**
	 * Validate Update Profile Request.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param errors               the errors
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	public void validate(final UpdateProfileRequest updateProfileRequest, final Errors errors)
			throws NoSuchAlgorithmException, GeneralCryptoLibException {

		final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			return;
		}

		validateFieldsExistance(updateProfileRequest, errors);

		if (errors.hasErrors()) {
			return;
		}

		final User user = userService.findByUsername(authentication.getName());

		validateCurrentPassword(user, updateProfileRequest.getCurrentPassword(), errors);

		validateNewPassword(updateProfileRequest.getCurrentPassword(), updateProfileRequest.getNewPassword(),
				updateProfileRequest.getConfirmNewPassword(), errors);

	}

	/**
	 * Validate fields existance.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param errors               the errors
	 */
	private void validateFieldsExistance(final UpdateProfileRequest updateProfileRequest, final Errors errors) {

		if (updateProfileRequest.getCurrentPassword() == null || updateProfileRequest.getCurrentPassword().isEmpty()) {
			LogUtil.error("Current password is null or empty");
			errors.rejectValue("currentPassword", "user.current.password.null.or.empty");
		}

		if (updateProfileRequest.getNewPassword() == null || updateProfileRequest.getNewPassword().isEmpty()) {
			LogUtil.error("New password is null or empty");
			errors.rejectValue("newPassword", "user.new.password.null.or.empty");
		}

		if (updateProfileRequest.getConfirmNewPassword() == null || updateProfileRequest.getConfirmNewPassword().isEmpty()) {
			LogUtil.error("New confirm new password is null or empty");
			errors.rejectValue("confirmNewPassword", "user.confirm.new.password.null.or.empty");
		}
	}

	/**
	 * Validate current password.
	 *
	 * @param user            the user
	 * @param currentPassword the current password
	 * @param errors          the errors
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	private void validateCurrentPassword(final User user, final String currentPassword, final Errors errors)
			throws NoSuchAlgorithmException, GeneralCryptoLibException {

		final byte[] passInMd5 = MessageDigest.getInstance("MD5").digest(currentPassword.getBytes(StandardCharsets.UTF_8));
		final String passInHex = Hex.encodeHexString(passInMd5);
		final String derivedPassword = pkbdfProxy.createPBKDF(passInHex, user.getSalt());

		if (!user.getPassword().equals(derivedPassword)) {
			LogUtil.error("Invalid password");
			errors.rejectValue("currentPassword", "user.currentPassword.invalid");
		}
	}

	/**
	 * Validate new password.
	 *
	 * @param newPassword        the new password
	 * @param confirmNewPassword the confirm new password
	 * @param errors             the errors
	 */
	private void validateNewPassword(final String currentPassword, final String newPassword, final String confirmNewPassword, final Errors errors) {

		if (currentPassword.equals(newPassword)) {
			LogUtil.error("New password must be different from the current one");
			errors.rejectValue("newPassword", "user.new.password.equals.current");
			return;
		}

		if (!newPassword.equals(confirmNewPassword)) {
			LogUtil.error("New password doesn't match with the repeated password");
			errors.rejectValue("newPassword", "user.confirm.new.password.not.match.repeated");
			return;
		}

		if (newPassword.length() < MINIMUM_PASSWORD_LENGTH) {
			LogUtil.error("New password is shorter than " + MINIMUM_PASSWORD_LENGTH + " characters");
			errors.rejectValue("newPassword", "user.new.password.requirements.not.satisfied");
			return;
		}

		if (newPassword.length() > MAXIMUM_PASSWORD_LENGTH) {
			LogUtil.error("New password is longer than " + MAXIMUM_PASSWORD_LENGTH + " characters");
			errors.rejectValue("newPassword", "user.new.password.requirements.not.satisfied");
			return;
		}

		if (containsPattern(newPassword, PW_EQUAL_CONSECUTIVE_CHARACTERS_REGEX)) {
			LogUtil.error("New password cannot contain more two consecutive equal characters");
			errors.rejectValue("newPassword", "user.new.password.requirements.not.satisfied");
			return;
		}

		if (!containsPattern(newPassword, PW_ONE_LETTER_MINIMUM_REGEX)) {
			LogUtil.error("New password must have at least one letter");
			errors.rejectValue("newPassword", "user.new.password.requirements.not.satisfied");
			return;
		}

		if (!containsPattern(newPassword, PW_ONE_DIGIT_MINIMUM_REGEX)) {
			LogUtil.error("New password must have at least one digit");
			errors.rejectValue("newPassword", "user.new.password.requirements.not.satisfied");
			return;
		}

		if (!containsPattern(newPassword, PW_ONE_SPECIAL_CHARACTER_MINIMUM_REGEX)) {
			LogUtil.error("New password must have at least one special character");
			errors.rejectValue("newPassword", "user.new.password.requirements.not.satisfied");
			return;
		}
	}

	private boolean containsPattern(final String text, final String regex) {
		final Pattern pattern = Pattern.compile(regex);
		final Matcher matcher = pattern.matcher(text);
		return matcher.find();
	}

}
