/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.task;

public class ExecutionTask {

	private String id;

	private String description;

	private ExecutionTaskStatus status;

	private ExecutionTask(final ExecutionTaskType type, final String businessId, final String description, final ExecutionTaskStatus status) {
		this.id = String.format("%s-%s", type.toString(), businessId);
		this.description = description;
		this.status = status;
	}

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(final String description) {
		this.description = description;
	}

	public ExecutionTaskStatus getStatus() {
		return status;
	}

	public void setStatus(final ExecutionTaskStatus status) {
		this.status = status;
	}

	public static class Builder {
		private ExecutionTaskType type;
		private String businessId;
		private String description;
		private ExecutionTaskStatus status;

		public Builder setType(ExecutionTaskType type) {
			this.type = type;
			return this;
		}

		public Builder setBusinessId(String businessId) {
			this.businessId = businessId;
			return this;
		}

		public Builder setDescription(String description) {
			this.description = description;
			return this;
		}

		public Builder setStatus(ExecutionTaskStatus status) {
			this.status = status;
			return this;
		}

		public ExecutionTask build() {
			return new ExecutionTask(type, businessId, description, status);
		}
	}
}
