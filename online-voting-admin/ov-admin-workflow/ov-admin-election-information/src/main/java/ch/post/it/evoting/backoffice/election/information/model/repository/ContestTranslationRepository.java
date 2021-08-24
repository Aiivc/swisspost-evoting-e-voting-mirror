/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;

/**
 * The Interface ContestTranslationRepository.
 */
@Repository
public interface ContestTranslationRepository extends JpaRepository<ContestTranslation, String> {

}
