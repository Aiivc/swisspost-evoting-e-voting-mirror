/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class QuestionExportResource {

	private String id;

	private String max;

	private String min;

	private String accumulation;

	private String writeIn;

	private String blankAttribute;

	private String writeInAttribute;

	private String attribute;

	private List<List<String>> fusions;

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

	public String getMax() {
		return max;
	}

	public void setMax(final String max) {
		this.max = max;
	}

	public String getMin() {
		return min;
	}

	public void setMin(final String min) {
		this.min = min;
	}

	public String getAccumulation() {
		return accumulation;
	}

	public void setAccumulation(final String accumulation) {
		this.accumulation = accumulation;
	}

	public String getWriteIn() {
		return writeIn;
	}

	public void setWriteIn(final String writeIn) {
		this.writeIn = writeIn;
	}

	public String getBlankAttribute() {
		return blankAttribute;
	}

	public void setBlankAttribute(final String blankAttribute) {
		this.blankAttribute = blankAttribute;
	}

	public String getWriteInAttribute() {
		return writeInAttribute;
	}

	public void setWriteInAttribute(String writeInAttribute) {
		this.writeInAttribute = writeInAttribute;
	}

	public String getAttribute() {
		return attribute;
	}

	public void setAttribute(final String attribute) {
		this.attribute = attribute;
	}

	public List<List<String>> getFusions() {
		return fusions;
	}

	public void setFusions(final List<List<String>> fusions) {
		this.fusions = fusions;
	}
}
