/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;

/**
 * The Interface AttributeRepository.
 */
public interface AttributeDataRepository extends JpaRepository<AttributeData, String> {

}
