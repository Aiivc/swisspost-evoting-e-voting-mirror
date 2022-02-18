/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;

/**
 * The Class QuestionImport.
 */
public class QuestionImport {

	/**
	 * The alias
	 */
	private String alias;

	/**
	 * The maximum votable options.
	 */
	private String max;

	/**
	 * The minimum votable options.
	 */
	private String min;

	/**
	 * Indicates the possibility of voting multiple times for the same option.
	 */
	private String accumulation;

	/**
	 * Indicates if write-ins are allowed.
	 */
	private String writeIn;

	/**
	 * The list of question choices.
	 */
	private List<String> choices;

	/**
	 * The blank option text for this question.
	 */
	private String blankText;

	/**
	 * A string contains an array of arrays. Each inner array contains aliases of attributes that are the same candidate from User point of view
	 * belonging to different lists
	 */
	private List<List<String>> fusions;

	/**
	 * Gets the alias
	 *
	 * @return the alias
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias
	 *
	 * @param alias the alias to set
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the max parameter.
	 *
	 * @return the max
	 */
	public String getMax() {
		return max;
	}

	/**
	 * Sets the max parameter.
	 *
	 * @param max the to set
	 */
	public void setMax(final String max) {
		this.max = max;
	}

	/**
	 * Gets the min.
	 *
	 * @return the min
	 */
	public String getMin() {
		return min;
	}

	/**
	 * Sets the max parameter.
	 *
	 * @param min the min to set
	 */
	public void setMin(final String min) {
		this.min = min;
	}

	/**
	 * Gets the accumulation.
	 *
	 * @return the accumulation.
	 */
	public String getAccumulation() {
		return accumulation;
	}

	/**
	 * Sets the accumulation.
	 *
	 * @param accumulation the accumulation to set.
	 */
	public void setAccumulation(final String accumulation) {
		this.accumulation = accumulation;
	}

	/**
	 * Gets the writeIn value.
	 *
	 * @return the writeIn value.
	 */
	public String getWriteIn() {
		return writeIn;
	}

	/**
	 * Sets the writeIn.
	 *
	 * @param writeIn the writeIn to set.
	 */
	public void setWriteIn(final String writeIn) {
		this.writeIn = writeIn;
	}

	/**
	 * Gets the choices.
	 *
	 * @return the choices.
	 */
	public List<String> getChoices() {
		return choices;
	}

	/**
	 * Sets the choices.
	 *
	 * @param choices the choices to set
	 */
	public void setChoices(final List<String> choices) {
		this.choices = choices;
	}

	public String getBlankText() {
		return blankText;
	}

	public void setBlankText(final String blankText) {
		this.blankText = blankText;
	}

	public List<List<String>> getFusions() {
		return fusions;
	}

	public void setFusions(final List<List<String>> fusions) {
		this.fusions = fusions;
	}
}
