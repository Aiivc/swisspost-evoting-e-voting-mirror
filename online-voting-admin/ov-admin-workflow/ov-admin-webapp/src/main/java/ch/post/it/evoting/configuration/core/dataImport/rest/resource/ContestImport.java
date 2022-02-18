/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;
import java.util.Map;

/**
 * The Class ContestImport.
 */
public class ContestImport {

	/**
	 * The entity id.
	 */
	private String entityId;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The type.
	 */
	private String template;

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The description.
	 */
	private String description;

	/**
	 * The explanation text.
	 */
	private String explanationText;

	/**
	 * The contest full blank value.
	 */
	private String fullBlank;

	/**
	 * The extra data types values mapping.
	 */
	private Map<String, List<ExtraDataTypeValueImport>> extraDataTypes;

	private List<AttributeImport> attributes;

	private List<QuestionImport> questions;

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
	 * Gets the explanation text.
	 *
	 * @return the explanationText
	 */
	public String getExplanationText() {
		return explanationText;
	}

	/**
	 * Sets the explanation text.
	 *
	 * @param explanationText the explanationText to set
	 */
	public void setExplanationText(final String explanationText) {
		this.explanationText = explanationText;
	}

	/**
	 * Gets the contest full blank value.
	 *
	 * @return Returns the template.
	 */
	public String getFullBlank() {
		return fullBlank;
	}

	/**
	 * Sets the contest full blank value..
	 *
	 * @param fullBlank The contest full blank value to set.
	 */
	public void setFullBlank(final String fullBlank) {
		this.fullBlank = fullBlank;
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

	public String getTemplate() {
		return template;
	}

	public void setTemplate(final String template) {
		this.template = template;
	}

	public Map<String, List<ExtraDataTypeValueImport>> getExtraDataTypes() {
		return extraDataTypes;
	}

	public void setExtraDataTypes(final Map<String, List<ExtraDataTypeValueImport>> extraDataTypes) {
		this.extraDataTypes = extraDataTypes;
	}

	public List<AttributeImport> getAttributes() {
		return attributes;
	}

	public void setAttributes(final List<AttributeImport> attributes) {
		this.attributes = attributes;
	}

	public List<QuestionImport> getQuestions() {
		return questions;
	}

	public void setQuestions(final List<QuestionImport> questions) {
		this.questions = questions;
	}

}
