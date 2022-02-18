/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.Map;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;

/**
 * The Class BallotDataImportTransformer.
 */
@Component
class BallotDataImportTransformer {

	/**
	 * From import to ballot create request.
	 *
	 * @param ballotImport    the ballot import
	 * @param electionEventId the election event id
	 * @return the creates the update ballot request
	 */
	public CreateUpdateBallotRequest fromImportToBallotCreateRequest(final BallotImport ballotImport, final String electionEventId) {

		final CreateUpdateBallotRequest createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setTitle(ballotImport.getTitle());
		createUpdateBallotRequest.setAlias(ballotImport.getAlias());
		createUpdateBallotRequest.setDescription(ballotImport.getDescription());
		createUpdateBallotRequest.setElectionEventId(electionEventId);
		createUpdateBallotRequest.setMode("create");

		return createUpdateBallotRequest;
	}

	/**
	 * From import to ballot update request.
	 *
	 * @param ballotImport           the ballot import
	 * @param contestIdsAliasCreated the contest ids alias created
	 * @param electionEventId        the election event id
	 * @return the creates the update ballot request
	 */
	public CreateUpdateBallotRequest fromImportToBallotUpdateRequest(final BallotImport ballotImport,
			final Map<String, String> contestIdsAliasCreated, final String electionEventId) {

		final CreateUpdateBallotRequest createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setTitle(ballotImport.getTitle());
		createUpdateBallotRequest.setAlias(ballotImport.getAlias());
		createUpdateBallotRequest.setDescription(ballotImport.getDescription());

		if (ballotImport.getContests() != null) {
			for (final ImportedObjectRelation importedObjectRelation : ballotImport.getContests()) {

				final String boundContestId = contestIdsAliasCreated.get(importedObjectRelation.getEntityId());

				if (boundContestId != null) {
					createUpdateBallotRequest.getBoundContestIds().add(boundContestId);
				}
			}
		}
		createUpdateBallotRequest.setElectionEventId(electionEventId);
		createUpdateBallotRequest.setMode("update");
		return createUpdateBallotRequest;
	}
}
