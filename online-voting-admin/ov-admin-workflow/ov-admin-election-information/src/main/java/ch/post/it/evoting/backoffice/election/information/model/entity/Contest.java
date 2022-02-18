/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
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
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.counter.Countable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.StatusConverter;

/**
 * The Class Contest.
 */
@Entity
@Table(name = "ovc_contest")

public class Contest implements Translatable, Countable, Serializable {
	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -540688545288921494L;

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
	 * The Constant LEN_500.
	 */
	private static final int LEN_500 = 500;
	/**
	 * The contest translations.
	 */
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "contest_id", referencedColumnName = "id")
	private final Set<ContestTranslation> contestTranslations = new LinkedHashSet<>();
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
	 * The election event.
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "election_event_id", nullable = false)
	private ElectionEvent electionEvent;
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
	 * The created.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;
	/**
	 * The last modified.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_modified_date", length = LEN_15)
	private Date lastModified;
	/**
	 * The status.
	 */
	@Convert(converter = StatusConverter.class)
	@Column(name = "status", nullable = false)
	private Status status;
	/**
	 * The explanation text.
	 */
	@Column(name = "explanation_text", length = LEN_500)
	private String explanationText;
	/**
	 * The status.
	 */
	@Column(name = "full_blank")
	private Integer fullBlank;
	/**
	 * The template is a type of the Context.
	 */
	@Column(name = "template", length = LEN_32)
	private String template;
	/**
	 * The questions.
	 */
	@OneToMany(mappedBy = "contest", cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	private Set<ExtraDataTypeValue> extraDataTypeValues = new LinkedHashSet<>();
	/**
	 * The attributes.
	 */
	@OneToMany(mappedBy = "contest", cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	private Set<Attribute> attributes = new LinkedHashSet<>();
	/**
	 * The questions.
	 */
	@OneToMany(mappedBy = "contest", cascade = { CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST,
			CascadeType.REFRESH }, orphanRemoval = true)
	private Set<Question> questions = new HashSet<>();
	/**
	 * The contests ballots.
	 */
	@OneToMany(mappedBy = "primaryKey.contest")
	private Set<ContestsBallots> contestsBallots = new HashSet<>();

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
	 * Gets the explanation text.
	 *
	 * @return Returns the explanationText.
	 */
	public String getExplanationText() {
		return explanationText;
	}

	/**
	 * Sets the explanation text.
	 *
	 * @param explanationText The explanationText to set.
	 */
	public void setExplanationText(final String explanationText) {
		this.explanationText = explanationText;
	}

	/**
	 * Indicates if a vote without any options selected is valid)
	 *
	 * @return true if vote without any selected options is valid false otherwise
	 */
	public Boolean isFullBlank() {
		return fullBlank != null && fullBlank.equals(1);
	}

	public String getTemplate() {
		return template;
	}

	public void setTemplate(final String template) {
		this.template = template;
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
	 * Gets the election event.
	 *
	 * @return the electionEvent
	 */
	public ElectionEvent getElectionEvent() {
		return electionEvent;
	}

	/**
	 * Sets the election event.
	 *
	 * @param electionEvent the electionEvent to set
	 */
	public void setElectionEvent(final ElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
	}

	public Integer getFullBlank() {
		return fullBlank;
	}

	public void setFullBlank(final Boolean fullBlank) {
		this.fullBlank = fullBlank != null && fullBlank ? 1 : 0;
	}

	public void setFullBlank(final Integer fullBlank) {
		this.fullBlank = fullBlank;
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

	public Set<ExtraDataTypeValue> getExtraDataTypeValues() {
		return extraDataTypeValues;
	}

	public void setExtraDataTypeValues(final Set<ExtraDataTypeValue> extraDataTypeValues) {
		this.extraDataTypeValues = extraDataTypeValues;
	}

	public Set<Attribute> getAttributes() {
		return attributes;
	}

	public void setAttributes(final Set<Attribute> attributes) {
		this.attributes = attributes;
	}

	public Set<Question> getQuestions() {
		return questions;
	}

	public void setQuestions(final Set<Question> questions) {
		this.questions = questions;
	}

	public Set<ContestsBallots> getContestsBallots() {
		return contestsBallots;
	}

	public void setContestsBallots(final Set<ContestsBallots> contestsBallots) {
		this.contestsBallots = contestsBallots;
	}

	public Set<ContestTranslation> getContestTranslations() {
		return contestTranslations;
	}

	public void addContestTranslations(final Set<ContestTranslation> contestTranslations) {
		this.contestTranslations.addAll(contestTranslations);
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
			final Contest other = (Contest) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
