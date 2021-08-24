/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Interface ElectionEventRepository.
 */
@Repository
public interface ElectionEventRepository extends JpaRepository<ElectionEvent, String> {

	/**
	 * Find by tenant.
	 *
	 * @param tenant the tenant
	 * @return the list
	 */
	List<ElectionEvent> findByTenant(Tenant tenant);

	/**
	 * Find not bound to administration authority election events.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param excludedElectionEventIds  the excluded election event ids
	 * @param pageable                  the pageable
	 * @return the page
	 */
	@Query("select ee from ElectionEvent ee "
			+ "where (ee.administrationAuthority.id is null or ee.administrationAuthority.id = :administrationAuthorityId) "
			+ "and ee.id not in (:excludedElectionEventIds)")
	Page<ElectionEvent> findNotBoundToAdministrationAuthorityElectionEvents(
			@Param("administrationAuthorityId")
					String administrationAuthorityId,
			@Param("excludedElectionEventIds")
					List<String> excludedElectionEventIds, Pageable pageable);

	/**
	 * Find not bound to administration authority election events.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param pageable                  the pageable
	 * @return the page
	 */
	@Query("select ee from ElectionEvent ee "
			+ "where (ee.administrationAuthority.id is null or ee.administrationAuthority.id = :administrationAuthorityId) ")
	Page<ElectionEvent> findNotBoundToAdministrationAuthorityElectionEvents(
			@Param("administrationAuthorityId")
					String administrationAuthorityId, Pageable pageable);

	/**
	 * Find election event ids.
	 *
	 * @return the list
	 */
	@Query("select ee.id from ElectionEvent ee")
	List<String> findElectionEventIds();

}
