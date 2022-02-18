/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Interface VotingCardSetLockProxy.
 */
public interface VotingCardSetLockProxy {

	/**
	 * Lock voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockVotingCardSets(final String electionEventId, final EntitiesToLock entitiesToLock);

	/**
	 * Lock all voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAllVotingCardSets(final String electionEventId);
}
