/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;
import java.util.Map;

/**
 * The Class TranslationTextImport.
 */
public class TranslationTextImport {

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
	 * The template.
	 */
	private Map<String, List<ExtraDataTypeValueImport>> extraDataTypes;

	private List<AttributeImport> attributes;

	private List<QuestionImport> questions;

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
