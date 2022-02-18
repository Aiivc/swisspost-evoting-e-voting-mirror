/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.bean;

/**
 * The Class BoardMember.
 */
public class BoardMember {

	/**
	 * The name.
	 */
	private String memberName;

	/**
	 * The order.
	 */
	private Integer order;

	/**
	 * Gets the order.
	 *
	 * @return Returns the order.
	 */
	public Integer getOrder() {
		return order;
	}

	/**
	 * Sets the order.
	 *
	 * @param order The order to set.
	 */
	public void setOrder(final Integer order) {
		this.order = order;
	}

	/**
	 * Gets the member name.
	 *
	 * @return Returns the memberName.
	 */
	public String getMemberName() {
		return memberName;
	}

	/**
	 * Sets the member name.
	 *
	 * @param memberName The memberName to set.
	 */
	public void setMemberName(final String memberName) {
		this.memberName = memberName;
	}
}
