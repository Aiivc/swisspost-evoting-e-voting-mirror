/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class VotingCardSetExportResource.
 */
public class VotingCardSetExportResource implements Comparable<VotingCardSetExportResource> {

	/**
	 * The voting card set id.
	 */
	private String id;

	/**
	 * The default title.
	 */
	private String defaultTitle;

	/**
	 * The default description.
	 */
	private String defaultDescription;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The number of voting cards to generate.
	 */
	private Integer numberOfVotingCardsToGenerate;

	/**
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * The ballot box.
	 */
	private ResourceId ballotBox;

	/**
	 * The choice codes encryption key.
	 */
	private String choiceCodesEncryptionKey;

	/**
	 * The verification card set id.
	 */
	private String verificationCardSetId;

	/**
	 * The status.
	 */
	private Status status;

	/**
	 * Gets the voting card set id.
	 *
	 * @return the votingCardSetId
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the voting card set id.
	 *
	 * @param votingCardSetId the votingCardSetId to set
	 */
	public void setId(final String votingCardSetId) {
		id = votingCardSetId;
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
	 * Gets the number of voting cards to generate.
	 *
	 * @return the numberOfVotingCardsToGenerate
	 */
	public Integer getNumberOfVotingCardsToGenerate() {
		return numberOfVotingCardsToGenerate;
	}

	/**
	 * Sets the number of voting cards to generate.
	 *
	 * @param numberOfVotingCardsToGenerate the numberOfVotingCardsToGenerate to set
	 */
	public void setNumberOfVotingCardsToGenerate(final Integer numberOfVotingCardsToGenerate) {
		this.numberOfVotingCardsToGenerate = numberOfVotingCardsToGenerate;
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
	 * Gets the ballot box.
	 *
	 * @return the ballotBox
	 */
	public ResourceId getBallotBox() {
		if (ballotBox == null) {
			ballotBox = new ResourceId();
		}
		return ballotBox;
	}

	/**
	 * Gets the status
	 *
	 * @return the status
	 */
	public Status getStatus() {
		return status;
	}

	/**
	 * Sets the status
	 *
	 * @param status the status to set
	 */
	public void setStatus(final Status status) {
		this.status = status;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final VotingCardSetExportResource other) {
		final String otherOrderInt = other.getDefaultTitle();
		final String thisOrderInt = getDefaultTitle();
		return thisOrderInt.compareTo(otherOrderInt);
	}

	/**
	 * Gets the choice codes encryption key.
	 *
	 * @return the choice codes encryption key.
	 */
	public String getChoiceCodesEncryptionKey() {
		return choiceCodesEncryptionKey;
	}

	/**
	 * Sets the choice codes encryption key.
	 *
	 * @param choiceCodesEncryptionKey the choice codes encryption key to set.
	 */
	public void setChoiceCodesEncryptionKey(final String choiceCodesEncryptionKey) {
		this.choiceCodesEncryptionKey = choiceCodesEncryptionKey;
	}

	/**
	 * Gets the verification card set id.
	 *
	 * @return the verification card set id.
	 */
	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	/**
	 * Sets the verification card set id.
	 *
	 * @param verificationCardSetId the verification card set id to set.
	 */
	public void setVerificationCardSetId(final String verificationCardSetId) {
		this.verificationCardSetId = verificationCardSetId;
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
			final VotingCardSetExportResource other = (VotingCardSetExportResource) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
