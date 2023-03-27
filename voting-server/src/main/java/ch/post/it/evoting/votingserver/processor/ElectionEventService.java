/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Saves and retrieves the election event context.
 */
@Service
public class ElectionEventService {

	private final ObjectMapper objectMapper;
	private final ElectionEventRepository electionEventRepository;

	ElectionEventService(
			final ObjectMapper objectMapper,
			final ElectionEventRepository electionEventRepository) {
		this.electionEventRepository = electionEventRepository;
		this.objectMapper = objectMapper;
	}

	/**
	 * Saves the given election event.
	 *
	 * @param electionEventId the election event identifier. Must be non-null.
	 * @param encryptionGroup the G<sub>q</sub> group. Must be non-null.
	 * @return the election event encryption parameters entity that was saved.
	 */
	public ElectionEventEntity save(final String electionEventId, final GqGroup encryptionGroup) {
		checkNotNull(electionEventId);
		checkNotNull(encryptionGroup);

		final byte[] encryptionGroupBytes;
		try {
			encryptionGroupBytes = objectMapper.writeValueAsBytes(encryptionGroup);
		} catch (final JsonProcessingException e) {
			throw new IllegalArgumentException("Encryption group could not be deserialized.", e);
		}

		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionGroupBytes);
		return electionEventRepository.save(electionEventEntity);
	}

	/**
	 * Retrieves the election event entity for a given election event id.
	 *
	 * @param electionEventId the election event id.
	 * @return the election event context.
	 * @throws FailedValidationException if the {@code electionEventId} is invalid.
	 * @throws IllegalStateException     if no election event is found for the given id.
	 */
	@Transactional
	public ElectionEventEntity retrieveElectionEventEntity(final String electionEventId) {
		validateUUID(electionEventId);

		return electionEventRepository.findByElectionEventId(electionEventId)
				.orElseThrow(() -> new IllegalStateException(String.format("Election event not found. [electionEventId: %s]", electionEventId)));
	}

}
