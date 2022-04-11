/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BallotBoxMappingRepository extends CrudRepository<BallotBoxMappingEntity, BallotBoxMappingPrimaryKey> {
}
