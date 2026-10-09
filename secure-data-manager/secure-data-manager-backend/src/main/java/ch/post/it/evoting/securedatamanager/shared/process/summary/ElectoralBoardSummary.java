/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public class ElectoralBoardSummary {

	private final String electoralBoardIdentification;
	private final String electoralBoardName;
	private final String electoralBoardDescription;
	private final ImmutableList<String> electoralBoardMembers;

	private boolean constituted;

	private ElectoralBoardSummary(final String electoralBoardIdentification, final String electoralBoardName, final String electoralBoardDescription,
			final ImmutableList<String> electoralBoardMembers) {
		this.electoralBoardIdentification = validateXsToken(electoralBoardIdentification);
		this.electoralBoardName = validateNonBlankUCS(electoralBoardName);
		this.electoralBoardDescription = validateNonBlankUCS(electoralBoardDescription);
		this.electoralBoardMembers = checkNotNull(electoralBoardMembers);
		checkArgument(!electoralBoardMembers.isEmpty(), "The electoral board summary members must not be empty.");
	}

	public String getElectoralBoardIdentification() {
		return electoralBoardIdentification;
	}

	public String getElectoralBoardName() {
		return electoralBoardName;
	}

	public String getElectoralBoardDescription() {
		return electoralBoardDescription;
	}

	public ImmutableList<String> getElectoralBoardMembers() {
		return electoralBoardMembers;
	}

	public boolean isConstituted() {
		return constituted;
	}

	public void setConstituted(final boolean constituted) {
		this.constituted = constituted;
	}

	public static class Builder {

		private String electoralBoardIdentification;
		private String electoralBoardName;
		private String electoralBoardDescription;
		private ImmutableList<String> electoralBoardMembers;

		public Builder setElectoralBoardIdentification(final String electoralBoardIdentification) {
			this.electoralBoardIdentification = electoralBoardIdentification;
			return this;
		}

		public Builder setElectoralBoardName(final String electoralBoardName) {
			this.electoralBoardName = electoralBoardName;
			return this;
		}

		public Builder setElectoralBoardDescription(final String electoralBoardDescription) {
			this.electoralBoardDescription = electoralBoardDescription;
			return this;
		}

		public Builder setElectoralBoardMembers(final ImmutableList<String> electoralBoardMembers) {
			this.electoralBoardMembers = electoralBoardMembers;
			return this;
		}

		public ElectoralBoardSummary build() {
			return new ElectoralBoardSummary(electoralBoardIdentification, electoralBoardName, electoralBoardDescription, electoralBoardMembers);
		}
	}
}
