/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.securedatamanager.shared.domain.Language;

public class I18nConfiguration {

	private final List<Language> supportedLanguages = new ArrayList<>();
	private Language defaultLanguage;

	public void addLanguage(final Language language, final boolean isDefault) {
		if (!languageExists(language)) {
			supportedLanguages.add(language);
		}

		if (isDefault) {
			defaultLanguage = language;
		}
	}

	private boolean languageExists(final Language language) {
		return supportedLanguages.stream().anyMatch(l -> l.code().equals(language.code()));
	}

	@JsonProperty("default")
	public String getDefaultLanguage() {
		return defaultLanguage.code();
	}

	@JsonProperty("languages")
	public List<Language> getSupportedLanguages() {
		return supportedLanguages;
	}
}
