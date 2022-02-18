/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource.translation;

import java.util.Map;
import java.util.TreeMap;

/**
 * The Class ContestFieldTranslationExportResource.
 */
public class ContestFieldTranslationExportResource implements FieldTranslationExportResource {

	/**
	 * The contest attribute field keys and their translations
	 **/
	private final Map<String, String> attributeKeys = new TreeMap<>();
	/**
	 * The title.
	 */
	private String title;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The how to vote.
	 */
	private String howToVote;

	/**
	 * Gets the title.
	 *
	 * @return the title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title the title to set
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the description.
	 *
	 * @return the description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Sets the description.
	 *
	 * @param description the description to set
	 */
	public void setDescription(final String description) {
		this.description = description;
	}

	/**
	 * Gets the how to vote.
	 *
	 * @return the howToVote
	 */
	public String getHowToVote() {
		return howToVote;
	}

	/**
	 * Sets the how to vote.
	 *
	 * @param howToVote the howToVote to set
	 */
	public void setHowToVote(final String howToVote) {
		this.howToVote = howToVote;
	}

	public Map<String, String> getAttributeKeys() {
		return attributeKeys;
	}

}
