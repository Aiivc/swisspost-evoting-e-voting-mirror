/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@JsonPropertyOrder({ "verificationCardSetId", "ballotBoxId", "testBallotBox", "numberOfWriteInFields", "numberOfVotingCards", "gracePeriod" })
public record VerificationCardSetContext(String verificationCardSetId, String ballotBoxId, boolean testBallotBox, int numberOfWriteInFields,
										 int numberOfVotingCards, int gracePeriod) implements HashableList {

	@JsonCreator
	public VerificationCardSetContext {
		validateUUID(verificationCardSetId);
		validateUUID(ballotBoxId);
	}

	@Override
	public List<? extends Hashable> toHashableForm() {
		return List.of(HashableString.from(verificationCardSetId), HashableString.from(ballotBoxId),
				HashableString.from(String.valueOf(testBallotBox)), HashableBigInteger.from(BigInteger.valueOf(numberOfWriteInFields)),
				HashableBigInteger.from(BigInteger.valueOf(numberOfVotingCards)), HashableBigInteger.from(BigInteger.valueOf(gracePeriod)));
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		VerificationCardSetContext that = (VerificationCardSetContext) o;
		return testBallotBox == that.testBallotBox && numberOfWriteInFields == that.numberOfWriteInFields
				&& numberOfVotingCards == that.numberOfVotingCards && gracePeriod == that.gracePeriod && verificationCardSetId.equals(
				that.verificationCardSetId) && ballotBoxId.equals(that.ballotBoxId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(verificationCardSetId, ballotBoxId, testBallotBox, numberOfWriteInFields, numberOfVotingCards, gracePeriod);
	}
}
