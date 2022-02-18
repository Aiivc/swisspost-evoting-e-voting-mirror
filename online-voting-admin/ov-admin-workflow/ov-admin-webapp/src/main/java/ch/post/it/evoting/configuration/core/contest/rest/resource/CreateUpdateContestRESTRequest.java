/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * This class stores the contest fields received in the request for further contest creation and persistence.
 */
public class CreateUpdateContestRESTRequest {

	/**
	 * The contest title.
	 */
	private String title;

	/**
	 * The contest alias.
	 */
	private String alias;

	/**
	 * The contest description.
	 */
	private String description;

	/**
	 * The contest explanationText.
	 */
	private String explanationText;

	/**
	 * The contest template.
	 */
	private String template;

	/**
	 * Indicates if full blank is allowed in this contest.
	 */
	private String fullBlank;

	/**
	 * The extra data types. This map associates a key with a set of values of a certain type. These values represent different types of extra data
	 * that a contest can contain, and the key is the type name.
	 */
	private Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes;

	/**
	 * The list of AttributeRequestData. Each <tt>AttributeRequestData</tt> instance contains the information for creating and persisting an entity of
	 * type <tt>Attribute</tt>.
	 */
	private List<AttributeRESTData> attributes;

	/**
	 * The list of questions. Each question stand a set of votable options.
	 */
	private List<QuestionRESTData> questions;

	/**
	 * The election event id.
	 */
	@JsonIgnore
	private String electionEventId;

	/**
	 * The mode.
	 */
	private String mode = "create";

	/**
	 * The contest id.
	 */
	private String contestId;

	/**
	 * The bound ballot ids.
	 */
	private List<String> boundBallotIds = new ArrayList<>();

	/**
	 * The translations.
	 */
	private List<ContestTranslationRESTResource> translations = new ArrayList<>();

	/**
	 * Gets the title.
	 *
	 * @return the title.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title the title.
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * Gets the alias.
	 *
	 * @return the alias.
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
	 * @return the description.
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
	 * @return the explanationText.
	 */
	public String getExplanationText() {
		return explanationText;
	}

	/**
	 * Sets the explanation text.
	 *
	 * @param explanationText the explanationText to set.
	 */
	public void setExplanationText(String explanationText) {
		this.explanationText = explanationText;
	}

	/**
	 * Gets the fullBlank.
	 *
	 * @return the fullBlank.
	 */
	public String getFullBlank() {
		return fullBlank;
	}

	/**
	 * Sets fullBlank.
	 *
	 * @param fullBlank the fullBlank.
	 */
	public void setFullBlank(String fullBlank) {
		this.fullBlank = fullBlank;
	}

	/**
	 * Gets the extra data associated to the types.
	 *
	 * @return the extra data types.
	 */
	public Map<String, List<ExtraDataTypeValueRESTData>> getExtraDataTypes() {
		return extraDataTypes;
	}

	/**
	 * Sets the extra data types list.
	 *
	 * @param extraDataTypes the extra data types.
	 */

	public void setExtraDataTypes(Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes) {
		this.extraDataTypes = extraDataTypes;
	}

	/**
	 * Gets the list of attributes.
	 *
	 * @return the attributes list.
	 */

	public List<AttributeRESTData> getAttributes() {
		return attributes;
	}

	/**
	 * Sets the attribute list.
	 *
	 * @param attributes the attributes list.
	 */
	public void setAttributes(List<AttributeRESTData> attributes) {
		this.attributes = attributes;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return the electionEventId.
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Sets the election event id.
	 *
	 * @param electionEventId the electionEventId.
	 */

	public void setElectionEventId(String electionEventId) {
		this.electionEventId = electionEventId;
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
	 * Gets the contest id.
	 *
	 * @return the contestId.
	 */
	public String getContestId() {
		return contestId;
	}

	/**
	 * Sets the contest id.
	 *
	 * @param contestId the contestId to set.
	 */
	public void setContestId(final String contestId) {
		this.contestId = contestId;
	}

	/**
	 * Gets the bound ballot ids.
	 *
	 * @return the boundBallotIds.
	 */
	public List<String> getBoundBallotIds() {
		return boundBallotIds;
	}

	/**
	 * Sets the bound ballot ids.
	 *
	 * @param boundBallotIds the boundBallotIds to set.
	 */
	public void setBoundBallotIds(final List<String> boundBallotIds) {
		this.boundBallotIds = boundBallotIds;
	}

	/**
	 * Gets the template.
	 *
	 * @return the template.
	 */
	public String getTemplate() {
		return template;
	}

	/**
	 * Sets the template.
	 *
	 * @param template the template to set.
	 */
	public void setTemplate(String template) {
		this.template = template;
	}

	/**
	 * Get the translations.
	 *
	 * @return the translations list.
	 */
	public List<ContestTranslationRESTResource> getTranslations() {
		return translations;
	}

	/**
	 * Sets the translations.
	 *
	 * @param translations the translations list to set.
	 */
	public void setTranslations(List<ContestTranslationRESTResource> translations) {
		this.translations = translations;
	}

	/**
	 * Gets the questions set.
	 *
	 * @return the questions set.
	 */
	public List<QuestionRESTData> getQuestions() {
		return questions;
	}

	/**
	 * Set the questions set.
	 *
	 * @param questions the questions to set.
	 */
	public void setQuestions(List<QuestionRESTData> questions) {
		this.questions = questions;
	}

}
