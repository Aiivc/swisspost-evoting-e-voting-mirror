/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Class ExportData.
 */
public class ExportData {

	/**
	 * The ballot bundles.
	 */
	private final List<BallotBundle> ballotBundles = new ArrayList<BallotBundle>();
	/**
	 * The ballot boxes.
	 */
	private final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
	/**
	 * The voting card sets.
	 */
	private final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
	/**
	 * The electoral authorities.
	 */
	private final List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
	/**
	 * The administration authorities.
	 */
	private final List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();
	/**
	 * The translations.
	 */
	private final List<Translatable> translations = new ArrayList<Translatable>();
	/**
	 * The tenant.
	 */
	private Tenant tenant;
	/**
	 * The election events.
	 */
	private List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the tenant.
	 *
	 * @return the tenant
	 */
	public Tenant getTenant() {
		return tenant;
	}

	/**
	 * Sets the tenant.
	 *
	 * @param tenant the new tenant
	 */
	public void setTenant(final Tenant tenant) {
		this.tenant = tenant;
	}

	/**
	 * Gets the election events.
	 *
	 * @return the election events
	 */
	public List<ElectionEvent> getElectionEvents() {
		return electionEvents;
	}

	/**
	 * Sets the election events.
	 *
	 * @param electionEvents the new election events
	 */
	public void setElectionEvents(final List<ElectionEvent> electionEvents) {
		this.electionEvents = electionEvents;
	}

	/**
	 * Gets the ballot bundles.
	 *
	 * @return the ballot bundles
	 */
	public List<BallotBundle> getBallotBundles() {
		return ballotBundles;
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @return the ballot boxes
	 */
	public List<BallotBox> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @return the voting card sets
	 */
	public List<VotingCardSet> getVotingCardSets() {
		return votingCardSets;
	}

	/**
	 * Gets the electoral authorities.
	 *
	 * @return the electoral authorities
	 */
	public List<ElectoralAuthority> getElectoralAuthorities() {
		return electoralAuthorities;
	}

	/**
	 * Gets the administration authorities.
	 *
	 * @return the administrationAuthorities
	 */
	public List<AdministrationAuthority> getAdministrationAuthorities() {
		return administrationAuthorities;
	}

	/**
	 * Gets the translations.
	 *
	 * @return the translations
	 */
	public List<Translatable> getTranslations() {
		return translations;
	}

	/**
	 * Gets the errors.
	 *
	 * @return the errors
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

	/**
	 * Sets the errors.
	 *
	 * @param errors the new errors
	 */
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}
}
