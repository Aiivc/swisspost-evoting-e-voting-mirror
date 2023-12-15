/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Regroups the context values needed by the DecryptPCC<sub>j</sub> and PartialDecryptPCC<sub>j</sub> algorithms.
 *
 * <ul>
 *     <li>(p, q, g), the {@code GqGroup} with modulus p, cardinality q and generator g. Not null.</li>
 *     <li>j, the CCR's index.</li>
 *     <li>j_hat, the other CCR's indeces. Not null and not empty.</li>
 *     <li>ee, the election event id. Not null and a valid UUID.</li>
 *     <li>vcs, the verification card set id. Not null and a valid UUID.</li>
 *     <li>pTable, the primes mapping table of size n. Not null.</li>
 * </ul>
 */
public class DecryptPCCContext {

	private final GqGroup encryptionGroup;
	private final int nodeId;
	private final List<Integer> otherNodeIds;
	private final String electionEventId;
	private final String verificationCardSetId;
	private final PrimesMappingTable primesMappingTable;

	private DecryptPCCContext(final GqGroup encryptionGroup, final int nodeId, final List<Integer> otherNodeIds, final String electionEventId,
			final String verificationCardSetId, final PrimesMappingTable primesMappingTable) {
		this.encryptionGroup = encryptionGroup;
		this.nodeId = nodeId;
		this.otherNodeIds = otherNodeIds;
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.primesMappingTable = primesMappingTable;
	}

	GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	int getNodeId() {
		return nodeId;
	}

	List<Integer> getOtherNodeIds() {
		return otherNodeIds;
	}

	String getElectionEventId() {
		return electionEventId;
	}

	String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	/**
	 * Builder performing input validations and cross-validations before constructing a {@link DecryptPCCContext}.
	 */
	public static class Builder {

		private GqGroup encryptionGroup;
		private int nodeId;
		private String electionEventId;
		private String verificationCardSetId;
		private PrimesMappingTable primesMappingTable;

		public Builder setEncryptionGroup(final GqGroup encryptionGroup) {
			this.encryptionGroup = encryptionGroup;
			return this;
		}

		public Builder setNodeId(final int nodeId) {
			this.nodeId = nodeId;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setPrimesMappingTable(final PrimesMappingTable primesMappingTable) {
			this.primesMappingTable = primesMappingTable;
			return this;
		}

		public DecryptPCCContext build() {
			checkNotNull(encryptionGroup);
			checkArgument(NODE_IDS.contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);
			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);

			checkArgument(primesMappingTable.getEncryptionGroup().equals(encryptionGroup),
					"The primes mapping table's group must be equal to the encryption group.");

			final List<Integer> otherNodeIds = NODE_IDS.stream().filter(j -> !j.equals(nodeId)).toList();
			checkArgument(otherNodeIds.size() == NODE_IDS.size() - 1,
					"The size of the other node ids must be equal to the number of known node ids - 1.");

			return new DecryptPCCContext(encryptionGroup, nodeId, otherNodeIds, electionEventId, verificationCardSetId, primesMappingTable);
		}
	}
}