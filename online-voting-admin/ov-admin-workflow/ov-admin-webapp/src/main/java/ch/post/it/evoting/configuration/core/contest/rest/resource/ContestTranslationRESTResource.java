/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class ContestTranslationResource.
 */
@JsonInclude(Include.NON_NULL)
public class ContestTranslationRESTResource {

	/**
	 * The question data set.
	 */
	private final List<QuestionRESTData> questions = new ArrayList<>();
	/**
	 * The locale.
	 */
	private String locale;
	/**
	 * The id.
	 */
	private String id;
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
	 * The extra data types
	 */
	private Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = new HashMap<>();
	/**
	 * The attribute data set.
	 */
	private List<AttributeRESTData> attributes = new ArrayList<>();

	/**
	 * Gets the locale.
	 *
	 * @return Returns the locale.
	 */
	public String getLocale() {
		return locale;
	}

	/**
	 * Sets the locale.
	 *
	 * @param locale The locale to set.
	 */
	public void setLocale(final String locale) {
		this.locale = locale;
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
	 * Gets the extra data types.
	 *
	 * @return the extra data types.
	 */
	public Map<String, List<ExtraDataTypeValueRESTData>> getExtraDataTypes() {
		return extraDataTypes;
	}

	/**
	 * Sets the extra data types.
	 *
	 * @param extraDataTypes the extra data types to set.
	 */
	public void setExtraDataTypes(final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes) {
		this.extraDataTypes = extraDataTypes;
	}

	/**
	 * Gets the attributes.
	 *
	 * @return the attributes.
	 */
	public List<AttributeRESTData> getAttributes() {
		return attributes;
	}

	/**
	 * Sets the attributes.
	 *
	 * @param attributes the attributes to set.
	 */
	public void setAttributes(final List<AttributeRESTData> attributes) {
		this.attributes = attributes;
	}

	public List<QuestionRESTData> getQuestions() {
		return questions;
	}

	public void addQuestions(final List<QuestionRESTData> questions) {
		this.questions.addAll(questions);
	}
}
