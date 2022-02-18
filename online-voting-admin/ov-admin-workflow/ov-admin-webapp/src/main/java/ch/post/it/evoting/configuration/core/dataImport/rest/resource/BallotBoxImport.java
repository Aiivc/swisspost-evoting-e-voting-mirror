/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class BallotBoxImport.
 */
public class BallotBoxImport {

	/**
	 * The entity id.
	 */
	private String entityId;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The description.
	 */
	private String description;

	/**
	 * The date from.
	 */
	private String dateFrom;

	/**
	 * The date to.
	 */
	private String dateTo;

	/**
	 * The time zone.
	 */
	private String timeZone;

	/**
	 * The test.
	 */
	private String test;

	/**
	 * The grace period.
	 */
	private String gracePeriod;

	/**
	 * The ballot.
	 */
	private ImportedObjectRelation ballot;

	/**
	 * The electoral authority.
	 */
	private ImportedObjectRelation electoralAuthority;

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
	 * Gets the description.
	 *
	 * @return Returns the description.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Sets the description.
	 *
	 * @param description The description to set.
	 */
	public void setDescription(final String description) {
		this.description = description;
	}

	/**
	 * Gets the ballot.
	 *
	 * @return Returns the ballot.
	 */
	public ImportedObjectRelation getBallot() {
		return ballot;
	}

	/**
	 * Sets the ballot.
	 *
	 * @param ballot The ballot to set.
	 */
	public void setBallot(final ImportedObjectRelation ballot) {
		this.ballot = ballot;
	}

	/**
	 * Gets the electoral authority.
	 *
	 * @return Returns the electoralAuthority.
	 */
	public ImportedObjectRelation getElectoralAuthority() {
		return electoralAuthority;
	}

	/**
	 * Sets the electoral authority.
	 *
	 * @param electoralAuthority The electoralAuthority to set.
	 */
	public void setElectoralAuthority(final ImportedObjectRelation electoralAuthority) {
		this.electoralAuthority = electoralAuthority;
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

	/**
	 * Gets the time zone.
	 *
	 * @return Returns the timeZone.
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * Sets the time zone.
	 *
	 * @param timeZone The timeZone to set.
	 */
	public void setTimeZone(final String timeZone) {
		this.timeZone = timeZone;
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
	 * Gets the test.
	 *
	 * @return Returns the test.
	 */
	public String getTest() {
		return test;
	}

	/**
	 * Sets the test.
	 *
	 * @param test The test to set.
	 */
	public void setTest(final String test) {
		this.test = test;
	}

	/**
	 * Gets the grace period
	 *
	 * @return Returns the grace period
	 */
	public String getGracePeriod() {
		return this.gracePeriod;
	}

	/**
	 * Sets the grace period
	 *
	 * @param gracePeriod The grace period
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}
}
