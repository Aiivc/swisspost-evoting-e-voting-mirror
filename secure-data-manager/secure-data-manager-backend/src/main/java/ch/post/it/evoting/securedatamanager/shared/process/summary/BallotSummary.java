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

public record BallotSummary(String ballotIdentification, int ballotPosition, ImmutableMap<String, String> ballotDescription,
                            ImmutableList<QuestionSummary> questions) {

	public BallotSummary {
		validateXsToken(ballotIdentification);
		checkArgument(ballotPosition >= 0, "The ballot position must be positive.");
		validateLanguageMap(checkNotNull(ballotDescription).entrySet().stream()
				.collect(ImmutableMap.toImmutableMap(entry -> Language.valueOfInsensitive(entry.key()), ImmutableMap.Entry::value)));
		checkNotNull(questions);
	}
}
