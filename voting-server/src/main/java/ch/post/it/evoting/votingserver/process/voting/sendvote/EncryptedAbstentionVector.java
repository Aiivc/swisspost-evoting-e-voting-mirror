/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;

import com.fasterxml.jackson.annotation.JsonValue;

import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Holds the base64 encoded value of the encrypted abstention vector.
 */
public record EncryptedAbstentionVector(@JsonValue String value) implements HashableString {

	/**
	 * Constructs an encrypted abstention vector with the given {@code value}.
	 *
	 * @param value the base64 encoded value. Must be non-null.
	 * @throws NullPointerException      if {@code value} is {@code null}.
	 * @throws FailedValidationException if {@code value} is not a valid base64 encoded value.
	 */
	public EncryptedAbstentionVector {
		validateBase64Encoded(value);
	}

	@Override
	public String toHashableForm() {
		return value;
	}

}