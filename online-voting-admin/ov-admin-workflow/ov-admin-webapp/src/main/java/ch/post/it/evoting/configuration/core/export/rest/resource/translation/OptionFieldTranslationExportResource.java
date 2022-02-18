/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource.translation;

/**
 * The Class OptionFieldTranslationExportResource.
 */
public class OptionFieldTranslationExportResource implements FieldTranslationExportResource {
	/**
	 * The text.
	 */
	private String text;

	/**
	 * Gets the text.
	 *
	 * @return Returns the text.
	 */
	public String getText() {
		return text;
	}

	/**
	 * Sets the text.
	 *
	 * @param text The text to set.
	 */
	public void setText(final String text) {
		this.text = text;
	}
}
