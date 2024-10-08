/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generate;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.stream.Collectors.toUnmodifiableSet;
import static java.util.stream.Stream.of;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Encapsulates the flattened (combining all chunks) contributions of a single control component node.
 * <p>
 * All control components generate encrypted long return code shares during the configuration phase. The encrypted long return code shares contain
 * both the exponentiated encrypted partial choice return codes and the exponentiated encrypted confirmation keys.
 */
public class EncryptedSingleNodeLongReturnCodeSharesChunk {

	private final int nodeId;
	private final int chunkId;
	private final ImmutableList<String> verificationCardIds;
	private final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedPartialChoiceReturnCodes;
	private final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedConfirmationKeys;

	private EncryptedSingleNodeLongReturnCodeSharesChunk(final int nodeId, final int chunkId,
			final ImmutableList<String> verificationCardIds,
			final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedPartialChoiceReturnCodes,
			final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedConfirmationKeys) {
		this.nodeId = nodeId;
		this.chunkId = chunkId;
		this.verificationCardIds = verificationCardIds;
		this.exponentiatedEncryptedPartialChoiceReturnCodes = exponentiatedEncryptedPartialChoiceReturnCodes;
		this.exponentiatedEncryptedConfirmationKeys = exponentiatedEncryptedConfirmationKeys;
	}

	public int getNodeId() {
		return nodeId;
	}

	public int getChunkId() {
		return chunkId;
	}

	public ImmutableList<String> getVerificationCardIds() {
		return verificationCardIds;
	}

	public ImmutableList<ElGamalMultiRecipientCiphertext> getExponentiatedEncryptedPartialChoiceReturnCodes() {
		return exponentiatedEncryptedPartialChoiceReturnCodes;
	}

	public ImmutableList<ElGamalMultiRecipientCiphertext> getExponentiatedEncryptedConfirmationKeys() {
		return exponentiatedEncryptedConfirmationKeys;
	}

	public static class Builder {
		private int nodeId;
		private int chunkId;
		private ImmutableList<String> verificationCardIds;
		private ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedPartialChoiceReturnCodes;
		private ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedConfirmationKeys;

		public Builder setNodeId(final int nodeId) {
			this.nodeId = nodeId;
			return this;
		}

		public Builder setChunkId(final int chunkId) {
			this.chunkId = chunkId;
			return this;
		}

		public Builder setVerificationCardIds(final ImmutableList<String> verificationCardIds) {
			this.verificationCardIds = verificationCardIds;
			return this;
		}

		public Builder setExponentiatedEncryptedPartialChoiceReturnCodes(
				final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedPartialChoiceReturnCodes) {
			this.exponentiatedEncryptedPartialChoiceReturnCodes = exponentiatedEncryptedPartialChoiceReturnCodes;
			return this;
		}

		public Builder setExponentiatedEncryptedConfirmationKeys(
				final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedConfirmationKeys) {
			this.exponentiatedEncryptedConfirmationKeys = exponentiatedEncryptedConfirmationKeys;
			return this;
		}

		/**
		 * Creates the EncryptedSingleNodeLongReturnCodeShares. All fields must have been set and be non-null.
		 *
		 * @return a new EncryptedNodeLongCodeShares.
		 * @throws NullPointerException      if any of the fields is null.
		 * @throws IllegalArgumentException  if
		 *                                   <ul>
		 *                                       <li>the return codes contributions node ids are invalid (size or values).</li>
		 *                                       <li>the return codes contributions chunk ids are not positive.</li>
		 *                                       <li>the {@code verificationCardIds}, {@code exponentiatedEncryptedPartialChoiceReturnCodes} and {@code exponentiatedEncryptedConfirmationKey} do not have the same size.</li>
		 *                                       <li>the {@code verificationCardIds} do not only contains distinct elements.</li>
		 *                                   </ul>
		 * @throws FailedValidationException if
		 *                                   <ul>
		 *                                       <li>{@code electionEventId} has an invalid UUID format.</li>
		 *                                       <li>{@code verificationCardSetId} has an invalid UUID format.</li>
		 *                                       <li>{@code verificationCardIds} contains an id with an invalid UUID format.</li>
		 *                                   </ul>
		 */
		public EncryptedSingleNodeLongReturnCodeSharesChunk build() {
			checkArgument(ControlComponentNode.ids().contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);
			checkArgument(chunkId >= 0, String.format("Control component chunk id must be positive. [chunkId: %s]", chunkId));
			checkNotNull(verificationCardIds);
			verificationCardIds.forEach(Validations::validateUUID);
			checkNotNull(exponentiatedEncryptedPartialChoiceReturnCodes);
			checkNotNull(exponentiatedEncryptedConfirmationKeys);

			checkArgument(of(verificationCardIds, exponentiatedEncryptedPartialChoiceReturnCodes, exponentiatedEncryptedConfirmationKeys)
					.map(ImmutableList::size)
					.collect(toUnmodifiableSet())
					.size() == 1, "The flattened contributions of a single control component node must the same size.");

			checkArgument(this.verificationCardIds.stream().distinct().count() == this.verificationCardIds.size(),
					"All verification card ids must be distinct.");

			return new EncryptedSingleNodeLongReturnCodeSharesChunk(nodeId, chunkId, verificationCardIds,
					exponentiatedEncryptedPartialChoiceReturnCodes, exponentiatedEncryptedConfirmationKeys);
		}
	}
}
