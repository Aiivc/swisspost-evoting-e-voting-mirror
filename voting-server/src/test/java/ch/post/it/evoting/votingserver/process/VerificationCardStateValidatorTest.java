/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardState;
import ch.post.it.evoting.votingserver.process.voting.AuthenticationStep;
import ch.post.it.evoting.votingserver.process.voting.VerifyAuthenticationChallengeException;
import ch.post.it.evoting.votingserver.protocol.voting.authenticatevoter.VerifyAuthenticationChallengeOutput.VerifyAuthenticationChallengeStatus;

@DisplayName("VerificationCardStateValidator")
class VerificationCardStateValidatorTest {

	private static final String ERROR_TEMPLATE = "The verification card state is not coherent with the current step. [step: %s, verificationCardState: %s]";

	private static final List<VerificationCardState> INACTIVE_STATES = List.of(
			VerificationCardState.BLOCKED,
			VerificationCardState.AUTHENTICATION_ATTEMPTS_EXCEEDED,
			VerificationCardState.CONFIRMATION_ATTEMPTS_EXCEEDED);

	@ParameterizedTest(name = "step {0} and state {1} does not throw")
	@MethodSource("coherentStates")
	@DisplayName("coherent state does not throw")
	void coherentStateDoesNotThrow(final AuthenticationStep step, final VerificationCardState state) {
		assertDoesNotThrow(() -> VerificationCardStateValidator.validateVerificationCardState(step, state));
	}

	@ParameterizedTest(name = "step {0} and inactive state {1} throws VOTING_CARD_BLOCKED")
	@MethodSource("inactiveStates")
	@DisplayName("inactive state throws VOTING_CARD_BLOCKED")
	void inactiveStateThrowsBlocked(final AuthenticationStep step, final VerificationCardState state) {
		final VerifyAuthenticationChallengeException exception = assertThrowsExactly(VerifyAuthenticationChallengeException.class,
				() -> VerificationCardStateValidator.validateVerificationCardState(step, state));

		assertAll(
				() -> assertEquals(VerifyAuthenticationChallengeStatus.VOTING_CARD_BLOCKED, exception.getErrorStatus()),
				() -> assertEquals(ERROR_TEMPLATE.formatted(step, state), exception.getErrorMessage())
		);
	}

	@ParameterizedTest(name = "step {0} and incoherent state {1} throws AUTHENTICATION_CHALLENGE_ERROR")
	@MethodSource("incoherentActiveStates")
	@DisplayName("incoherent active state throws AUTHENTICATION_CHALLENGE_ERROR")
	void incoherentActiveStateThrowsChallengeError(final AuthenticationStep step, final VerificationCardState state) {
		final VerifyAuthenticationChallengeException exception = assertThrowsExactly(VerifyAuthenticationChallengeException.class,
				() -> VerificationCardStateValidator.validateVerificationCardState(step, state));

		assertAll(
				() -> assertEquals(VerifyAuthenticationChallengeStatus.AUTHENTICATION_CHALLENGE_ERROR, exception.getErrorStatus()),
				() -> assertEquals(ERROR_TEMPLATE.formatted(step, state), exception.getErrorMessage())
		);
	}

	@Test
	@DisplayName("null parameters throw NullPointerException")
	void nullParams() {
		assertAll(
				() -> assertThrowsExactly(NullPointerException.class,
						() -> VerificationCardStateValidator.validateVerificationCardState(null, VerificationCardState.INITIAL)),
				() -> assertThrowsExactly(NullPointerException.class,
						() -> VerificationCardStateValidator.validateVerificationCardState(AuthenticationStep.SEND_VOTE, null))
		);
	}

	private static Stream<Arguments> coherentStates() {
		return Stream.of(
				arguments(AuthenticationStep.AUTHENTICATE_VOTER, VerificationCardState.INITIAL),
				arguments(AuthenticationStep.AUTHENTICATE_VOTER, VerificationCardState.SENT),
				arguments(AuthenticationStep.AUTHENTICATE_VOTER, VerificationCardState.CONFIRMING),
				arguments(AuthenticationStep.AUTHENTICATE_VOTER, VerificationCardState.CONFIRMED),
				arguments(AuthenticationStep.SEND_VOTE, VerificationCardState.INITIAL),
				arguments(AuthenticationStep.SEND_VOTE, VerificationCardState.SENT),
				arguments(AuthenticationStep.CONFIRM_VOTE, VerificationCardState.SENT),
				arguments(AuthenticationStep.CONFIRM_VOTE, VerificationCardState.CONFIRMING),
				arguments(AuthenticationStep.CONFIRM_VOTE, VerificationCardState.CONFIRMED)
		);
	}

	private static Stream<Arguments> inactiveStates() {
		return Stream.of(AuthenticationStep.values())
				.flatMap(step -> INACTIVE_STATES.stream().map(state -> arguments(step, state)));
	}

	private static Stream<Arguments> incoherentActiveStates() {
		return Stream.of(
				arguments(AuthenticationStep.SEND_VOTE, VerificationCardState.CONFIRMING),
				arguments(AuthenticationStep.SEND_VOTE, VerificationCardState.CONFIRMED),
				arguments(AuthenticationStep.CONFIRM_VOTE, VerificationCardState.INITIAL)
		);
	}

}
