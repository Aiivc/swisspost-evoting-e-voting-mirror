/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.math.BigInteger;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;

/**
 * The Interface ContestRepository.
 */
public interface RepresentationRepository extends JpaRepository<Representation, BigInteger> {

	/**
	 * Find first free representation per election event.
	 *
	 * @param electionEvent the election event
	 * @return the page
	 */
	@Query(value = "SELECT r from Representation r where " + "r.primaryKey.encryptionParametersId = :encryptionParametersId "
			+ "and concat(r.primaryKey.id, r.primaryKey.encryptionParametersId) not in "
			+ "	(select concat(er.primaryKey.representation.primaryKey.id, er.primaryKey.representation.primaryKey.encryptionParametersId)"
			+ "		from ElectionRepresentation er where er.primaryKey.electionEvent= :electionEvent) "
			+ "and r.primaryKey.id > :encryptionParameterG order by r.primaryKey.id asc")
	List<Representation> findLowestAvailableRepresentationByElectionEvent(
			@Param("electionEvent")
					ElectionEvent electionEvent,
			@Param("encryptionParametersId")
					String encryptionParametersId,
			@Param("encryptionParameterG")
					BigInteger encryptionParameterG, Pageable pageable);
}

