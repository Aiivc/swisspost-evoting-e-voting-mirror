/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

public class AdminBoardSummary {

	private final String adminBoardId;
	private final String adminBoardName;
	private final String adminBoardDescription;
	private final int threshold;
	private final List<String> members;

	private boolean constituted;

	private AdminBoardSummary(final String adminBoardId, final String adminBoardName, final String adminBoardDescription, final int threshold, final List<String> members) {
		this.adminBoardId = checkNotNull(adminBoardId);
		this.adminBoardName = checkNotNull(adminBoardName);
		this.adminBoardDescription = checkNotNull(adminBoardDescription);
		checkArgument(threshold > 0, "The threshold must be greater than 0.");
		checkArgument(threshold <= members.size(), "The threshold must be less than or equal to the number of members.");
		this.threshold = threshold;
		this.members = checkNotNull(members);
	}

	public String getAdminBoardId() {
		return adminBoardId;
	}

	public String getAdminBoardName() {
		return adminBoardName;
	}

	public String getAdminBoardDescription() {
		return adminBoardDescription;
	}

	public int getThreshold() {
		return threshold;
	}

	public List<String> getMembers() {
		return members;
	}

	public boolean isConstituted() {
		return constituted;
	}

	public void setConstituted(final boolean constituted) {
		this.constituted = constituted;
	}

	public static class Builder {

		private String adminBoardId;
		private String adminBoardName;
		private String adminBoardDescription;
		private int threshold;
		private List<String> members;

		public Builder adminBoardId(String adminBoardId) {
			this.adminBoardId = adminBoardId;
			return this;
		}

		public Builder adminBoardName(String adminBoardName) {
			this.adminBoardName = adminBoardName;
			return this;
		}

		public Builder adminBoardDescription(String adminBoardDescription) {
			this.adminBoardDescription = adminBoardDescription;
			return this;
		}

		public Builder threshold(int threshold) {
			this.threshold = threshold;
			return this;
		}

		public Builder members(List<String> members) {
			this.members = members;
			return this;
		}

		public AdminBoardSummary build() {
			return new AdminBoardSummary(adminBoardId, adminBoardName, adminBoardDescription, threshold, members);
		}
	}
}
