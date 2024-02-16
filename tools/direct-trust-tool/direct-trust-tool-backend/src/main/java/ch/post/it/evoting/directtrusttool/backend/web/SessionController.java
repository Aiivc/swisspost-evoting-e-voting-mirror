/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.web;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.directtrusttool.backend.RouteConstants;
import ch.post.it.evoting.directtrusttool.backend.process.Phase;
import ch.post.it.evoting.directtrusttool.backend.process.SessionService;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/session")
public class SessionController {

	private final SessionService sessionService;

	public SessionController(final SessionService sessionService) {
		this.sessionService = sessionService;
	}

	@PostMapping(value = "")
	public String createSession() {
		return sessionService.createNewSession();
	}

	@GetMapping(value = "{sessionId}", produces = "application/json")
	public Phase sessionPhase(
			@PathVariable
			final String sessionId) {
		return sessionService.getSessionPhase(sessionId);
	}

	@DeleteMapping(value = "{sessionId}")
	public void deleteSession(
			@PathVariable
			final String sessionId) {
		sessionService.deleteSession(sessionId);
	}
}
