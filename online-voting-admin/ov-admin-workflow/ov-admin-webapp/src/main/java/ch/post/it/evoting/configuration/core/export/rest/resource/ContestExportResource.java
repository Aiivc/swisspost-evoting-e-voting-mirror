/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class ContestExportResource.
 */
@JsonInclude(Include.NON_NULL)
public class ContestExportResource {

	/**
	 * The contest id.
	 */
	private String id;

	/**
	 * The default title.
	 */
	private String defaultTitle;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The default description.
	 */
	private String defaultDescription;

	/**
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * The type.
	 */
	private String template;

	/**
	 * Allow full blank.
	 */
	private String fullBlank;

	/**
	 * The options.
	 */
	private List<OptionExportResource> options;

	/**
	 * The attributes.
	 */
	private List<AttributeExportResource> attributes;

	/**
	 * The questions.
	 */
	private List<QuestionExportResource> questions;

	/**
	 * Gets the contest id.
	 *
	 * @return the contestId
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the contest id.
	 *
	 * @param contestId the contestId to set
	 */
	public void setId(final String contestId) {
		id = contestId;
	}

	/**
	 * Gets the default title.
	 *
	 * @return the defaultTitle
	 */
	public String getDefaultTitle() {
		return defaultTitle;
	}

	/**
	 * Sets the default title.
	 *
	 * @param defaultTitle the defaultTitle to set
	 */
	public void setDefaultTitle(final String defaultTitle) {
		this.defaultTitle = defaultTitle;
	}

	/**
	 * Gets the default description.
	 *
	 * @return the defaultDescription
	 */
	public String getDefaultDescription() {
		return defaultDescription;
	}

	/**
	 * Sets the default description.
	 *
	 * @param defaultDescription the defaultDescription to set
	 */
	public void setDefaultDescription(final String defaultDescription) {
		this.defaultDescription = defaultDescription;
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
	 * @param alias the alias to set
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the election event.
	 *
	 * @return the electionEvent
	 */
	public ResourceId getElectionEvent() {
		if (electionEvent == null) {
			electionEvent = new ResourceId();
		}
		return electionEvent;
	}

	/**
	 * Gets the type.
	 *
	 * @return the type
	 */
	public String getTemplate() {
		return template;
	}

	/**
	 * Sets the type.
	 *
	 * @param template the type to set
	 */
	public void setTemplate(final String template) {
		this.template = template;
	}

	/**
	 * Gets the full blank.
	 *
	 * @return the fullBlank
	 */
	public String getFullBlank() {
		return fullBlank;
	}

	/**
	 * Sets the allow blank votes.
	 *
	 * @param fullBlank the allowBlankVotes to set
	 */
	public void setFullBlank(final String fullBlank) {
		this.fullBlank = fullBlank;
	}

	public List<OptionExportResource> getOptions() {
		return options;
	}

	public void setOptions(final List<OptionExportResource> options) {
		this.options = options;
	}

	public List<AttributeExportResource> getAttributes() {
		return attributes;
	}

	public void setAttributes(final List<AttributeExportResource> attributes) {
		this.attributes = attributes;
	}

	public List<QuestionExportResource> getQuestions() {
		return questions;
	}

	public void setQuestions(final List<QuestionExportResource> questions) {
		this.questions = questions;
	}

	@Override
	public int hashCode() {
		int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(final Object obj) {

		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			ContestExportResource other = (ContestExportResource) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
