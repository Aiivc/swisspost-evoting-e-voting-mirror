/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;

/**
 * The Interface ElectionEventSettingsRepository.
 */
@Repository
public interface ElectionEventSettingsRepository extends JpaRepository<ElectionEventSettings, String> {
}
