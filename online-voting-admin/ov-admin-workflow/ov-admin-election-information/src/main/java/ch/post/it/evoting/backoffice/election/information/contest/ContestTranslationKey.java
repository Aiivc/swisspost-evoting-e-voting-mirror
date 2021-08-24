/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest;

/**
 * The Enum ContestTranslationKey.
 */
public enum ContestTranslationKey {

	/**
	 * The title.
	 */
	TITLE("contest.title"),

	/**
	 * The description.
	 */
	DESCRIPTION("contest.description"),

	/**
	 * The referendum type a explanation text.
	 */
	EXPLANATION_TEXT("contest.explanation.text"),

	/**
	 * A contest extra data type value.
	 */
	EXTRA_DATA_TYPE_VALUE("contest.extra.data.type.value"),

	/**
	 * The referendum question title.
	 */
	QUESTION_TITLE("contest.question.title"),

	/**
	 * The referendum type a choice text.
	 */
	QUESTION_CHOICE_TEXT("contest.choice.text");

	/**
	 * The translation key.
	 */
	private final String translationKey;

	/**
	 * Instantiates a new contest translation key.
	 *
	 * @param translationKey the translation key
	 */
	ContestTranslationKey(final String translationKey) {
		this.translationKey = translationKey;
	}

	/**
	 * Gets the translation key.
	 *
	 * @return the translation key
	 */
	public String getTranslationKey() {
		return translationKey;
	}
}
