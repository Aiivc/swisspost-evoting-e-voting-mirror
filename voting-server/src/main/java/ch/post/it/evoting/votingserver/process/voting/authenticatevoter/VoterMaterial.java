/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.authenticatevoter;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_CHOICE_RETURN_CODE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_VOTE_CAST_RETURN_CODE_LENGTH;

import com.fasterxml.jackson.annotation.JsonInclude;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.votingserver.process.voting.sendvote.EncryptedAbstentionVector;

/**
 * Holds the information needed by the voting client during authentication. The presence of fields depends on if it is (and when) a re-login.
 * <p>
 * <ul>
 *     <li>first authentication: only {@code presentationGroups} is present.</li>
 *     <li>authentication after vote has been sent, before confirmed: {@code presentationGroups}, {@code shortChoiceReturnCodes} and {@code encryptedAbstentionVector} are present.</li>
 *     <li>authentication after vote has been confirmed: only {@code shortVoteCastReturnCode} is present.</li>
 * </ul>
 *
 * @param presentationGroups        the presentation group list containing the votesText and electionsTexts.
 * @param shortChoiceReturnCodes    the short Choice Return Codes. Non-null after vote has been sent but before cast. Must be non-empty.
 * @param encryptedAbstentionVector the encrypted abstention vector. Non-null after vote has been sent but before cast.
 * @param shortVoteCastReturnCode   the short Vote Cast Return Code. Non-null after vote has been cast.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VoterMaterial(ImmutableList<PresentationGroup> presentationGroups, ImmutableList<String> shortChoiceReturnCodes,
                            EncryptedAbstentionVector encryptedAbstentionVector, String shortVoteCastReturnCode) {

	/**
	 * @throws IllegalArgumentException if {@code presentationGroups} or {@code shortChoiceReturnCodes} is non-null but empty.
	 */
	public VoterMaterial {
		if (shortChoiceReturnCodes != null) {
			checkArgument(!shortChoiceReturnCodes.isEmpty(), "There must be at least one short Choice Return Code.");
			checkArgument(shortChoiceReturnCodes.stream()
							.allMatch(shortChoiceReturnCode -> shortChoiceReturnCode.matches("^[0-9]{" + SHORT_CHOICE_RETURN_CODE_LENGTH + "}$")),
					"The short Choice Return Codes must be only digits and have a length of " + SHORT_CHOICE_RETURN_CODE_LENGTH);
			checkNotNull(encryptedAbstentionVector);
		}
		if (shortVoteCastReturnCode != null) {
			checkArgument(shortVoteCastReturnCode.matches("^[0-9]{" + SHORT_VOTE_CAST_RETURN_CODE_LENGTH + "}$"),
					"The short Vote Cast Return Code must be only digits and have a length of " + SHORT_VOTE_CAST_RETURN_CODE_LENGTH);
		}
	}

	/**
	 * First authentication case.
	 *
	 * @throws NullPointerException     if {@code presentationGroups} is {@code null}.
	 * @throws IllegalArgumentException if {@code presentationGroups} is empty.
	 */
	public VoterMaterial(final ImmutableList<PresentationGroup> presentationGroups) {
		checkNotNull(presentationGroups);
		checkArgument(!presentationGroups.isEmpty(), "There must be at least one presentationGroup.");

		this(presentationGroups, null, null, null);
	}

	/**
	 * Authentication after vote has been sent.
	 *
	 * @throws NullPointerException     if any parameter is {@code null}.
	 * @throws IllegalArgumentException if {@code presentationGroups} is empty.
	 */
	public VoterMaterial(final ImmutableList<PresentationGroup> presentationGroups, final ImmutableList<String> shortChoiceReturnCodes,
			final EncryptedAbstentionVector encryptedAbstentionVector) {

		checkNotNull(presentationGroups);
		checkArgument(!presentationGroups.isEmpty(), "There must be at least one presentationGroup.");
		checkNotNull(encryptedAbstentionVector);

		this(presentationGroups, shortChoiceReturnCodes, encryptedAbstentionVector, null);
	}

	/**
	 * Authentication after vote has been confirmed.
	 *
	 * @throws NullPointerException if {@code shortVoteCastReturnCode} is null.
	 */
	public VoterMaterial(final String shortVoteCastReturnCode) {
		checkNotNull(shortVoteCastReturnCode);

		this(ImmutableList.emptyList(), null, null, shortVoteCastReturnCode);
	}

}
