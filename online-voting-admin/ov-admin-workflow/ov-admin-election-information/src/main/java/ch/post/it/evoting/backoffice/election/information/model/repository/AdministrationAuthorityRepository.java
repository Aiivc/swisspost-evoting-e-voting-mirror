/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Interface AdministrationAuthorityRepository.
 */
public interface AdministrationAuthorityRepository extends JpaRepository<AdministrationAuthority, String> {

	/**
	 * Find by tenant.
	 *
	 * @param tenant the tenant
	 * @return the list
	 */
	List<AdministrationAuthority> findByTenant(Tenant tenant);

	/**
	 * Find administration authority ids.
	 *
	 * @return the list
	 */
	@Query("select aa.id from AdministrationAuthority aa")
	List<String> findAdministrationAuthorityIds();

}
