/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service.bean;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.model.entity.Option;

/**
 * The Class OptionBundle.
 */
public class OptionBundle implements Comparable<OptionBundle> {

	/**
	 * The option.
	 */
	private Option option;

	/**
	 * The attribute ids.
	 */
	private List<String> attributeIds;

	/**
	 * Gets the option.
	 *
	 * @return the option
	 */
	public Option getOption() {
		return option;
	}

	/**
	 * Sets the option.
	 *
	 * @param option the new option
	 */
	public void setOption(final Option option) {
		this.option = option;
	}

	/**
	 * Gets the attribute ids.
	 *
	 * @return the attribute ids
	 */
	public List<String> getAttributeIds() {
		return attributeIds;
	}

	/**
	 * Sets the attribute ids.
	 *
	 * @param attributeIds the new attribute ids
	 */
	public void setAttributeIds(final List<String> attributeIds) {
		this.attributeIds = attributeIds;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final OptionBundle other) {
		String otherOrderInt = other.option.getId();
		String thisOrderInt = getOption().getId();
		return thisOrderInt.compareTo(otherOrderInt);
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		int prime = 31;
		int result = 1;
		result = prime * result + ((option.getId() == null) ? 0 : option.getId().hashCode());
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
		} else if (option.getId() == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			OptionBundle other = (OptionBundle) obj;

			if (!option.getId().equals(other.option.getId())) {
				equals = false;
			}
		}

		return equals;
	}

}
