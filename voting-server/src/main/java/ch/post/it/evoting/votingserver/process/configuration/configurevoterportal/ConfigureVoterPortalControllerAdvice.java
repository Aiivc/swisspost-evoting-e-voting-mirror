/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.configurevoterportal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(assignableTypes = { ConfigureVoterPortalController.class })
public class ConfigureVoterPortalControllerAdvice {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigureVoterPortalControllerAdvice.class);

	/**
	 * Translates the database failure raised when two uploads race on the same election event. The loser fails at commit time, hence outside the
	 * service, so the conflict can only be reported here. Depending on the interleaving it fails either on the duplicate key of the configuration
	 * row or on the stale version of the election event state row. The advice is restricted to this controller to keep such a failure on any other
	 * endpoint a server error, as it would be a defect there.
	 *
	 * @param serverHttpRequest the request being processed.
	 * @param exception         the database failure raised by the losing transaction.
	 * @return a conflict response with an empty body.
	 */
	@ExceptionHandler(value = { DataIntegrityViolationException.class, OptimisticLockingFailureException.class })
	public ResponseEntity<Void> handleConcurrentModification(final ServerHttpRequest serverHttpRequest,
			final DataAccessException exception) {
		LOGGER.warn("Failed to process request. [request: {}, reason: {}]", serverHttpRequest.getURI(), exception.getMessage(), exception);

		return new ResponseEntity<>(HttpStatus.CONFLICT);
	}
}
