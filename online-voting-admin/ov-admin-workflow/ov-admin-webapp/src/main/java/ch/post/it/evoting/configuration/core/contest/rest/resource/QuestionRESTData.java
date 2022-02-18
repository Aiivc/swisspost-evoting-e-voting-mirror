/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * This class maps the questions received in the JSON for creating contest
 */
public class QuestionRESTData {

	/**
	 * The id
	 */
	private String id;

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
	 * Matrix. Each array represents aliases
	 */
	private List<List<String>> fusions = Arrays.asList(new ArrayList<String>());

	/**
	 * Indicates if write-ins are allowed.
	 */
	private String writeIn;

	/**
	 * The list of question choices.
	 */
	private List<String> choices = new ArrayList<>();

	/**
	 * The blank option text for this question.
	 */
	private String blankText;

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
	public void setAlias(String alias) {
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
	public void setMax(String max) {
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
	public void setMin(String min) {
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
	public void setAccumulation(String accumulation) {
		this.accumulation = accumulation;
	}

	public List<List<String>> getFusions() {
		return fusions;
	}

	public void setFusions(final List<List<String>> fusions) {
		this.fusions = fusions;
	}

	/**
	 * Gets the writeIn.
	 *
	 * @return the choices.
	 */
	public String getWriteIn() {
		return writeIn;
	}

	/**
	 * Sets the writeIn.
	 *
	 * @param writeIn the writeIn to set.
	 */
	public void setWriteIn(String writeIn) {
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
	public void setChoices(List<String> choices) {
		this.choices = choices;
	}

	/**
	 * Gets the blankText.
	 *
	 * @return blankText the blankText.
	 */
	public String getBlankText() {
		return blankText;
	}

	/**
	 * Sets the blankText.
	 *
	 * @param blankText the blankText to set.
	 */
	public void setBlankText(String blankText) {
		this.blankText = blankText;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

}
