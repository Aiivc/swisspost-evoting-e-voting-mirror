/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.Tenant;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.TenantService;

/**
 * Service to manage the election event.
 */
@Service
public class ElectionEventService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventService.class);

	private final ContextHolder contextHolder;
	private final TenantService tenantService;
	private final ElectionEventRepository electionEventRepository;
	private final ElectionEventStateRepository electionEventStateRepository;

	public ElectionEventService(
			final ContextHolder contextHolder,
			final TenantService tenantService,
			final ElectionEventRepository electionEventRepository,
			final ElectionEventStateRepository electionEventStateRepository) {
		this.contextHolder = contextHolder;
		this.tenantService = tenantService;
		this.electionEventRepository = electionEventRepository;
		this.electionEventStateRepository = electionEventStateRepository;
	}

	/**
	 * Saves the election event and its associated initial state ({@link ElectionEventState#INITIAL}).
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param encryptionGroup the encryption group of the election event. Must be non-null.
	 * @return the newly saved election event entity.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	@Transactional
	public ElectionEventEntity save(final String electionEventId, final GqGroup encryptionGroup) {
		validateUUID(electionEventId);
		checkNotNull(encryptionGroup);

		final ElectionEventEntity entityToSave = new ElectionEventEntity(electionEventId, encryptionGroup);
		electionEventRepository.save(entityToSave);
		LOGGER.debug("Saved election event. [electionEventId: {}]", electionEventId);

		final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity(entityToSave);
		electionEventStateRepository.save(electionEventStateEntity);
		LOGGER.debug("Saved election event initial state. [electionEventId: {}]", electionEventId);

		return entityToSave;
	}

	/**
	 * Checks the existence of the election event for the given {@code electionEventId}.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the election event exists, {@code false} otherwise.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public boolean exists(final String electionEventId) {
		validateUUID(electionEventId);

		final boolean exists = electionEventRepository.existsById(electionEventId);
		LOGGER.debug("Checked election event existence. [electionEventId: {}]", electionEventId);

		return exists;
	}

	/**
	 * Gets the election event entity for the given {@code electionEventId}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the election event entity.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public ElectionEventEntity getElectionEventEntity(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventEntity electionEventEntity = electionEventRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(String.format("Election event not found. [electionEventId: %s]", electionEventId)));
		LOGGER.debug("Retrieved election event entity. [electionEventId: {}]", electionEventId);

		return electionEventEntity;
	}

	/**
	 * Gets the encryption group of the election event for the given {@code electionEventId}. The result of this method is cached.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the encryption group of the election event.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	@Cacheable("gqGroups")
	public GqGroup getEncryptionGroup(final String electionEventId) {
		validateUUID(electionEventId);

		return getElectionEventEntity(electionEventId).getEncryptionGroup();
	}

	public ImmutableList<GqGroup> getAllGqGroups() {
		return electionEventRepository.findAll().stream()
				.map(ElectionEventEntity::getEncryptionGroup)
				.collect(ImmutableList.toImmutableList());
	}

	/**
	 * Counts the number of {@link GqGroup} in the database.
	 * <p>
	 * Since there is 1-1 mapping between election events and groups, it is enough to count the number of election events.
	 *
	 * @return the number of {@code GqGroup}.
	 */
	public long countGqGroups() {
		return electionEventRepository.count();
	}

	/**
	 * Verifies that no election event with the same id already exists for any other tenant.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public void verifyElectionEventIdUniqueness(final String electionEventId) {
		validateUUID(electionEventId);

		final String currentTenantId = contextHolder.getValue(TENANT_ID);
		for (final Tenant tenant : tenantService.getTenants()) {
			if (tenant.id().equals(currentTenantId)) {
				continue; // For the current tenant, the election event id uniqueness is enforced by the ELECTION_EVENT primary key.
			}
			final JdbcTemplate jdbc = new JdbcTemplate(tenant.dataSource());
			final Integer count = jdbc.queryForObject("select count(*) from ELECTION_EVENT where ELECTION_EVENT_ID = ?", Integer.class,
					electionEventId);

			checkState(count != null && count == 0,
					"An election event with the same id already exists for another tenant. [electionEventId: %s, tenantId: %s]",
					electionEventId, tenant.id());
		}
	}

}
