/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.votingserver.voteverification.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.votingserver.voteverification.voting.confirmvote.ExtractVCCService.NUMBER_OF_CONTROL_COMPONENTS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the inputs needed by the ExtractVCC algorithm.
 */
@SuppressWarnings("java:S115")
public class ExtractVCCInput {
	private static final int l_HB64 = 44;
	private final ImmutableList<GqElement> longVoteCastReturnCodeShares;
	private final String verificationCardId;
	private final TreeMap<String, String> returnCodesMappingTable;

	/**
	 * @param longVoteCastReturnCodeShares (lCC<sub>1,id</sub>, lCC<sub>2,id</sub>, lCC<sub>3,id</sub>, lCC<sub>4,id</sub>) ∈
	 *                                     G<sub>q</sub><sup>4</sup>, CCR long Vote Cast Return Code shares.
	 * @param verificationCardId           vc<sub>id</sub>, the verification card id.
	 * @param returnCodesMappingTable      CMtable, the return codes mapping table.
	 * @throws NullPointerException      if any of the fields is null.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>The {@code longVoteCastReturnCodeShares} size is not {@value NUMBER_OF_CONTROL_COMPONENTS}.</li>
	 *                                       <li>The GqGroups of {@code longVoteCastReturnCodeShares} are not equal.</li>
	 *                                       <li>The {@code returnCodesMappingTable} keys length are not {@value l_HB64}</li>
	 *                                   </ul>
	 * @throws FailedValidationException if the {@code verificationCardId} do not comply the UUID format.
	 */
	private ExtractVCCInput(final List<GqElement> longVoteCastReturnCodeShares, final String verificationCardId,
			final SortedMap<String, String> returnCodesMappingTable) {
		checkNotNull(longVoteCastReturnCodeShares);
		validateUUID(verificationCardId);
		checkNotNull(returnCodesMappingTable);

		final ImmutableList<GqElement> longVoteCastReturnCodeSharesCopy = ImmutableList.copyOf(longVoteCastReturnCodeShares);
		final TreeMap<String, String> returnCodesMappingTableCopy = new TreeMap<>(returnCodesMappingTable);

		checkArgument(longVoteCastReturnCodeSharesCopy.size() == NUMBER_OF_CONTROL_COMPONENTS,
				String.format("There must be long Vote Cast Return Code shares from %s control-components.", NUMBER_OF_CONTROL_COMPONENTS));

		// Cross group checks.
		final List<GqGroup> gqGroups = longVoteCastReturnCodeSharesCopy.stream().map(GqElement::getGroup).collect(Collectors.toList());
		checkArgument(allEqual(gqGroups.stream(), Function.identity()), "All inputs must have the same GqGroup.");

		// Values length check
		checkArgument(returnCodesMappingTableCopy.keySet().stream().allMatch(key -> key.length() == l_HB64),
				"Return Codes Mapping table keys must have a length of " + l_HB64);

		this.longVoteCastReturnCodeShares = longVoteCastReturnCodeSharesCopy;
		this.verificationCardId = verificationCardId;
		this.returnCodesMappingTable = returnCodesMappingTableCopy;
	}

	public List<GqElement> getLongVoteCastReturnCodeShares() {
		return longVoteCastReturnCodeShares;
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public SortedMap<String, String> getReturnCodesMappingTable() {
		return returnCodesMappingTable;
	}

	public GqGroup getGroup() {
		return this.longVoteCastReturnCodeShares.get(0).getGroup();
	}

	public static class Builder {
		private List<GqElement> longVoteCastReturnCodeShares;
		private String verificationCardId;
		private SortedMap<String, String> returnCodesMappingTable;

		public Builder setLongVoteCastReturnCodeShares(final List<GqElement> longVoteCastReturnCodeShares) {
			this.longVoteCastReturnCodeShares = longVoteCastReturnCodeShares;
			return this;
		}

		public Builder setVerificationCardId(final String verificationCardId) {
			this.verificationCardId = verificationCardId;
			return this;
		}

		public Builder setReturnCodesMappingTable(final SortedMap<String, String> returnCodesMappingTable) {
			this.returnCodesMappingTable = returnCodesMappingTable;
			return this;
		}

		public ExtractVCCInput build() {
			return new ExtractVCCInput(longVoteCastReturnCodeShares, verificationCardId, returnCodesMappingTable);
		}
	}

}
