/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.Map;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;

/**
 * The Class VotingCardSetDataImportTransformer.
 */
@Component
public class VotingCardSetDataImportTransformer {

	/**
	 * From import to ballot box create request.
	 *
	 * @param votingCardSetImport the voting card set import
	 * @param electionEventId     the election event id
	 * @return the creates the update voting card set request
	 */
	public CreateUpdateVotingCardSetRequest fromImportToBallotBoxCreateRequest(final VotingCardSetImport votingCardSetImport,
			final String electionEventId) {

		final CreateUpdateVotingCardSetRequest createUpdateVotingCardSetRequest = new CreateUpdateVotingCardSetRequest();

		createUpdateVotingCardSetRequest.setTitle(votingCardSetImport.getTitle());
		createUpdateVotingCardSetRequest.setAlias(votingCardSetImport.getAlias());
		createUpdateVotingCardSetRequest.setDescription(votingCardSetImport.getDescription());
		createUpdateVotingCardSetRequest.setRequestedVotingCardsNumber(votingCardSetImport.getNumberOfVotingCardsToGenerate());
		createUpdateVotingCardSetRequest.setMode("create");
		createUpdateVotingCardSetRequest.setElectionEventId(electionEventId);

		return createUpdateVotingCardSetRequest;
	}

	/**
	 * From import to ballot box update request.
	 *
	 * @param votingCardSetImport      the voting card set import
	 * @param ballotBoxIdsAliasCreated the ballot box ids alias created
	 * @param electionEventId          the election event id
	 * @return the creates the update voting card set request
	 */
	public CreateUpdateVotingCardSetRequest fromImportToBallotBoxUpdateRequest(final VotingCardSetImport votingCardSetImport,
			final Map<String, String> ballotBoxIdsAliasCreated, final String electionEventId) {

		// Update VotingCardSet
		final CreateUpdateVotingCardSetRequest updateVotingCardSetRequest = new CreateUpdateVotingCardSetRequest();

		updateVotingCardSetRequest.setTitle(votingCardSetImport.getTitle());
		updateVotingCardSetRequest.setAlias(votingCardSetImport.getAlias());
		updateVotingCardSetRequest.setDescription(votingCardSetImport.getDescription());
		updateVotingCardSetRequest.setRequestedVotingCardsNumber(votingCardSetImport.getNumberOfVotingCardsToGenerate());
		if (votingCardSetImport.getBallotBox() != null) {

			final String boundBallotBoxId = ballotBoxIdsAliasCreated.get(votingCardSetImport.getBallotBox().getEntityId());

			if (boundBallotBoxId != null) {
				updateVotingCardSetRequest.setBoundBallotBoxId(boundBallotBoxId);
			}
		}
		updateVotingCardSetRequest.setMode("update");
		updateVotingCardSetRequest.setElectionEventId(electionEventId);

		return updateVotingCardSetRequest;
	}
}
