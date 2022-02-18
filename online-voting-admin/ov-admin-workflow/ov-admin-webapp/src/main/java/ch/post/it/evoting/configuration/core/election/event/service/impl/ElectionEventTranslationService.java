/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.configuration.core.commons.locale.rest.resource.ContentLocaleSettingsResource;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Interface ElectionEventTranslationService.
 */
@Service
public class ElectionEventTranslationService {

	/**
	 * The Constant ELECTION_EVENT.
	 */
	private static final String ELECTION_EVENT = "ElectionEvent";
	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * Gets the supported locales.
	 *
	 * @param electionEventId the election event id
	 * @return the supported locales
	 */
	public ContentLocaleSettingsResource getContentLocaleSettings(final String electionEventId) {

		final ContentLocaleSettingsResource contentLocaleSettingsResource = new ContentLocaleSettingsResource();

		final ElectionEventSettings electionEventSettings = validateAndGetElectionEventSettings(electionEventId, contentLocaleSettingsResource);

		if (electionEventSettings == null) {
			return contentLocaleSettingsResource;
		}

		contentLocaleSettingsResource.setResourceType(ELECTION_EVENT);

		final String[] localeTags = electionEventSettings.getSupportedTranslationLocales().split(",");

		contentLocaleSettingsResource.setDefaultContentLocale(localeService.getCurrentTranslationLocale().toLanguageTag());

		final Locale currentLocale = localeService.getCurrentTranslationLocale();
		contentLocaleSettingsResource.getSupportedContentLocales().add(currentLocale.toLanguageTag());

		for (final String localeTag : localeTags) {

			if (localeTag.equals(currentLocale.toLanguageTag())) {
				continue;
			}

			if (contentLocaleSettingsResource.getSupportedContentLocales().contains(localeTag)) {
				continue;
			}

			contentLocaleSettingsResource.getSupportedContentLocales().add(localeTag);
		}

		return contentLocaleSettingsResource;
	}

	/**
	 * Gets the contest translation locales.
	 *
	 * @param electionEventId the election event id
	 * @return the contest translation locales
	 */
	public List<Locale> getTranslationLocales(final String electionEventId) {

		final ElectionEventSettings electionEventSettings = getElectionEventSettings(electionEventId);
		final List<Locale> locales = new ArrayList<Locale>();
		final String[] localeTags;

		if (electionEventSettings != null) {
			localeTags = electionEventSettings.getSupportedTranslationLocales().split(",");

			for (final String localeTag : localeTags) {
				final Locale locale = Locale.forLanguageTag(localeTag);
				locales.add(locale);
			}
		}

		return locales;
	}

	/**
	 * Validate and get election event settings.
	 *
	 * @param electionEventId               the election event id
	 * @param contentLocaleSettingsResource the content locale settings resource
	 * @return the election event settings
	 */
	private ElectionEventSettings validateAndGetElectionEventSettings(final String electionEventId,
			final ContentLocaleSettingsResource contentLocaleSettingsResource) {

		final ElectionEventSettings electionEventSettings = getElectionEventSettings(electionEventId);

		if (electionEventSettings == null) {
			contentLocaleSettingsResource.getErrors().add(ResponseError.createError("N/A", "N/A", "N/A"));
			return null;
		}

		if (electionEventSettings.getSupportedTranslationLocales() == null) {
			LogUtil.error("Error finding election event content locales");
			contentLocaleSettingsResource.getErrors().add(ResponseError.createError("ElectionEvent", "locale", "not.content.locales.found"));
			return null;
		}

		return electionEventSettings;
	}

	/**
	 * Gets the election event settings.
	 *
	 * @param electionEventId the election event id
	 * @return the election event settings
	 */
	private ElectionEventSettings getElectionEventSettings(final String electionEventId) {

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			return null;
		}

		return electionEventData.getElectionEvents().get(0).getElectionEventSettings();
	}
}
