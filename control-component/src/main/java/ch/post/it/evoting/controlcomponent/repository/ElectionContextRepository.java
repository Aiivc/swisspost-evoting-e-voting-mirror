/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.ElectionContextEntity;

@Repository
@Transactional(readOnly = true)
public interface ElectionContextRepository extends CrudRepository<ElectionContextEntity, String> {
}
