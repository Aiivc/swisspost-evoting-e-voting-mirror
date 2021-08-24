/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.bean;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;

/**
 * The Class UpdateContestRequest.
 */
public class UpdateContestRequest {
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
	 * The explanation text.
	 */
	private String explanationText;

	/**
	 * The mode.
	 */
	private String mode = "create";

	/**
	 * The election event id.
	 */
	private String electionEventId;

	/**
	 * The contest template.
	 */
	private String template;

	/**
	 * Indicates if full blank is allowed in this contest.
	 */
	private String fullBlank;

	/**
	 * The extra data type values. These values represent different values for the extra data that
	 * contest attributes can include.
	 */
	private Set<ExtraDataTypeValue> extraDataTypeValues;

	/**
	 * The contest attributes
	 */
	private Set<Attribute> attributes;

	/**
	 * The contest questions
	 */
	private Set<Question> questions;

	/**
	 * The bound ballot ids.
	 */
	private List<String> boundBallotIds;

	/**
	 * The contest translations.
	 */
	private Set<ContestTranslation> contestTranslations;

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
	 * Gets the mode.
	 *
	 * @return Returns the mode.
	 */
	public String getMode() {
		return mode;
	}

	/**
	 * Sets the mode.
	 *
	 * @param mode The mode to set.
	 */
	public void setMode(final String mode) {
		this.mode = mode;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return the electionEventId
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Sets the election event id.
	 *
	 * @param electionEventId the electionEventId to set
	 */
	public void setElectionEventId(final String electionEventId) {
		this.electionEventId = electionEventId;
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
	 * Gets the full blank value.
	 *
	 * @return the full blank value
	 */
	public String getFullBlank() {
		return fullBlank;
	}

	/**
	 * Sets the full blank value.
	 *
	 * @param fullBlank the full blank value to set
	 */
	public void setFullBlank(String fullBlank) {
		this.fullBlank = fullBlank;
	}

	/**
	 * Gets the template.
	 *
	 * @return the template
	 */
	public String getTemplate() {
		return template;
	}

	/**
	 * Sets the template.
	 *
	 * @param template the template to set
	 */
	public void setTemplate(String template) {
		this.template = template;
	}

	public Set<ExtraDataTypeValue> getExtraDataTypeValues() {
		return extraDataTypeValues;
	}

	public void setExtraDataTypeValues(Set<ExtraDataTypeValue> extraDataTypeValues) {
		this.extraDataTypeValues = extraDataTypeValues;
	}

	public Set<Attribute> getAttributes() {
		return attributes;
	}

	public void setAttributes(Set<Attribute> attributes) {
		this.attributes = attributes;
	}

	public Set<Question> getQuestions() {
		return questions;
	}

	public void setQuestions(Set<Question> questions) {
		this.questions = questions;
	}

	public List<String> getBoundBallotIds() {
		return boundBallotIds;
	}

	public void setBoundBallotIds(List<String> boundBallotIds) {
		this.boundBallotIds = boundBallotIds;
	}

	public Set<ContestTranslation> getContestTranslations() {
		return contestTranslations;
	}

	public void setContestTranslations(Set<ContestTranslation> contestTranslations) {
		this.contestTranslations = contestTranslations;
	}

}
