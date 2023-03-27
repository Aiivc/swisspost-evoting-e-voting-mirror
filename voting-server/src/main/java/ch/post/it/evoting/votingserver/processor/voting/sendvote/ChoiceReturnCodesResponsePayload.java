/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.sendvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

public record ChoiceReturnCodesResponsePayload(List<String> choiceReturnCodes) {

	private static final int CHOICE_RETURN_CODE_LENGTH = 4;

	public ChoiceReturnCodesResponsePayload(final List<String> choiceReturnCodes) {
		checkNotNull(choiceReturnCodes).forEach(Preconditions::checkNotNull);
		this.choiceReturnCodes = List.copyOf(choiceReturnCodes);

		checkArgument(!this.choiceReturnCodes.isEmpty(), "There must be at least one Choice Return Codes.");
		checkArgument(this.choiceReturnCodes.stream().parallel().allMatch(cc -> cc.matches("^[0-9]{" + CHOICE_RETURN_CODE_LENGTH + "}$")),
				"The Choice Return Codes must be only digits and have a length of " + CHOICE_RETURN_CODE_LENGTH);
	}

	@Override
	public List<String> choiceReturnCodes() {
		return List.copyOf(choiceReturnCodes);
	}
}
