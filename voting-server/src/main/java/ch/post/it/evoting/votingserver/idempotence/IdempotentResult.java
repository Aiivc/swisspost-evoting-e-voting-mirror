/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.idempotence;

public record IdempotentResult<U>(U value, boolean bypassed) {
}
