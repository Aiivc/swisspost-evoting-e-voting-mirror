/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;

/**
 * The Interface ExtraDataTypeValueRepository.
 */
public interface ExtraDataTypeValueRepository extends JpaRepository<ExtraDataTypeValue, String> {

}
