/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.cardmanagementapi;

import java.time.format.DateTimeParseException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.votingserver.process.VerificationCardNotFoundException;
import ch.post.it.evoting.votingserver.process.VotingCardDto;

@ControllerAdvice(assignableTypes = { VotingCardManagerController.class })
public class VotingCardManagerControllerAdvice {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardManagerControllerAdvice.class);

	@ExceptionHandler(value = { VerificationCardNotFoundException.class })
	public ResponseEntity<VotingCardDto> handleVerificationCardNotFoundException(final ServerHttpRequest serverRequest,
			final VerificationCardNotFoundException ex) {
		logDebug(serverRequest, ex);
		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(value = { IllegalStateException.class })
	public ResponseEntity<VotingCardDto> handleIllegalStateException(final ServerHttpRequest serverRequest,
			final IllegalStateException ex) {
		logDebug(serverRequest, ex);
		return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);
	}

	@ExceptionHandler(value = { DateTimeParseException.class })
	public ResponseEntity<ImmutableList<UsedVotingCardDTO>> handleDateTimeParseException(final ServerHttpRequest serverRequest,
			final DateTimeParseException ex) {
		logDebug(serverRequest, ex);
		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	private static void logDebug(final ServerHttpRequest serverRequest, final Exception ex) {
		LOGGER.debug("Failed to process request. [request: {}]", serverRequest.getURI(), ex);
	}
}
