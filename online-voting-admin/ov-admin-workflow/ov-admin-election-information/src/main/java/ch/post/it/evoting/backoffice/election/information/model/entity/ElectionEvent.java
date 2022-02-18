/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.StatusConverter;

/**
 * The Class ElectionEvent.
 */
@Entity
@Table(name = "ovc_election_event")
public class ElectionEvent implements Translatable, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2134272748886717680L;

	/**
	 * The Constant LEN_15.
	 */
	private static final int LEN_15 = 15;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_50.
	 */
	private static final int LEN_50 = 50;

	/**
	 * The Constant LEN_100.
	 */
	private static final int LEN_100 = 100;

	/**
	 * The Constant LEN_200.
	 */
	private static final int LEN_200 = 200;

	/**
	 * The language tag.
	 */
	@Transient
	private String languageTag;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The alias.
	 */
	@Column(name = "title", nullable = false, length = LEN_100)
	private String title;

	/**
	 * The alias.
	 */
	@Column(name = "alias", length = LEN_50)
	private String alias;

	/**
	 * The description.
	 */
	@Column(name = "description", length = LEN_200)
	private String description;

	/**
	 * The time zone.
	 */
	@Column(name = "time_zone", nullable = false)
	private String timeZone;

	/**
	 * The date from.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "date_from", nullable = false, length = LEN_15)
	private Date dateFrom;

	/**
	 * The date to.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "date_to", nullable = false, length = LEN_15)
	private Date dateTo;

	/**
	 * The created.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;

	/**
	 * The last modified.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_modified_date", nullable = false, length = LEN_15)
	private Date lastModified;

	/**
	 * The status.
	 */
	@Convert(converter = StatusConverter.class)
	@Column(name = "status", nullable = false)
	private Status status;

	/**
	 * The tenant.
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "tenant_id", nullable = false)
	private Tenant tenant;

	/**
	 * The election event translations.
	 */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "electionEvent", cascade = CascadeType.ALL)
	private Set<ElectionEventTranslation> electionEventTranslations = new HashSet<ElectionEventTranslation>(0);

	/**
	 * The election event settings.
	 */
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "settings_id")
	private ElectionEventSettings electionEventSettings;

	/**
	 * The election event counters.
	 */
	@OneToOne(fetch = FetchType.EAGER, mappedBy = "electionEvent", cascade = CascadeType.ALL)
	private ElectionEventCounters electionEventCounters;

	/**
	 * The administration authority.
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "administration_authority_id")
	private AdministrationAuthority administrationAuthority;

	/**
	 * The Encryption Parameters.
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "encryption_parameters_id")
	private EncryptionParameters encryptionParameters;

	/**
	 * The grace period threshold.
	 */
	@Column(name = "grace_period", nullable = false)
	private Integer gracePeriod;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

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
	public Date getDateFrom() {
		return new Date(dateFrom.getTime());
	}

	/**
	 * Sets the date from.
	 *
	 * @param dateFrom the new date from
	 */
	public void setDateFrom(final Date dateFrom) {
		this.dateFrom = new Date(dateFrom.getTime());
	}

	/**
	 * Gets the date to.
	 *
	 * @return the dateTo
	 */
	public Date getDateTo() {
		return new Date(dateTo.getTime());
	}

	/**
	 * Sets the date to.
	 *
	 * @param dateTo the new date to
	 */
	public void setDateTo(final Date dateTo) {
		this.dateTo = new Date(dateTo.getTime());
	}

	/**
	 * Gets the created.
	 *
	 * @return Returns the created.
	 */
	public Date getCreated() {
		return new Date(created.getTime());
	}

	/**
	 * Sets the created.
	 *
	 * @param created The created to set.
	 */
	public void setCreated(final Date created) {
		this.created = new Date(created.getTime());
	}

	/**
	 * Gets the last modified.
	 *
	 * @return Returns the lastModified.
	 */
	public Date getLastModified() {
		return new Date(lastModified.getTime());
	}

	/**
	 * Sets the last modified.
	 *
	 * @param lastModified The lastModified to set.
	 */
	public void setLastModified(final Date lastModified) {
		this.lastModified = new Date(lastModified.getTime());
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public Status getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final Status status) {
		this.status = status;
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
	 * Gets the tenant.
	 *
	 * @return the tenant
	 */
	public Tenant getTenant() {
		return tenant;
	}

	/**
	 * Sets the tenant.
	 *
	 * @param tenant the tenant to set
	 */
	public void setTenant(final Tenant tenant) {
		this.tenant = tenant;
	}

	/**
	 * Gets the election event translations.
	 *
	 * @return Returns the electionEventTranslations.
	 */
	public Set<ElectionEventTranslation> getElectionEventTranslations() {
		return electionEventTranslations;
	}

	/**
	 * Sets the election event translations.
	 *
	 * @param electionEventTranslations The electionEventTranslations to set.
	 */
	public void setElectionEventTranslations(final Set<ElectionEventTranslation> electionEventTranslations) {
		this.electionEventTranslations = electionEventTranslations;
	}

	/**
	 * Gets the election event settings.
	 *
	 * @return the electionEventSettings
	 */
	public ElectionEventSettings getElectionEventSettings() {
		return electionEventSettings;
	}

	/**
	 * Sets the election event settings.
	 *
	 * @param electionEventSettings the electionEventSettings to set
	 */
	public void setElectionEventSettings(final ElectionEventSettings electionEventSettings) {
		this.electionEventSettings = electionEventSettings;
	}

	/**
	 * Gets the encryption parameters
	 *
	 * @return
	 */
	public EncryptionParameters getEncryptionParameters() {
		return encryptionParameters;
	}

	/**
	 * Sets the encryption parameters
	 *
	 * @param encryptionParameters
	 */
	public void setEncryptionParameters(final EncryptionParameters encryptionParameters) {
		this.encryptionParameters = encryptionParameters;
	}

	/**
	 * Gets the election event counters.
	 *
	 * @return Returns the electionEventCounters.
	 */
	public ElectionEventCounters getElectionEventCounters() {
		return electionEventCounters;
	}

	/**
	 * Sets the election event counters.
	 *
	 * @param electionEventCounters The electionEventCounters to set.
	 */
	public void setElectionEventCounters(final ElectionEventCounters electionEventCounters) {
		this.electionEventCounters = electionEventCounters;
	}

	/**
	 * Gets the administration authority.
	 *
	 * @return Returns the administrationAuthority.
	 */
	public AdministrationAuthority getAdministrationAuthority() {
		return administrationAuthority;
	}

	/**
	 * Sets the administration authority.
	 *
	 * @param administrationAuthority The administrationAuthority to set.
	 */
	public void setAdministrationAuthority(final AdministrationAuthority administrationAuthority) {
		this.administrationAuthority = administrationAuthority;
	}

	/**
	 * Gets the language tag.
	 *
	 * @return the languageTag
	 */
	@Override
	public String getLanguageTag() {
		return languageTag;
	}

	/**
	 * Sets the language tag.
	 *
	 * @param languageTag the languageTag to set
	 */
	@Override
	public void setLanguageTag(final String languageTag) {
		this.languageTag = languageTag;
	}

	/**
	 * Gets the election event grace period
	 *
	 * @return gracePeriod The election event grace period
	 */
	public Integer getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets the election event grace period
	 *
	 * @param gracePeriod
	 */

	public void setGracePeriod(final Integer gracePeriod) {
		this.gracePeriod = gracePeriod;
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
			final ElectionEvent other = (ElectionEvent) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
