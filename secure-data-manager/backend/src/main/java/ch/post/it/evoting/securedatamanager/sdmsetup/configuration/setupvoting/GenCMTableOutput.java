/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_CHOICE_RETURN_CODE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_VOTE_CAST_RETURN_CODE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.SortedMap;

import com.google.common.collect.ImmutableSortedMap;

/**
 * Regroups the outputs produced by the GenCMTable algorithm.
 */
@SuppressWarnings("java:S115")
public class GenCMTableOutput {
	private static final int l_HB64 = BASE64_ENCODED_HASH_OUTPUT_LENGTH;

	private final ImmutableSortedMap<String, String> returnCodesMappingTable;
	private final List<List<String>> shortChoiceReturnCodes;
	private final List<String> shortVoteCastReturnCodes;

	/**
	 * @throws NullPointerException     if any of the fields is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The size of {@code returnCodesMappingTable} is zero.</li>
	 *                                      <li>The size of {@code shortChoiceReturnCodes} is zero.</li>
	 *                                      <li>The size of any {@code shortChoiceReturnCodes} element is zero.</li>
	 *                                      <li>The size of {@code shortVoteCastReturnCodesCopy} is zero.</li>
	 *                                      <li>The Return Codes Mapping table key length is not {@value GenCMTableOutput#l_HB64}.</li>
	 *                                      <li>The short Choice Return Codes elements length is not {@value ch.post.it.evoting.evotinglibraries.domain.common.Constants#SHORT_CHOICE_RETURN_CODE_LENGTH}.</li>
	 *                                      <li>The short Vote Cast Return elements length is not {@value ch.post.it.evoting.evotinglibraries.domain.common.Constants#SHORT_CHOICE_RETURN_CODE_LENGTH}.</li>
	 *                                      <li>The number of elements of {@code shortChoiceReturnCodes} and {@code shortVoteCastReturnCodes} are not equal.</li>
	 *                                      <li>The {@code returnCodesMappingTable} size is not equal to N_E * (n + 1).</li>
	 *                                  </ul>
	 */
	private GenCMTableOutput(final SortedMap<String, String> returnCodesMappingTable, final List<List<String>> shortChoiceReturnCodes,
			final List<String> shortVoteCastReturnCodes) {

		checkNotNull(returnCodesMappingTable);
		checkNotNull(shortChoiceReturnCodes);
		checkNotNull(shortVoteCastReturnCodes);

		final ImmutableSortedMap<String, String> returnCodesMappingTableCopy = ImmutableSortedMap.copyOf(returnCodesMappingTable);
		final List<List<String>> shortChoiceReturnCodesCopy = shortChoiceReturnCodes.stream()
				.map(List::copyOf)
				.toList();
		final List<String> shortVoteCastReturnCodesCopy = List.copyOf(shortVoteCastReturnCodes);

		// Not empty lists check
		checkArgument(!returnCodesMappingTable.isEmpty(), "Return Codes Mapping table must not be empty.");
		checkArgument(!shortChoiceReturnCodesCopy.isEmpty(), "Short Choice Return Codes must not be empty.");
		checkArgument(shortChoiceReturnCodesCopy.stream().map(List::size).allMatch(size -> size > 0),
				"Short Choice Return Codes must not contain empty lists.");
		checkArgument(!shortVoteCastReturnCodesCopy.isEmpty(), "Vote Cast Return Codes must not be empty.");

		// Values length check
		checkArgument(returnCodesMappingTableCopy.keySet().stream().parallel()
						.allMatch(key -> validateBase64Encoded(key).length() == l_HB64),
				String.format("The CM table's keys must be valid Base64 string of length %s.", l_HB64));
		checkArgument(returnCodesMappingTableCopy.values().stream().parallel()
						.allMatch(value -> validateBase64Encoded(value).length() == GenCMTableAlgorithm.ENCODED_CHOICE_RETURN_CODE_LENGTH
								|| value.length() == GenCMTableAlgorithm.ENCODED_CAST_RETURN_CODE_LENGTH),
				String.format("The CM table's values must be valid Base64 string of length %s or %s.",
						GenCMTableAlgorithm.ENCODED_CHOICE_RETURN_CODE_LENGTH, GenCMTableAlgorithm.ENCODED_CAST_RETURN_CODE_LENGTH));
		checkArgument(
				shortChoiceReturnCodesCopy.stream().flatMap(
						Collection::stream).allMatch(cc -> cc.length() == SHORT_CHOICE_RETURN_CODE_LENGTH),
				String.format("Short Choice Return Codes values must have a length of %s.", SHORT_CHOICE_RETURN_CODE_LENGTH));
		checkArgument(shortVoteCastReturnCodesCopy.stream().allMatch(vcc -> vcc.length() == SHORT_VOTE_CAST_RETURN_CODE_LENGTH),
				String.format("Short Vote Cast Return Codes values must have a length of %s.", SHORT_VOTE_CAST_RETURN_CODE_LENGTH));

		// Elements size checks.
		checkArgument(shortChoiceReturnCodesCopy.size() == shortVoteCastReturnCodesCopy.size(),
				"Short Choice Return Codes and short Vote Cast Return Codes must have the same number of elements.");

		// Expected CMtable size : N_E * (n + 1)
		final int expectedReturnCodesMappingTableSize = shortChoiceReturnCodesCopy.size() * (shortChoiceReturnCodesCopy.get(0).size() + 1);
		checkArgument(returnCodesMappingTable.size() == expectedReturnCodesMappingTableSize,
				String.format("Return Codes Mapping table must have a size of %s.", expectedReturnCodesMappingTableSize));

		this.returnCodesMappingTable = returnCodesMappingTableCopy;
		this.shortChoiceReturnCodes = shortChoiceReturnCodesCopy;
		this.shortVoteCastReturnCodes = shortVoteCastReturnCodesCopy;
	}

	public SortedMap<String, String> getReturnCodesMappingTable() {
		return ImmutableSortedMap.copyOf(returnCodesMappingTable);
	}

	public List<List<String>> getShortChoiceReturnCodes() {
		return new ArrayList<>(shortChoiceReturnCodes);
	}

	public List<String> getShortVoteCastReturnCodes() {
		return shortVoteCastReturnCodes;
	}

	public static class Builder {
		private SortedMap<String, String> returnCodesMappingTable;
		private List<List<String>> shortChoiceReturnCodes;
		private List<String> shortVoteCastReturnCodes;

		public Builder setReturnCodesMappingTable(final SortedMap<String, String> returnCodesMappingTable) {
			this.returnCodesMappingTable = returnCodesMappingTable;
			return this;
		}

		public Builder setShortChoiceReturnCodes(final List<List<String>> shortChoiceReturnCodes) {
			this.shortChoiceReturnCodes = shortChoiceReturnCodes;
			return this;
		}

		public Builder setShortVoteCastReturnCodes(final List<String> shortVoteCastReturnCodes) {
			this.shortVoteCastReturnCodes = shortVoteCastReturnCodes;
			return this;
		}

		public GenCMTableOutput build() {
			return new GenCMTableOutput(returnCodesMappingTable, shortChoiceReturnCodes, shortVoteCastReturnCodes);
		}
	}
}
