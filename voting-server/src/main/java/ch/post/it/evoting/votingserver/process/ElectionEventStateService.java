/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet.toImmutableSet;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
public class ElectionEventStateService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventStateService.class);

	private final ElectionEventStateRepository electionEventStateRepository;

	public ElectionEventStateService(final ElectionEventStateRepository electionEventStateRepository) {
		this.electionEventStateRepository = electionEventStateRepository;
	}

	/**
	 * Retrieves the state of the given election event.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the current state of the election event.
	 * @throws NullPointerException      if the {@code electionEventId} is null.
	 * @throws FailedValidationException if the {@code electionEventId} is invalid.
	 * @throws IllegalStateException     if no state is found for the given election event id.
	 */
	public ElectionEventState getElectionEventState(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventState state = getElectionEventStateEntity(electionEventId).getState();
		LOGGER.debug("Retrieved election event state. [electionEventId: {}, state: {}]", electionEventId, state);

		return state;
	}

	/**
	 * Moves the given election event to a new state.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param newElectionEventState the state to move to. Must be non-null.
	 * @throws NullPointerException      if any input parameter is null.
	 * @throws FailedValidationException if the {@code electionEventId} is invalid.
	 * @throws IllegalStateException     if no state is found for the given election event id, or if the transition is not allowed.
	 */
	public void updateElectionEventState(final String electionEventId, final ElectionEventState newElectionEventState) {
		validateUUID(electionEventId);
		checkNotNull(newElectionEventState);

		final ElectionEventStateEntity electionEventStateEntity = getElectionEventStateEntity(electionEventId);
		final ElectionEventState currentState = electionEventStateEntity.getState();

		checkState(currentState.isTransitionValid(newElectionEventState),
				"Invalid state transition. [current: %s, next: %s]", currentState, newElectionEventState);

		electionEventStateEntity.setState(newElectionEventState);
		electionEventStateRepository.save(electionEventStateEntity);
		LOGGER.debug("Updated election event state. [electionEventId: {}, state: {}]", electionEventId, newElectionEventState);
	}

	/**
	 * Checks whether the setup of the given election event is complete.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return true if the election event is in the {@link ElectionEventState#CONFIGURED} state, false otherwise.
	 * @throws NullPointerException      if the {@code electionEventId} is null.
	 * @throws FailedValidationException if the {@code electionEventId} is invalid.
	 * @throws IllegalStateException     if no state is found for the given election event id.
	 */
	public boolean isConfigured(final String electionEventId) {
		validateUUID(electionEventId);

		return ElectionEventState.CONFIGURED.equals(getElectionEventStateEntity(electionEventId).getState());
	}

	/**
	 * Ensures that the given election event is still in the setup phase.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if the {@code electionEventId} is null.
	 * @throws FailedValidationException if the {@code electionEventId} is invalid.
	 * @throws IllegalStateException     if no state is found for the given election event id, or if the election event is no longer in the
	 *                                   {@link ElectionEventState#INITIAL} state.
	 */
	public void checkInSetupPhase(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventState state = getElectionEventStateEntity(electionEventId).getState();

		checkState(ElectionEventState.INITIAL.equals(state),
				"The election event is not in the setup phase. [electionEventId: %s, state: %s]", electionEventId, state);
	}

	/**
	 * Lists the election events whose setup is complete.
	 *
	 * @return the ids of the election events in the {@link ElectionEventState#CONFIGURED} state, empty if there is none.
	 */
	public ImmutableSet<String> getConfiguredElectionEventIds() {
		return electionEventStateRepository.findAllByState(ElectionEventState.CONFIGURED).stream()
				.map(ElectionEventStateEntity::getElectionEventId)
				.collect(toImmutableSet());
	}

	private ElectionEventStateEntity getElectionEventStateEntity(final String electionEventId) {
		return electionEventStateRepository.findById(electionEventId)
				.orElseThrow(
						() -> new IllegalStateException(String.format("Election event state not found. [electionEventId: %s]", electionEventId)));
	}

}
