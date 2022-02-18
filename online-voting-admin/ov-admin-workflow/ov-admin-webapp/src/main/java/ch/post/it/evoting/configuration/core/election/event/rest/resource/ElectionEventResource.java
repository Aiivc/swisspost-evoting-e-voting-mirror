/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource;

import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityResource;

/**
 * The Class ElectionEventResource.
 */
public class ElectionEventResource {

	/**
	 * The resource id.
	 */
	private String resourceId;

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The status.
	 */
	private String status;

	/**
	 * The description.
	 */
	private String description;

	/**
	 * The time zone.
	 */
	private String timeZone;

	/**
	 * The modification date.
	 */
	private String modificationDate;

	/**
	 * The date from.
	 */
	private String dateFrom;

	/**
	 * The time from.
	 */
	private String timeFrom;

	/**
	 * The date to.
	 */
	private String dateTo;

	/**
	 * The time to.
	 */
	private String timeTo;

	/**
	 * The bound administration authority.
	 */
	private AdministrationAuthorityResource boundAdministrationAuthority;

	private String gracePeriod;

	/**
	 * Gets the alias.
	 *
	 * @return Returns the alias.
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias The alias to set.
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final String status) {
		this.status = status;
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
	 * @param description the new description
	 */
	public void setDescription(final String description) {
		this.description = description;
	}

	/**
	 * Gets the time zone.
	 *
	 * @return the timeZone
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * Sets the time zone.
	 *
	 * @param timeZone the timeZone to set
	 */
	public void setTimeZone(final String timeZone) {
		this.timeZone = timeZone;
	}

	/**
	 * Gets the resource id.
	 *
	 * @return Returns the resourceId.
	 */
	public String getResourceId() {
		return resourceId;
	}

	/**
	 * Sets the resource id.
	 *
	 * @param resourceId The resourceId to set.
	 */
	public void setResourceId(final String resourceId) {
		this.resourceId = resourceId;
	}

	/**
	 * Gets the title.
	 *
	 * @return Returns the title.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title The title to set.
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the date from.
	 *
	 * @return Returns the dateFrom.
	 */
	public String getDateFrom() {
		return dateFrom;
	}

	/**
	 * Sets the date from.
	 *
	 * @param dateFrom The dateFrom to set.
	 */
	public void setDateFrom(final String dateFrom) {
		this.dateFrom = dateFrom;
	}

	/**
	 * Gets the time from.
	 *
	 * @return Returns the timeFrom.
	 */
	public String getTimeFrom() {
		return timeFrom;
	}

	/**
	 * Sets the time from.
	 *
	 * @param timeFrom The timeFrom to set.
	 */
	public void setTimeFrom(final String timeFrom) {
		this.timeFrom = timeFrom;
	}

	/**
	 * Gets the date to.
	 *
	 * @return Returns the dateTo.
	 */
	public String getDateTo() {
		return dateTo;
	}

	/**
	 * Sets the date to.
	 *
	 * @param dateTo The dateTo to set.
	 */
	public void setDateTo(final String dateTo) {
		this.dateTo = dateTo;
	}

	/**
	 * Gets the time to.
	 *
	 * @return Returns the timeTo.
	 */
	public String getTimeTo() {
		return timeTo;
	}

	/**
	 * Sets the time to.
	 *
	 * @param timeTo The timeTo to set.
	 */
	public void setTimeTo(final String timeTo) {
		this.timeTo = timeTo;
	}

	/**
	 * Gets the modification date.
	 *
	 * @return Returns the modificationDate.
	 */
	public String getModificationDate() {
		return modificationDate;
	}

	/**
	 * Sets the modification date.
	 *
	 * @param modificationDate The modificationDate to set.
	 */
	public void setModificationDate(final String modificationDate) {
		this.modificationDate = modificationDate;
	}

	/**
	 * Gets the bound administration authority.
	 *
	 * @return Returns the boundAdministrationAuthority.
	 */
	public AdministrationAuthorityResource getBoundAdministrationAuthority() {
		return boundAdministrationAuthority;
	}

	/**
	 * Sets the bound administration authority.
	 *
	 * @param boundAdministrationAuthority The boundAdministrationAuthority to set.
	 */
	public void setBoundAdministrationAuthority(final AdministrationAuthorityResource boundAdministrationAuthority) {
		this.boundAdministrationAuthority = boundAdministrationAuthority;
	}

	/**
	 * Gets the grace period.
	 *
	 * @return Returns the grace period.
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Gets the grace period.
	 *
	 * @return Returns the grace period.
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}
}
