/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.configurevoterportal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@DisplayName("ConfigureVoterPortalControllerAdvice calling")
class ConfigureVoterPortalControllerAdviceTest {

	private static ConfigureVoterPortalControllerAdvice configureVoterPortalControllerAdvice;
	private static ServerHttpRequest serverHttpRequest;

	@BeforeAll
	static void setupAll() {
		configureVoterPortalControllerAdvice = new ConfigureVoterPortalControllerAdvice();
		serverHttpRequest = MockServerHttpRequest.post("/api/v1/configuration/configurevoterportal/electionevent/id").build();
	}

	private static Stream<DataAccessException> concurrentModifications() {
		return Stream.of(
				new DataIntegrityViolationException("duplicate key value violates unique constraint"),
				new ObjectOptimisticLockingFailureException("Batch update returned unexpected row count", new RuntimeException()));
	}

	@ParameterizedTest
	@MethodSource("concurrentModifications")
	@DisplayName("handleConcurrentModification returns a conflict, so a concurrent upload is not reported as a server error")
	void handleConcurrentModificationReturnsConflict(final DataAccessException exception) {
		final ResponseEntity<Void> response = configureVoterPortalControllerAdvice.handleConcurrentModification(serverHttpRequest, exception);

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertNull(response.getBody());
	}
}
