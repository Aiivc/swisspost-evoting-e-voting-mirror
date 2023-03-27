/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.configuration.setupvoting;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoterAuthenticationDataRepository extends CrudRepository<VoterAuthenticationDataEntity, Long> {

	Optional<VoterAuthenticationDataEntity> findByElectionEventIdAndCredentialId(final String electionEventId, final String credentialId);

}
