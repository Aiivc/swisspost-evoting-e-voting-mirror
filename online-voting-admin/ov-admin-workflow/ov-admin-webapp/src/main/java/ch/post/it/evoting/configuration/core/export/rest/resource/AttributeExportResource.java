/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class AttributeExportResource {

	Set<String> related;
	private String id;
	private String alias;
	private String correctness;

	public String getId() {
		return id;
	}

	public void setId(final String optionId) {
		id = optionId;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(final String alias) {
		this.alias = alias;
	}

	public String getCorrectness() {
		return correctness;
	}

	public void setCorrectness(final String correctness) {
		this.correctness = correctness;
	}

	public Set<String> getRelated() {
		return related;
	}

	public void setRelated(final Set<String> related) {
		this.related = related;
	}
}
