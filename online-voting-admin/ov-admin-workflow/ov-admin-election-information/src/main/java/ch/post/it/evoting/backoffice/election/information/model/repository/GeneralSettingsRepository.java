/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;

/**
 * The Interface GeneralSettingsRepository.
 */
public interface GeneralSettingsRepository extends JpaRepository<GeneralSettings, String> {

}
