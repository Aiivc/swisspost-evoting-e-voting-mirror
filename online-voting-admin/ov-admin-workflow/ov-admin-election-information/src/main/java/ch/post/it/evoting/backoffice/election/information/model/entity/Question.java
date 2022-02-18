/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;

/**
 * The Class Option.
 */
@Entity
@Table(name = "ovc_question")
public class Question implements java.io.Serializable, Translatable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 6949010918689294198L;

	/**
	 * The Constant LEN_32.
	 */
	@Transient
	private static final int LEN_32 = 32;
	/**
	 * The voting-related attributes
	 */
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "question_id", nullable = false)
	private final Set<Option> options = new HashSet<>();
	/**
	 * The language tag.
	 */
	@Transient
	private String languageTag;
	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;
	/**
	 * The max number of selection.
	 */
	@Column(name = "max", nullable = false)
	private Integer max;
	/**
	 * The min number of selection.
	 */
	@Column(name = "min", nullable = false)
	private Integer min;
	/**
	 * The max number of selection per option.
	 */
	@Column(name = "accumulation", nullable = false)
	private Integer accumulation;
	/**
	 * An array of arrays. Each inner array contains a list of attribute aliases that corresponds to the same candidate from the voter point of view.
	 */
	@Column(name = "fusions", nullable = true)
	private String fusions;
	/**
	 * The value to represent if write in is allowed.
	 */
	@Column(name = "write_in", nullable = false)
	private Integer writeIn;
	/**
	 * The attribute for this question.
	 */
	@OneToOne(optional = false, cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinColumn(name = "attribute_id", nullable = false)
	private Attribute attribute;
	/**
	 * The blank attribute for this question.
	 */
	@OneToOne(optional = false, cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinColumn(name = "blank_attribute_id", nullable = false)
	private Attribute blankAttribute;
	/**
	 * The write in attribute for this question.
	 */
	@OneToOne(optional = false, cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinColumn(name = "write_in_attribute_id", nullable = false)
	private Attribute writeInAttribute;
	/**
	 * The contest.
	 */
	@ManyToOne(optional = false)
	@JoinColumn(name = "contest_id", nullable = false)
	private Contest contest;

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
	 * Gets the max.
	 *
	 * @return the max.
	 */
	public Integer getMax() {
		return max;
	}

	/**
	 * Sets the max.
	 *
	 * @param max the max to set.
	 */
	public void setMax(final Integer max) {
		this.max = max;
	}

	/**
	 * Gets the min
	 *
	 * @return the min.
	 */
	public Integer getMin() {
		return min;
	}

	/**
	 * Sets the min.
	 *
	 * @param min the min to set.
	 */
	public void setMin(final Integer min) {
		this.min = min;
	}

	/**
	 * Gets the accumulation.
	 *
	 * @return the accumulation.
	 */
	public Integer getAccumulation() {
		return accumulation;
	}

	/**
	 * Sets the accumulation.
	 *
	 * @param accumulation the accumulation to set.
	 */
	public void setAccumulation(final Integer accumulation) {
		this.accumulation = accumulation;
	}

	/**
	 * Gets the writeIn
	 *
	 * @return the writeIn.
	 */
	public Integer getWriteIn() {
		return writeIn;
	}

	/**
	 * Sets the writeIn
	 *
	 * @param writeIn the writeIn to set.
	 */
	public void setWriteIn(final Integer writeIn) {
		this.writeIn = writeIn;
	}

	/**
	 * Gets the attribute.
	 *
	 * @return the attribute.
	 */
	public Attribute getAttribute() {
		return attribute;
	}

	/**
	 * Sets the attribute.
	 *
	 * @param attribute the attribute to set.
	 */
	public void setAttribute(final Attribute attribute) {
		this.attribute = attribute;
	}

	public Attribute getWriteInAttribute() {
		return writeInAttribute;
	}

	public void setWriteInAttribute(final Attribute writeInAttribute) {
		this.writeInAttribute = writeInAttribute;
	}

	/**
	 * Gets the blank attribute.
	 *
	 * @return the blankAttribute.
	 */
	public Attribute getBlankAttribute() {
		return blankAttribute;
	}

	/**
	 * Sets the blankAttribute.
	 *
	 * @param blankAttribute the blankAttribute to set.
	 */
	public void setBlankAttribute(final Attribute blankAttribute) {
		this.blankAttribute = blankAttribute;
	}

	/**
	 * Gets the contest.
	 *
	 * @return the contest.
	 */
	public Contest getContest() {
		return contest;
	}

	/**
	 * Sets the contest.
	 *
	 * @param contest the contest to set.
	 */
	public void setContest(final Contest contest) {
		this.contest = contest;
	}

	/**
	 * Gets the language tag.
	 *
	 * @return the languageTag
	 */
	@Override
	public String getLanguageTag() {
		return languageTag;
	}

	/**
	 * Sets the language tag.
	 *
	 * @param languageTag the languageTag to set
	 */
	@Override
	public void setLanguageTag(final String languageTag) {
		this.languageTag = languageTag;
	}

	public Set<Option> getOptions() {
		return options;
	}

	public void addOptions(final Set<Option> options) {
		this.options.addAll(options);
	}

	public String getFusions() {
		return fusions;
	}

	public void setFusions(final String fusions) {
		this.fusions = fusions;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final Question other = (Question) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
