/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.locale.rest.controller;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.locale.rest.resource.ContentLocaleSettingsResource;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class LocaleController.
 */
@Controller
@Api(value = "/locale")
public class LocaleController {

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * Gets the general settings.
	 *
	 * @return the general settings
	 */
	@ApiOperation(value = "Get the locale setting for translations of content", response = ContentLocaleSettingsResource.class)
	@RequestMapping(value = "/api/content/translations/locale/settings", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ContentLocaleSettingsResource> getGeneralSettings() {

		final HttpStatus httpStatus = HttpStatus.OK;

		final ContentLocaleSettingsResource contentLocaleGeneralSettingsResource = new ContentLocaleSettingsResource();

		contentLocaleGeneralSettingsResource.setDefaultContentLocale(localeService.getCurrentTranslationLocale().toLanguageTag());

		for (final Locale tranlastionLocales : localeService.getDefaultTranslationLocales()) {
			contentLocaleGeneralSettingsResource.getSupportedContentLocales().add(tranlastionLocales.toLanguageTag());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the locale setting for translations of content");

		return new ResponseEntity<ContentLocaleSettingsResource>(contentLocaleGeneralSettingsResource, httpStatus);
	}
}
