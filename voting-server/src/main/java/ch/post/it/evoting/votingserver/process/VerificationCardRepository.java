/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.votingserver.process.votingcardmanagement.UsedVotingCardDto;

@Repository
@Transactional(readOnly = true)
public interface VerificationCardRepository extends CrudRepository<VerificationCardEntity, String> {

	Optional<VerificationCardEntity> findByVotingCardId(final String votingCardId);

	@Query("select new ch.post.it.evoting.votingserver.process.votingcardmanagement.UsedVotingCardDto("
			+ "vc.verificationCardSetEntity.electionEventEntity.electionEventId, "
			+ "vc.verificationCardSetEntity.verificationCardSetId, "
			+ "vc.verificationCardId, "
			+ "vc.votingCardId, "
			+ "vcst.state, "
			+ "vcst.stateDate) "
			+ "from VerificationCardStateEntity vcst "
			+ "join VerificationCardEntity vc on vcst.verificationCardId = vc.verificationCardId "
			+ "where vc.verificationCardSetEntity.electionEventEntity.electionEventId like :electionEventId% "
			+ "and vcst.state <> ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardState.INITIAL "
			+ "and ((cast(:usageDateTime as date) is null) or vcst.stateDate >= :usageDateTime)")
	List<UsedVotingCardDto> findAllUsedByElectionEventIdAndSinceUsageDateTime(
			@Param("electionEventId")
			final String electionEventId,
			@Param("usageDateTime")
			final LocalDateTime usageDateTime);

	Optional<VerificationCardEntity> findByCredentialId(final String credentialId);

	@Query("select count(vc) from VerificationCardEntity vc "
			+ "where vc.votingCardId like concat(:partialVotingCardId, '%') "
			+ "and vc.verificationCardSetEntity.electionEventEntity.electionEventId in :electionEventIds")
	long countAllByVotingCardIdStartsWithAndElectionEventIdIn(
			@Param("partialVotingCardId")
			final String partialVotingCardId,
			@Param("electionEventIds")
			final Collection<String> electionEventIds);

	@Query("select vc from VerificationCardEntity vc "
			+ "where vc.votingCardId like concat(:partialVotingCardId, '%') "
			+ "and vc.verificationCardSetEntity.electionEventEntity.electionEventId in :electionEventIds "
			+ "order by vc.votingCardId asc")
	List<VerificationCardEntity> findByVotingCardIdStartsWithAndElectionEventIdIn(
			@Param("partialVotingCardId")
			final String partialVotingCardId,
			@Param("electionEventIds")
			final Collection<String> electionEventIds,
			final Limit limit);

}
