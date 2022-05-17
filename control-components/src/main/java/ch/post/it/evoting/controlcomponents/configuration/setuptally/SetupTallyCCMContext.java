/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.controlcomponents.configuration.setuptally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the SetupTallyCCM algorithm.
 *
 * <ul>
 * <li>ee, the election event ID. Not null.</li>
 * <li>g, a group generator. Not null.</li>
 * <li>j, the CCR<sub>’</sub>s index. Not null.</li>
 * </ul>
 */
public class SetupTallyCCMContext {
	private final String electionEventId;
	private final GqGroup gqGroup;
	private final int nodeId;

	private SetupTallyCCMContext(final String electionEventId, final GqGroup gqGroup, final int nodeId) {
		this.electionEventId = electionEventId;
		this.gqGroup = gqGroup;
		this.nodeId = nodeId;
	}

	public int getNodeId() {
		return nodeId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public GqGroup getGqGroup() {
		return gqGroup;
	}

	/**
	 * Builder performing input validations before constructing a {@link SetupTallyCCMContext}.
	 */
	public static class Builder {
		private String electionEventId;
		private GqGroup gqGroup;
		private int nodeId;

		public Builder electionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder gqGroup(final GqGroup gqGroup) {
			this.gqGroup = gqGroup;
			return this;
		}

		public Builder nodeId(final int nodeId) {
			this.nodeId = nodeId;
			return this;
		}

		/**
		 * Creates the SetupTallyCCMContext. All fields must have been set and be non-null.
		 *
		 * @return a new SetupTallyCCMContext.
		 * @throws NullPointerException      if any of the fields is null.
		 * @throws FailedValidationException if any of the election event Id and verification card Ids do not comply with the required UUID format
		 */
		public SetupTallyCCMContext build() {
			checkNotNull(gqGroup, "The GqGroup is null.");

			validateUUID(electionEventId);

			return new SetupTallyCCMContext(electionEventId, gqGroup, nodeId);
		}
	}
}