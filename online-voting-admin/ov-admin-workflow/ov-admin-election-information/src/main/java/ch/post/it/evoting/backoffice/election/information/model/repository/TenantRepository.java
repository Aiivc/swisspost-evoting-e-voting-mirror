/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Interface TenantRepository.
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {
}
