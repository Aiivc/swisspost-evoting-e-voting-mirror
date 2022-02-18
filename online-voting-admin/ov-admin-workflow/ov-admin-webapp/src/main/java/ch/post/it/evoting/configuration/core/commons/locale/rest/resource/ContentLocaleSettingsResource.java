/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.locale.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class ContentLocaleGeneralSettingsResource.
 */
public class ContentLocaleSettingsResource {

	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The default content locale.
	 */
	private String defaultContentLocale;

	/**
	 * The supported locales.
	 */
	private List<String> supportedContentLocales = new ArrayList<String>();

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the default content locale.
	 *
	 * @return Returns the defaultContentLocale.
	 */
	public String getDefaultContentLocale() {
		return defaultContentLocale;
	}

	/**
	 * Sets the default content locale.
	 *
	 * @param defaultContentLocale The defaultContentLocale to set.
	 */
	public void setDefaultContentLocale(final String defaultContentLocale) {
		this.defaultContentLocale = defaultContentLocale;
	}

	/**
	 * Gets the supported content locales.
	 *
	 * @return Returns the supportedContentLocales.
	 */
	public List<String> getSupportedContentLocales() {
		return supportedContentLocales;
	}

	/**
	 * Sets the supported content locales.
	 *
	 * @param supportedContentLocales The supportedContentLocales to set.
	 */
	public void setSupportedContentLocales(final List<String> supportedContentLocales) {
		this.supportedContentLocales = supportedContentLocales;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

	/**
	 * Sets the errors.
	 *
	 * @param errors The errors to set.
	 */
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

	/**
	 * Gets the resource type.
	 *
	 * @return Returns the resourceType.
	 */
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * Sets the resource type.
	 *
	 * @param resourceType The resourceType to set.
	 */
	public void setResourceType(final String resourceType) {
		this.resourceType = resourceType;
	}
}
