/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;

/**
 * Regroups the input needed by the VerifyMixDecOnline_j algorithm.
 */
public class VerifyMixDecInput {

	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts;
	private final List<VerifiableShuffle> precedingVerifiableShuffledVotes;
	private final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes;
	private final ElGamalMultiRecipientPublicKey electionPublicKey;
	private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys;
	private final ElGamalMultiRecipientPublicKey electoralBoardPublicKey;

	public VerifyMixDecInput(
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts,
			final List<VerifiableShuffle> precedingVerifiableShuffledVotes,
			final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes,
			final ElGamalMultiRecipientPublicKey electionPublicKey,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys,
			final ElGamalMultiRecipientPublicKey electoralBoardPublicKey) {

		checkNotNull(initialCiphertexts);
		checkNotNull(precedingVerifiableShuffledVotes);
		checkNotNull(precedingVerifiableDecryptedVotes);
		checkNotNull(electionPublicKey);
		checkNotNull(ccmElectionPublicKeys);
		checkNotNull(electoralBoardPublicKey);
		checkArgument(precedingVerifiableShuffledVotes.stream().allMatch(Objects::nonNull), "The verifiable shuffles must not contain any null.");
		checkArgument(precedingVerifiableDecryptedVotes.stream().allMatch(Objects::nonNull),
				"The verifiable decryptions must not contain any null.");

		// Shuffles cross-checks.
		checkArgument(allEqual(precedingVerifiableShuffledVotes.stream(), s -> s.getShuffledCiphertexts().getGroup()),
				"The verifiable shuffles must all have the same group.");
		checkArgument(allEqual(precedingVerifiableShuffledVotes.stream(), s -> s.getShuffledCiphertexts().getElementSize()),
				"The verifiable shuffles ciphertexts must all have the same element size.");
		checkArgument(allEqual(precedingVerifiableShuffledVotes.stream(), s -> s.getShuffledCiphertexts().size()),
				"The verifiable shuffles ciphertexts vectors must all have the same size.");

		// Decryptions cross-checks.
		checkArgument(allEqual(precedingVerifiableDecryptedVotes.stream(), VerifiableDecryptions::getGroup),
				"The verifiable decryptions must all have the same group.");
		checkArgument(allEqual(precedingVerifiableDecryptedVotes.stream(), d -> d.getDecryptionProofs().getElementSize()),
				"The verifiable decryptions must all have the same element size.");
		checkArgument(allEqual(precedingVerifiableDecryptedVotes.stream(), d -> d.getDecryptionProofs().size()),
				"The verifiable decryptions proofs must all have the same size.");

		// Cross size checks.
		checkArgument(precedingVerifiableShuffledVotes.size() == precedingVerifiableDecryptedVotes.size(),
				"The verifiable shuffles and verifiable decryptions lists must have the same size.");
		checkArgument(initialCiphertexts.size() == precedingVerifiableShuffledVotes.get(0).getShuffledCiphertexts().size(),
				"The initial ciphertexts vector and verifiable shuffles ciphertexts vector must have the same size.");
		checkArgument(initialCiphertexts.getElementSize() == precedingVerifiableShuffledVotes.get(0).getShuffledCiphertexts().getElementSize(),
				"The initial ciphertexts and verifiable shuffles ciphertexts must have the same element size.");
		checkArgument(initialCiphertexts.size() == precedingVerifiableDecryptedVotes.get(0).getCiphertexts().size(),
				"The initial ciphertexts vector and verifiable decryptions ciphertexts vector must have the same size.");
		checkArgument(initialCiphertexts.getElementSize() == precedingVerifiableDecryptedVotes.get(0).getCiphertexts().getElementSize(),
				"The initial ciphertexts and verifiable decryptions ciphertexts must have the same element size.");
		checkArgument(initialCiphertexts.getElementSize() <= electionPublicKey.size(),
				"The initial ciphertexts must not have more elements than the election public key.");
		checkArgument(electionPublicKey.size() == electoralBoardPublicKey.size(),
				"The election public key and the electoral board public key must have the same size.");
		checkArgument(electionPublicKey.size() <= ccmElectionPublicKeys.getElementSize(),
				"The election public key must not have more elements than the CCM election public keys.");
		checkArgument(ccmElectionPublicKeys.size() == 4, "There must be exactly 4 CCM election public keys.");

		// Cross group checks.
		checkArgument(initialCiphertexts.getGroup().equals(precedingVerifiableShuffledVotes.get(0).getShuffledCiphertexts().getGroup()),
				"The initial ciphertexts and verifiable shuffles must have the same group.");
		checkArgument(initialCiphertexts.getGroup().equals(precedingVerifiableDecryptedVotes.get(0).getGroup()),
				"The initial ciphertexts and verifiable decryptions must have the same group.");
		checkArgument(initialCiphertexts.getGroup().equals(electionPublicKey.getGroup()),
				"The initial ciphertexts and election public key must have the same group.");
		checkArgument(initialCiphertexts.getGroup().equals(ccmElectionPublicKeys.getGroup()),
				"The initial ciphertexts and CCM election public keys must have the same group.");
		checkArgument(initialCiphertexts.getGroup().equals(electoralBoardPublicKey.getGroup()),
				"The initial ciphertexts and electoral board public key must have the same group.");

		// Check election public key
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys = Streams.concat(
				ccmElectionPublicKeys.stream()
						.map(ccmElectionPublicKey ->
								new ElGamalMultiRecipientPublicKey(
										ccmElectionPublicKey.getKeyElements().subList(0, electoralBoardPublicKey.size()))),
				Stream.of(electoralBoardPublicKey)).collect(GroupVector.toGroupVector());

		checkArgument(electionPublicKey.equals(new ElGamalService().combinePublicKeys(publicKeys)),
				"Multiplication of the ccmElectionPublicKeys times the electoralBoardPublicKey must equal the electionPublicKey.");

		this.initialCiphertexts = initialCiphertexts;
		this.precedingVerifiableShuffledVotes = precedingVerifiableShuffledVotes;
		this.precedingVerifiableDecryptedVotes = precedingVerifiableDecryptedVotes;
		this.electionPublicKey = electionPublicKey;
		this.ccmElectionPublicKeys = ccmElectionPublicKeys;
		this.electoralBoardPublicKey = electoralBoardPublicKey;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getInitialCiphertexts() {
		return initialCiphertexts;
	}

	public List<VerifiableShuffle> getPrecedingVerifiableShuffledVotes() {
		return precedingVerifiableShuffledVotes;
	}

	public List<VerifiableDecryptions> getPrecedingVerifiableDecryptedVotes() {
		return precedingVerifiableDecryptedVotes;
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey() {
		return electionPublicKey;
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcmElectionPublicKeys() {
		return ccmElectionPublicKeys;
	}

	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey() {
		return electoralBoardPublicKey;
	}
}
