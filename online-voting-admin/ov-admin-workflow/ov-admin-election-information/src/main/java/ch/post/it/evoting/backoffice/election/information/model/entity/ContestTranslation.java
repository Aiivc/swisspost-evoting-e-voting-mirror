/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

/**
 * The Class ContestTranslation.
 */
@Entity
@Table(name = "ovc_contest_translation")
public class ContestTranslation implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 6759475634258375729L;

	/**
	 * The Constant LEN_20.
	 */
	private static final int LEN_20 = 20;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_100.
	 */
	private static final int LEN_100 = 100;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The object id.
	 */
	@Column(name = "object_id", nullable = false, length = LEN_32)
	private String objectId;

	/**
	 * The translation key.
	 */
	@Column(name = "translation_key", nullable = false, length = LEN_100)
	private String translationKey;

	/**
	 * The translation value.
	 */
	@Lob
	@Column(name = "translation_value", columnDefinition = "CLOB NOT NULL")
	private String translationValue;

	/**
	 * The locale tag.
	 */
	@Column(name = "locale_tag", nullable = false, length = LEN_20)
	private String localeTag;

	/**
	 * Gets the id.
	 *
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id the id to set
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the object id.
	 *
	 * @return the objectId
	 */
	public String getObjectId() {
		return objectId;
	}

	/**
	 * Sets the object id.
	 *
	 * @param objectId the objectId to set
	 */
	public void setObjectId(final String objectId) {
		this.objectId = objectId;
	}

	/**
	 * Gets the translation key.
	 *
	 * @return the translationKey
	 */
	public String getTranslationKey() {
		return translationKey;
	}

	/**
	 * Sets the translation key.
	 *
	 * @param translationKey the translationKey to set
	 */
	public void setTranslationKey(final String translationKey) {
		this.translationKey = translationKey;
	}

	/**
	 * Gets the translation value.
	 *
	 * @return the translationValue
	 */
	public String getTranslationValue() {
		return translationValue;
	}

	/**
	 * Sets the translation value.
	 *
	 * @param translationValue the translationValue to set
	 */
	public void setTranslationValue(final String translationValue) {
		this.translationValue = translationValue;
	}

	/**
	 * Gets the locale tag.
	 *
	 * @return the localeTag
	 */
	public String getLocaleTag() {
		return localeTag;
	}

	/**
	 * Sets the locale tag.
	 *
	 * @param localeTag the localeTag to set
	 */
	public void setLocaleTag(final String localeTag) {
		this.localeTag = localeTag;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final ContestTranslation other = (ContestTranslation) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
