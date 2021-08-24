/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * The Class FieldStrictnessValidator.
 */
@Component
public class FieldStrictnessValidator {

	/**
	 * The Constant USERNAME_PATTERN.
	 */
	private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_-]{1,50}$";

	/**
	 * The Constant LINE_CHANGE_REGEX.
	 */
	private static final String LINE_CHANGE_REGEX = "(?<!\\\\)(\\\\\\\\)+?[rn]";

	/**
	 * Field contains illegal character.
	 *
	 * @param field the field
	 * @return true, if successful
	 */
	public boolean fieldContainsIllegalCharacter(final String field) {

		boolean contains = false;

		if (field == null || field.isEmpty()) {
			contains = false;
		} else {
			if (field.contains("\n")) {

				Pattern patternB = Pattern.compile(LINE_CHANGE_REGEX);
				Matcher matcherB = patternB.matcher(field);

				if (!matcherB.find()) {
					contains = true;
				}
			}
		}
		return contains;
	}

	/**
	 * User name has not correct characters.
	 *
	 * @param username the username
	 * @return true, if successful
	 */
	public boolean userNameHasNotCorrectCharacters(final String username) {
		Pattern pattern = Pattern.compile(USERNAME_PATTERN);
		Matcher matcher = pattern.matcher(username);
		return !matcher.matches();
	}
}
