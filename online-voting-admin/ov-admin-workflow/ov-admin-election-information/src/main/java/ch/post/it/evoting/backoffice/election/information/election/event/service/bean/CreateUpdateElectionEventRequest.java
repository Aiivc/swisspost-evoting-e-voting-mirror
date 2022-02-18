/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.bean;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class UpdateElectionEventRequest.
 */
public class CreateUpdateElectionEventRequest {

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The time zone.
	 */
	private String timeZone;
	/**
	 * The date from.
	 */
	private String dateFrom;
	/**
	 * The date to.
	 */
	private String dateTo;
	/**
	 * The p
	 */
	private String p;
	/**
	 * The q
	 */
	private String q;
	/**
	 * The g
	 */
	private String g;
	/**
	 * The qCounter
	 */
	private long qCounter;
	/**
	 * The pCounter
	 */
	private long pCounter;
	/**
	 * The seed
	 */
	private String seed;
	private Stream<String> representations;
	/**
	 * The file with the representations
	 */
	private byte[] representationsFile;
	/**
	 * The p7 signature of the representations file
	 */
	private byte[] representationsFileSignature;
	/**
	 * The .sign file with the encryption parameters
	 */
	private byte[] encryptionParametersFile;
	/**
	 * The election event grace period.
	 */
	private String gracePeriod;
	/**
	 * The bound administration authority id.
	 */
	@JsonProperty("boundAdministrationAuthorityId")
	private String boundAdministrationAuthorityId;
	/**
	 * The update request.
	 */
	@JsonIgnore
	private MODE_TYPE mode = MODE_TYPE.CREATE;
	/**
	 * The skip default data creation set.
	 */
	@JsonIgnore
	private boolean skipDefaultDataCreationSet = false;
	/**
	 * The tenant id.
	 */
	@JsonIgnore
	private String tenantId;
	/**
	 * The settings id.
	 */
	@JsonIgnore
	private String settingsId = "1";

	/**
	 * Gets the title.
	 *
	 * @return the title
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
	 * Gets the alias.
	 *
	 * @return the alias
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
	 * @param description The description to set.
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
	 * Gets the date from.
	 *
	 * @return the dateFrom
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
	 * @return the dateTo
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
	 * Gets the election event grace period
	 *
	 * @return the gracePeriod
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets the election event grace period.
	 *
	 * @param gracePeriod The gracePeriod to set.
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}

	public MODE_TYPE getMode() {
		return mode;
	}

	public void setMode(final MODE_TYPE mode) {
		this.mode = mode;
	}

	/**
	 * Gets the tenant id.
	 *
	 * @return Returns the tenantId.
	 */
	public String getTenantId() {
		return tenantId;
	}

	/**
	 * Sets the tenant id.
	 *
	 * @param tenantId The tenantId to set.
	 */
	public void setTenantId(final String tenantId) {
		this.tenantId = tenantId;
	}

	/**
	 * Gets the settings id.
	 *
	 * @return Returns the settingsId.
	 */
	public String getSettingsId() {
		return settingsId;
	}

	/**
	 * Sets the settings id.
	 *
	 * @param settingsId The settingsId to set.
	 */
	public void setSettingsId(final String settingsId) {
		this.settingsId = settingsId;
	}

	/**
	 * Gets the bound administration authority id.
	 *
	 * @return Returns the boundAdministrationAuthorityId.
	 */
	public String getBoundAdministrationAuthorityId() {
		return boundAdministrationAuthorityId;
	}

	/**
	 * Sets the bound administration authority id.
	 *
	 * @param boundAdministrationAuthorityId The boundAdministrationAuthorityId to set.
	 */
	public void setBoundAdministrationAuthorityId(final String boundAdministrationAuthorityId) {
		this.boundAdministrationAuthorityId = boundAdministrationAuthorityId;
	}

	/**
	 * Checks if is skip default data creation set.
	 *
	 * @return Returns the skipDefaultDataCreationSet.
	 */
	public boolean isSkipDefaultDataCreationSet() {
		return skipDefaultDataCreationSet;
	}

	/**
	 * Sets the skip default data creation set.
	 *
	 * @param skipDefaultDataCreationSet The skipDefaultDataCreationSet to set.
	 */
	public void setSkipDefaultDataCreationSet(final boolean skipDefaultDataCreationSet) {
		this.skipDefaultDataCreationSet = skipDefaultDataCreationSet;
	}

	public String getP() {
		return p;
	}

	public void setP(final String p) {
		this.p = p;
	}

	public String getQ() {
		return q;
	}

	public void setQ(final String q) {
		this.q = q;
	}

	public String getG() {
		return g;
	}

	public void setG(final String g) {
		this.g = g;
	}

	public String getSeed() {
		return seed;
	}

	public void setSeed(final String seed) {
		this.seed = seed;
	}

	public Stream<String> getRepresentations() {
		return representations;
	}

	public void setRepresentations(final Stream<String> representations) {
		this.representations = representations;
	}

	public long getqCounter() {
		return qCounter;
	}

	public void setqCounter(final long qCounter) {
		this.qCounter = qCounter;
	}

	public long getpCounter() {
		return pCounter;
	}

	public void setpCounter(final long pCounter) {
		this.pCounter = pCounter;
	}

	public byte[] getRepresentationsFile() {
		return representationsFile;
	}

	public void setRepresentationsFile(final byte[] representationsFile) {
		this.representationsFile = representationsFile;
	}

	public byte[] getRepresentationsFileSignature() {
		return representationsFileSignature;
	}

	public void setRepresentationsFileSignature(final byte[] representationsFileSignature) {
		this.representationsFileSignature = representationsFileSignature;
	}

	public byte[] getEncryptionParametersFile() {
		return encryptionParametersFile;
	}

	public void setEncryptionParametersFile(final byte[] encryptionParametersFile) {
		this.encryptionParametersFile = encryptionParametersFile;
	}

	public enum MODE_TYPE {
		CREATE,
		UPDATE
	}
}
