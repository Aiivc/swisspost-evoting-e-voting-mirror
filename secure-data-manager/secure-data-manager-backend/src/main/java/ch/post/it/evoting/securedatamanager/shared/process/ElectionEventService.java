/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * This is a service for handling election event entities.
 */
@Service
public class ElectionEventService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventService.class);

	private final ElectionEventRepository electionEventRepository;

	public ElectionEventService(final ElectionEventRepository electionEventRepository) {
		this.electionEventRepository = electionEventRepository;
	}

	public boolean exists(final String electionEventId) {
		validateUUID(electionEventId);

		return electionEventRepository.existsById(electionEventId);
	}

	@Cacheable(value = "electionEvent", unless = "#result == null")
	public String findElectionEventId() {

		final ImmutableList<ElectionEventEntity> electionEventEntities = ImmutableList.from(electionEventRepository.findAll());

		if (electionEventEntities.isEmpty()) {
			return null;
		}
		if (electionEventEntities.size() > 1) {
			throw new IllegalStateException("More than one election event is available in the database.");
		}

		final String electionEventId = electionEventEntities.get(0).getElectionEventId();
		return validateUUID(electionEventId);
	}

	/**
	 * Updates the election event with the generated encryption group.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param encryptionGroup the {@link GqGroup} to update the election event with. Must be non-null.
	 * @throws NullPointerException      if any parameter is {@code null}.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public void saveEncryptionGroup(final String electionEventId, final GqGroup encryptionGroup) {
		validateUUID(electionEventId);
		checkNotNull(encryptionGroup);

		final ElectionEventEntity electionEventEntity = electionEventRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException("No election event found. [electionEventId: %s]".formatted(electionEventId)));
		electionEventEntity.setEncryptionGroup(encryptionGroup);

		electionEventRepository.save(electionEventEntity);
		LOGGER.debug("Encryption group saved for election event. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Gets all the {@link GqGroup}s.
	 *
	 * @return all Gq groups currently saved in the database.
	 */
	public ImmutableList<GqGroup> getAllGqGroups() {
		return electionEventRepository.findAll().stream()
				.map(ElectionEventEntity::getEncryptionGroup)
				.collect(ImmutableList.toImmutableList());
	}

}
