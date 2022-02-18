/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ChoiceCodesKeysResponse;

public interface ChoiceCodesKeyGenerationService {

	ChoiceCodesKeysResponse requestChoiceCodesKeyGeneration(final String electionEventId, final List<String> votingCardSets);

}
