/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class VotingCardSetImport.
 */
public class VotingCardSetImport {

	/**
	 * The entity id.
	 */
	private String entityId;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The description.
	 */
	private String description;

	/**
	 * The number of voting cards to generate.
	 */
	private String numberOfVotingCardsToGenerate;

	/**
	 * The ballot box.
	 */
	private ImportedObjectRelation ballotBox;

	/**
	 * Gets the alias.
	 *
	 * @return Returns the alias.
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias The alias to set.
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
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
	 * Gets the number of voting cards to generate.
	 *
	 * @return Returns the numberOfVotingCardsToGenerate.
	 */
	public String getNumberOfVotingCardsToGenerate() {
		return numberOfVotingCardsToGenerate;
	}

	/**
	 * Sets the number of voting cards to generate.
	 *
	 * @param numberOfVotingCardsToGenerate The numberOfVotingCardsToGenerate to set.
	 */
	public void setNumberOfVotingCardsToGenerate(final String numberOfVotingCardsToGenerate) {
		this.numberOfVotingCardsToGenerate = numberOfVotingCardsToGenerate;
	}

	/**
	 * Gets the ballot box.
	 *
	 * @return Returns the ballotBox.
	 */
	public ImportedObjectRelation getBallotBox() {
		return ballotBox;
	}

	/**
	 * Sets the ballot box.
	 *
	 * @param ballotBox The ballotBox to set.
	 */
	public void setBallotBox(final ImportedObjectRelation ballotBox) {
		this.ballotBox = ballotBox;
	}

	/**
	 * Gets the entity id.
	 *
	 * @return Returns the entityId.
	 */
	public String getEntityId() {
		return entityId;
	}

	/**
	 * Sets the entity id.
	 *
	 * @param entityId The entityId to set.
	 */
	public void setEntityId(final String entityId) {
		this.entityId = entityId;
	}
}
