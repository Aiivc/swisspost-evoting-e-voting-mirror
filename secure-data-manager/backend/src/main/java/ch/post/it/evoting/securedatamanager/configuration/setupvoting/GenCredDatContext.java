	/*
	 * (c) Copyright 2022 Swiss Post Ltd.
	 */

	package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

	import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
	import static com.google.common.base.Preconditions.checkArgument;
	import static com.google.common.base.Preconditions.checkNotNull;

	import java.util.List;
	import java.util.Objects;

	import com.google.common.collect.ImmutableList;

	import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
	import ch.post.it.evoting.cryptoprimitives.math.BigIntegerOperationsService;
	import ch.post.it.evoting.cryptoprimitives.math.GqElement;
	import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
	import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

	public final class GenCredDatContext {
		private final String electionEventId;
		private final String verificationCardSetId;
		private final ElGamalMultiRecipientPublicKey electionPublicKey;
		private final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
		private final GroupVector<GqElement, GqGroup> encodedVotingOptions;
		private final ImmutableList<String> actualVotingOptions;
		private final GqGroup group;

		private GenCredDatContext(final String electionEventId, final String verificationCardSetId,
				final ElGamalMultiRecipientPublicKey electionPublicKey,
				final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
				final GroupVector<GqElement, GqGroup> encodedVotingOptions, final ImmutableList<String> actualVotingOptions, final GqGroup group) {
			this.electionEventId = electionEventId;
			this.verificationCardSetId = verificationCardSetId;
			this.electionPublicKey = electionPublicKey;
			this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
			this.encodedVotingOptions = encodedVotingOptions;
			this.actualVotingOptions = actualVotingOptions;
			this.group = group;
		}

		public String electionEventId() {
			return electionEventId;
		}

		public String verificationCardSetId() {
			return verificationCardSetId;
		}

		public ElGamalMultiRecipientPublicKey electionPublicKey() {
			return electionPublicKey;
		}

		public ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey() {
			return choiceReturnCodesEncryptionPublicKey;
		}

		public GroupVector<GqElement, GqGroup> encodedVotingOptions() {
			return encodedVotingOptions;
		}

		public List<String> actualVotingOptions() {
			return actualVotingOptions;
		}

		public GqGroup group() {
			return group;
		}

		@Override
		public boolean equals(final Object obj) {
			if (obj == this) {
				return true;
			}
			if (obj == null || obj.getClass() != this.getClass()) {
				return false;
			}
			final var that = (GenCredDatContext) obj;
			return Objects.equals(this.electionEventId, that.electionEventId) &&
					Objects.equals(this.verificationCardSetId, that.verificationCardSetId) &&
					Objects.equals(this.electionPublicKey, that.electionPublicKey) &&
					Objects.equals(this.choiceReturnCodesEncryptionPublicKey, that.choiceReturnCodesEncryptionPublicKey) &&
					Objects.equals(this.encodedVotingOptions, that.encodedVotingOptions) &&
					Objects.equals(this.actualVotingOptions, that.actualVotingOptions) &&
					Objects.equals(this.group, that.group);
		}

		@Override
		public int hashCode() {
			return Objects.hash(electionEventId, verificationCardSetId, electionPublicKey, choiceReturnCodesEncryptionPublicKey, encodedVotingOptions,
					actualVotingOptions, group);
		}

		@Override
		public String toString() {
			return "GenCredDatContext[" +
					"electionEventId=" + electionEventId + ", " +
					"verificationCardSetId=" + verificationCardSetId + ", " +
					"electionPublicKey=" + electionPublicKey + ", " +
					"choiceReturnCodesEncryptionPublicKey=" + choiceReturnCodesEncryptionPublicKey + ", " +
					"encodedVotingOptions=" + encodedVotingOptions + ", " +
					"actualVotingOptions=" + actualVotingOptions + ", " +
					"group=" + group + ']';
		}

		public static class Builder {

			private String electionEventId;
			private String verificationCardSetId;
			private ElGamalMultiRecipientPublicKey electionPublicKey;
			private ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
			private GroupVector<GqElement, GqGroup> encodedVotingOptions;
			private ImmutableList<String> actualVotingOptions;

			public GenCredDatContext build() {

				validateUUID(electionEventId);
				validateUUID(verificationCardSetId);
				checkNotNull(electionPublicKey);
				checkNotNull(choiceReturnCodesEncryptionPublicKey);
				checkNotNull(encodedVotingOptions);
				checkNotNull(actualVotingOptions);

				final GqGroup gqGroup = electionPublicKey.getGroup();

				checkArgument(choiceReturnCodesEncryptionPublicKey.getGroup().equals(gqGroup),
						"The choiceReturnCodesEncryptionPublicKey and electionPublicKey must have the same group.");
				checkArgument(encodedVotingOptions.getGroup().equals(gqGroup),
						"Vectors encodedVotingOptions elements and electionPublicKey must have the same group.");

				checkArgument(!encodedVotingOptions.isEmpty(), "The encodedVotingOptions must not be empty.");
				checkArgument(!actualVotingOptions.isEmpty(), "The actualVotingOptions must not be empty.");

				checkArgument(encodedVotingOptions.stream().allMatch(Objects::nonNull),
						"The encoded voting options must contains only non-null elements.");
				checkArgument(actualVotingOptions.stream().allMatch(Objects::nonNull),
						"The actual voting options must contains only non-null elements.");

				checkArgument(encodedVotingOptions.size() == actualVotingOptions.size(),
						"Vectors encodedVotingOptions and actualVotingOptions must have the same size.");

				checkArgument(encodedVotingOptions.stream().map(GqElement::getValue).allMatch(BigIntegerOperationsService::isSmallPrime),
						"Vectors encodedVotingOptions elements must be prime.");

				checkArgument(!encodedVotingOptions.contains(gqGroup.getGenerator()),
						"The encoded voting options must not contain the group generator.");

				checkArgument(actualVotingOptions.stream().allMatch(e -> e.length() > 0),
						"The elements of the actualVotingOptions must contain at least one character.");

				return new GenCredDatContext(electionEventId, verificationCardSetId, electionPublicKey, choiceReturnCodesEncryptionPublicKey,
						encodedVotingOptions, actualVotingOptions, gqGroup);
			}

			public Builder electionEventId(final String electionEventId) {
				this.electionEventId = electionEventId;
				return this;
			}

			public Builder verificationCardSetId(final String verificationCardSetId) {
				this.verificationCardSetId = verificationCardSetId;
				return this;
			}

			public Builder electionPublicKey(final ElGamalMultiRecipientPublicKey electionPublicKey) {
				this.electionPublicKey = electionPublicKey;
				return this;
			}

			public Builder choiceReturnCodesEncryptionPublicKey(final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
				this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
				return this;
			}

			public Builder encodedVotingOptions(final GroupVector<GqElement, GqGroup> encodedVotingOptions) {
				this.encodedVotingOptions = encodedVotingOptions;
				return this;
			}

			public Builder actualVotingOptions(final List<String> actualVotingOptions) {
				this.actualVotingOptions = ImmutableList.copyOf(actualVotingOptions);
				return this;
			}
		}

	}
