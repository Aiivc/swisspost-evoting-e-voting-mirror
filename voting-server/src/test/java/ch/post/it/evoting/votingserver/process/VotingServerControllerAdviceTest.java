/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;

@DisplayName("VotingServerControllerAdvice calling")
class VotingServerControllerAdviceTest {

	private static VotingServerControllerAdvice votingServerControllerAdvice;
	private static ServerHttpRequest serverHttpRequest;

	@BeforeAll
	static void setupAll() {
		votingServerControllerAdvice = new VotingServerControllerAdvice();
		serverHttpRequest = MockServerHttpRequest.post("/api/v1/configuration/configurevoterportal/electionevent/id").build();
	}

	@Test
	@DisplayName("handleElectionEventAlreadyConfiguredException returns a conflict with an empty body")
	void handleElectionEventAlreadyConfiguredExceptionReturnsConflict() {
		final ResponseEntity<Void> response = votingServerControllerAdvice.handleElectionEventAlreadyConfiguredException(serverHttpRequest,
				new ElectionEventAlreadyConfiguredException("already configured"));

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertNull(response.getBody());
	}

	@Test
	@DisplayName("handleIllegalStateException returns a precondition failure, so an invalid payload stays distinguishable from a conflict")
	void handleIllegalStateExceptionReturnsPreconditionFailed() {
		final ResponseEntity<Void> response = votingServerControllerAdvice.handleIllegalStateException(serverHttpRequest,
				new IllegalStateException("not in the setup phase"));

		assertEquals(HttpStatus.PRECONDITION_FAILED, response.getStatusCode());
		assertNull(response.getBody());
	}
}
