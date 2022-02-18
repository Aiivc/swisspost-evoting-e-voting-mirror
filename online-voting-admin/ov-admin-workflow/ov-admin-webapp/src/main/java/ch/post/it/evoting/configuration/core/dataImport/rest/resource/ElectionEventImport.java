/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;

/**
 * The Class ElectionEventImport.
 */
public class ElectionEventImport {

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
	 * The date from.
	 */
	private String dateFrom;

	/**
	 * The date to.
	 */
	private String dateTo;

	/**
	 * The time zone.
	 */
	private String timeZone;

	/**
	 * The grace period.
	 */
	private String gracePeriod;

	/**
	 * The ballots.
	 */
	private List<BallotImport> ballots;

	/**
	 * The contests.
	 */
	private List<ContestImport> contests;

	/**
	 * The ballot boxes.
	 */
	private List<BallotBoxImport> ballotBoxes;

	/**
	 * The voting card sets.
	 */
	private List<VotingCardSetImport> votingCardSets;

	/**
	 * The electoral authorities.
	 */
	private List<ElectoralAuthorityImport> electoralAuthorities;

	/**
	 * The translations.
	 */
	private List<TranslationImport> translations;

	/**
	 * Gets the ballots.
	 *
	 * @return Returns the ballots.
	 */
	public List<BallotImport> getBallots() {
		return ballots;
	}

	/**
	 * Sets the ballots.
	 *
	 * @param ballots The ballots to set.
	 */
	public void setBallots(final List<BallotImport> ballots) {
		this.ballots = ballots;
	}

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
	 * Gets the date from.
	 *
	 * @return Returns the dateFrom.
	 */
	public String getDateFrom() {
		return dateFrom;
	}

	/**
	 * Sets the date from.
	 *
	 * @param dateFrom The dateFrom to set.
	 */
	public void setDateFrom(final String dateFrom) {
		this.dateFrom = dateFrom;
	}

	/**
	 * Gets the date to.
	 *
	 * @return Returns the dateTo.
	 */
	public String getDateTo() {
		return dateTo;
	}

	/**
	 * Sets the date to.
	 *
	 * @param dateTo The dateTo to set.
	 */
	public void setDateTo(final String dateTo) {
		this.dateTo = dateTo;
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @return Returns the votingCardSets.
	 */
	public List<VotingCardSetImport> getVotingCardSets() {
		return votingCardSets;
	}

	/**
	 * Sets the voting card sets.
	 *
	 * @param votingCardSets The votingCardSets to set.
	 */
	public void setVotingCardSets(final List<VotingCardSetImport> votingCardSets) {
		this.votingCardSets = votingCardSets;
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @return Returns the ballotBoxes.
	 */
	public List<BallotBoxImport> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * Sets the ballot boxes.
	 *
	 * @param ballotBoxes The ballotBoxes to set.
	 */
	public void setBallotBoxes(final List<BallotBoxImport> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
	}

	/**
	 * Gets the electoral authorities.
	 *
	 * @return Returns the electoralAuthorities.
	 */
	public List<ElectoralAuthorityImport> getElectoralAuthorities() {
		return electoralAuthorities;
	}

	/**
	 * Sets the electoral authorities.
	 *
	 * @param electoralAuthorities The electoralAuthorities to set.
	 */
	public void setElectoralAuthorities(final List<ElectoralAuthorityImport> electoralAuthorities) {
		this.electoralAuthorities = electoralAuthorities;
	}

	/**
	 * Gets the contests.
	 *
	 * @return Returns the contests.
	 */
	public List<ContestImport> getContests() {
		return contests;
	}

	/**
	 * Sets the contests.
	 *
	 * @param contests The contests to set.
	 */
	public void setContests(final List<ContestImport> contests) {
		this.contests = contests;
	}

	/**
	 * Gets the translations.
	 *
	 * @return Returns the translations.
	 */
	public List<TranslationImport> getTranslations() {
		return translations;
	}

	/**
	 * Sets the translations.
	 *
	 * @param translations The translations to set.
	 */
	public void setTranslations(final List<TranslationImport> translations) {
		this.translations = translations;
	}

	/**
	 * Gets the time zone.
	 *
	 * @return Returns the timeZone.
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * Sets the time zone.
	 *
	 * @param timeZone The timeZone to set.
	 */
	public void setTimeZone(final String timeZone) {
		this.timeZone = timeZone;
	}

	/**
	 * Gets the grace period.
	 *
	 * @return Returns the gracePeriod.
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets the grace period.
	 *
	 * @param gracePeriod The gracePeriod to set.
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}
}
