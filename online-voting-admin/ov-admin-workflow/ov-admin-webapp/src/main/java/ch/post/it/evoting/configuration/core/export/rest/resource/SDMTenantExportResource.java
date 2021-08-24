/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import java.util.List;

import ch.post.it.evoting.configuration.core.export.rest.resource.translation.TranslationExportResource;

/**
 * The Class SDMTenantExportResource.
 */
public class SDMTenantExportResource {

	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The tenant.
	 */
	private TenantExportResource tenant;

	/**
	 * The election events.
	 */
	private List<ElectionEventExportResource> electionEvents;

	/**
	 * The settings.
	 */
	private List<SettingsExportResource> settings;

	/**
	 * The ballots.
	 */
	private List<BallotExportResource> ballots;

	/**
	 * The ballot boxes.
	 */
	private List<BallotBoxExportResource> ballotBoxes;

	/**
	 * The voting card sets.
	 */
	private List<VotingCardSetExportResource> votingCardSets;

	/**
	 * The electoral authorities.
	 */
	private List<ElectoralAuthorityExportResource> electoralAuthorities;

	/**
	 * The administration authorities.
	 */
	private List<AdministrationAuthorityExportResource> administrationAuthorities;

	/**
	 * The translations.
	 */
	private List<TranslationExportResource> translations;

	/**
	 * Gets the resource type.
	 *
	 * @return the resourceType
	 */
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * Sets the resource type.
	 *
	 * @param resourceType the resourceType to set
	 */
	public void setResourceType(final String resourceType) {
		this.resourceType = resourceType;
	}

	/**
	 * Gets the tenant.
	 *
	 * @return the tenant
	 */
	public TenantExportResource getTenant() {
		return tenant;
	}

	/**
	 * Sets the tenant.
	 *
	 * @param tenant the tenant to set
	 */
	public void setTenant(final TenantExportResource tenant) {
		this.tenant = tenant;
	}

	/**
	 * Gets the election events.
	 *
	 * @return the electionEvents
	 */
	public List<ElectionEventExportResource> getElectionEvents() {
		return electionEvents;
	}

	/**
	 * Sets the election events.
	 *
	 * @param electionEvents the electionEvents to set
	 */
	public void setElectionEvents(final List<ElectionEventExportResource> electionEvents) {
		this.electionEvents = electionEvents;
	}

	/**
	 * Gets the settings.
	 *
	 * @return the settings
	 */
	public List<SettingsExportResource> getSettings() {
		return settings;
	}

	/**
	 * Sets the settings.
	 *
	 * @param settings the settings to set
	 */
	public void setSettings(final List<SettingsExportResource> settings) {
		this.settings = settings;
	}

	/**
	 * Gets the ballots.
	 *
	 * @return the ballots
	 */
	public List<BallotExportResource> getBallots() {
		return ballots;
	}

	/**
	 * Sets the ballots.
	 *
	 * @param ballots the ballots to set
	 */
	public void setBallots(final List<BallotExportResource> ballots) {
		this.ballots = ballots;
	}

	/**
	 * Gets the ballotBoxes.
	 *
	 * @return the ballotBoxes
	 */
	public List<BallotBoxExportResource> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * Sets the ballotBoxes.
	 *
	 * @param ballotBoxes the ballotBoxes to set
	 */
	public void setBallotBoxes(final List<BallotBoxExportResource> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @return the votingCardSets
	 */
	public List<VotingCardSetExportResource> getVotingCardSets() {
		return votingCardSets;
	}

	/**
	 * Sets the voting card sets.
	 *
	 * @param votingCardSets the votingCardSets to set
	 */
	public void setVotingCardSets(final List<VotingCardSetExportResource> votingCardSets) {
		this.votingCardSets = votingCardSets;
	}

	/**
	 * Gets the electoral authorities.
	 *
	 * @return the electoralAuthorities
	 */
	public List<ElectoralAuthorityExportResource> getElectoralAuthorities() {
		return electoralAuthorities;
	}

	/**
	 * Sets the electoral authorities.
	 *
	 * @param electoralAuthorities the electoralAuthorities to set
	 */
	public void setElectoralAuthorities(final List<ElectoralAuthorityExportResource> electoralAuthorities) {
		this.electoralAuthorities = electoralAuthorities;
	}

	/**
	 * Gets the administration authorities.
	 *
	 * @return the administrationAuthorities
	 */
	public List<AdministrationAuthorityExportResource> getAdministrationAuthorities() {
		return administrationAuthorities;
	}

	/**
	 * Sets the administration authorities.
	 *
	 * @param administrationAuthorities the administrationAuthorities to set
	 */
	public void setAdministrationAuthorities(List<AdministrationAuthorityExportResource> administrationAuthorities) {
		this.administrationAuthorities = administrationAuthorities;
	}

	/**
	 * Gets the translations.
	 *
	 * @return the translations
	 */
	public List<TranslationExportResource> getTranslations() {
		return translations;
	}

	/**
	 * Sets the translations.
	 *
	 * @param translations the translations to set
	 */
	public void setTranslations(final List<TranslationExportResource> translations) {
		this.translations = translations;
	}

}
