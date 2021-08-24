/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class TranslationImport.
 */
public class TranslationImport {

	/**
	 * The entity id.
	 */
	private String entityId;

	/**
	 * The locale.
	 */
	private String locale;

	/**
	 * The texts.
	 */
	private TranslationTextImport texts;

	/**
	 * Gets the locale.
	 *
	 * @return Returns the locale.
	 */
	public String getLocale() {
		return locale;
	}

	/**
	 * Sets the locale.
	 *
	 * @param locale The locale to set.
	 */
	public void setLocale(final String locale) {
		this.locale = locale;
	}

	/**
	 * Gets the entity id.
	 *
	 * @return Returns the entityId.
	 */
	public String getEntityId() {
		return entityId;
	}

	/**
	 * Sets the entity id.
	 *
	 * @param entityId The entityId to set.
	 */
	public void setEntityId(final String entityId) {
		this.entityId = entityId;
	}

	public TranslationTextImport getTexts() {
		return texts;
	}

	public void setTexts(TranslationTextImport texts) {
		this.texts = texts;
	}

}
