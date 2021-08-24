/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation;

/**
 * The Interface Translatable should be implemented from objects which have fields to translate.
 */
public interface Translatable {

	/**
	 * Gets the language tag.
	 *
	 * @return the language tag
	 */
	String getLanguageTag();

	/**
	 * Sets the language tag.
	 *
	 * @param languageTag the new language tag
	 */
	void setLanguageTag(final String languageTag);

}
