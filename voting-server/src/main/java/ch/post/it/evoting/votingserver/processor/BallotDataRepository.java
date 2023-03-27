/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BallotDataRepository extends CrudRepository<BallotDataEntity, String> {

	Optional<BallotDataEntity> findByElectionEventIdAndBallotId(final String electionEventId, final String ballotId);

}
