/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service;

/**
 * The Interface BindingsResolverService.
 */
public interface BindingsResolverService {

	/**
	 * Checks for the election event bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	boolean hasTheElectionEventBindings(final String id);

	/**
	 * Checks for the ballot bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	boolean hasTheBallotBindings(final String id);

	/**
	 * Checks for the ballot box bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	boolean hasTheBallotBoxBindings(final String id);

	/**
	 * Checks for the contest bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	boolean hasTheContestBindings(final String id);

	/**
	 * Checks for the electoral authority bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	boolean hasTheElectoralAuthorityBindings(final String id);

	/**
	 * Checks for the administration authority bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	boolean hasTheAdministrationAuthorityBindings(final String id);

}
