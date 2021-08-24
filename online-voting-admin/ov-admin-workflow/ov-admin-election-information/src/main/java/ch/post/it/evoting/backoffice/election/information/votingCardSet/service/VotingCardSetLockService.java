/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;

/**
 * The Interface VotingCardSetLockService.
 */
public interface VotingCardSetLockService {

	/**
	 * Lock voting card sets.
	 *
	 * @param electionEventId      the election event id
	 * @param votingCardSetsToLock the voting card sets to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockVotingCardSets(final String electionEventId, List<String> votingCardSetsToLock);

	/**
	 * Unlock voting card sets.
	 *
	 * @param electionEventId      the election event id
	 * @param votingCardSetsToLock the voting card sets to lock
	 * @return the unlock entities response
	 */
	UnlockEntitiesResponse unlockVotingCardSets(String electionEventId, List<String> votingCardSetsToLock);
}
