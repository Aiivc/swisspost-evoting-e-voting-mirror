/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.votingserver.cardmanagementapi.UsedVotingCardDTO;

@Repository
@Transactional(readOnly = true)
public interface VerificationCardRepository extends CrudRepository<VerificationCardEntity, String> {

	Optional<VerificationCardEntity> findByVotingCardId(final String votingCardId);

	@Query("select new ch.post.it.evoting.votingserver.cardmanagementapi.UsedVotingCardDTO("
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
			+ "and ((cast(:fromLocalDateTime as date) is null) or vcst.stateDate >= :fromLocalDateTime)")
	List<UsedVotingCardDTO> findAllUsedByElectionEventIdAndFromLocalDateTime(
			@Param("electionEventId")
			final String electionEventId,
			@Param("fromLocalDateTime")
			final LocalDateTime fromLocalDateTime);

	Optional<VerificationCardEntity> findByCredentialId(final String credentialId);

	@Query("select v from VerificationCardEntity v where v.votingCardId LIKE ?1%")
	List<VerificationCardEntity> findAllByContainingPartialId(final String partialVotingCardId);

	@Query("select count(v) from VerificationCardEntity v where v.votingCardId LIKE ?1%")
	long countAllByPartialVotingCardId(final String partialVotingCardId);

}
