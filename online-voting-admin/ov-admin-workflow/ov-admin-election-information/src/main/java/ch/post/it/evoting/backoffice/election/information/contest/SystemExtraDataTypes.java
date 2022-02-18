/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest;

public enum SystemExtraDataTypes {

	BLANK("text"),
	NONE;

	private String[] translationKeys;

	SystemExtraDataTypes(final String... translationKeys) {
		this.translationKeys = translationKeys;
	}

	public String[] getTranslationKeys() {
		return translationKeys;
	}

	public void setTranslationKeys(final String[] translationKeys) {
		this.translationKeys = translationKeys;
	}

}
