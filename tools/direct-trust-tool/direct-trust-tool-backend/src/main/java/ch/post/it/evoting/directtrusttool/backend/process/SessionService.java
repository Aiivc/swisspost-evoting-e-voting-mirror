/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.directtrusttool.backend.model.ComponentStorageRepository;

@Service
public class SessionService {
	private static final String SESSION_PHASE_KEY = "phase";

	private final ComponentStorageRepository componentStorageRepository;

	public SessionService(final ComponentStorageRepository componentStorageRepository) {
		this.componentStorageRepository = componentStorageRepository;
	}

	public String createNewSession() {
		return UUID.randomUUID().toString().replace("-", "");
	}

	public Phase getSessionPhase(final String sessionId) {
		validateUUID(sessionId);

		return Optional.ofNullable(componentStorageRepository.getGlobalStorageKey(sessionId, SESSION_PHASE_KEY))
				.map(Phase::valueOf)
				.orElse(Phase.GENERATE_KEYSTORE);
	}

	public void setPhase(final String sessionId, final Phase phase) {
		componentStorageRepository.putGlobalStorageKey(sessionId, SESSION_PHASE_KEY, phase.name());
	}

	public void deleteSession(final String sessionId) {
		componentStorageRepository.deleteStorage(sessionId);
	}
}
