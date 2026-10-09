/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateLanguageMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;

public class PresentationGroupSummary {

	private final String presentationGroupIdentification;
	private final int presentationGroupPosition;
	private final ImmutableMap<String, String> presentationGroupDescription;
	private final boolean abstentionAllowed;
	private final ImmutableList<String> voteIdentifications;
	private final ImmutableList<String> electionGroupIdentifications;

	private PresentationGroupSummary(final String presentationGroupIdentification, final int presentationGroupPosition,
			final ImmutableMap<String, String> presentationGroupDescription, final boolean abstentionAllowed,
			final ImmutableList<String> voteIdentifications,
			final ImmutableList<String> electionGroupIdentifications) {
		this.presentationGroupIdentification = validateXsToken(presentationGroupIdentification);
		checkArgument(presentationGroupPosition > 0, "The presentation group position must be strictly positive.");
		this.presentationGroupPosition = presentationGroupPosition;
		this.presentationGroupDescription = checkNotNull(presentationGroupDescription);
		validateLanguageMap(presentationGroupDescription.entrySet().stream()
				.collect(ImmutableMap.toImmutableMap(entry -> Language.valueOfInsensitive(entry.key()), ImmutableMap.Entry::value)));
		this.abstentionAllowed = abstentionAllowed;
		this.voteIdentifications = checkNotNull(voteIdentifications);
		this.electionGroupIdentifications = checkNotNull(electionGroupIdentifications);
		checkArgument(!voteIdentifications.isEmpty() || !electionGroupIdentifications.isEmpty(),
				"There must be at least one vote identification or election group identification.");
	}

	public String getPresentationGroupIdentification() {
		return presentationGroupIdentification;
	}

	public int getPresentationGroupPosition() {
		return presentationGroupPosition;
	}

	public ImmutableMap<String, String> getPresentationGroupDescription() {
		return presentationGroupDescription;
	}

	public boolean isAbstentionAllowed() {
		return abstentionAllowed;
	}

	public ImmutableList<String> getVoteIdentifications() {
		return voteIdentifications;
	}

	public ImmutableList<String> getElectionGroupIdentifications() {
		return electionGroupIdentifications;
	}

	public static class Builder {
		private String presentationGroupIdentification;
		private int presentationGroupPosition;
		private ImmutableMap<String, String> presentationGroupDescription;
		private boolean abstentionAllowed;
		private ImmutableList<String> voteIdentifications;
		private ImmutableList<String> electionGroupIdentifications;

		public Builder setPresentationGroupIdentification(final String presentationGroupIdentification) {
			this.presentationGroupIdentification = presentationGroupIdentification;
			return this;
		}

		public Builder setPresentationGroupPosition(final int presentationGroupPosition) {
			this.presentationGroupPosition = presentationGroupPosition;
			return this;
		}

		public Builder setPresentationGroupDescription(
				final ImmutableMap<String, String> presentationGroupDescription) {
			this.presentationGroupDescription = presentationGroupDescription;
			return this;
		}

		public Builder setAbstentionAllowed(final boolean abstentionAllowed) {
			this.abstentionAllowed = abstentionAllowed;
			return this;
		}

		public Builder setVoteIdentifications(final ImmutableList<String> voteIdentifications) {
			this.voteIdentifications = voteIdentifications;
			return this;
		}

		public Builder setElectionGroupIdentifications(final ImmutableList<String> electionGroupIdentifications) {
			this.electionGroupIdentifications = electionGroupIdentifications;
			return this;
		}

		public PresentationGroupSummary build() {
			return new PresentationGroupSummary(presentationGroupIdentification, presentationGroupPosition, presentationGroupDescription,
					abstentionAllowed, voteIdentifications, electionGroupIdentifications);
		}
	}
}
