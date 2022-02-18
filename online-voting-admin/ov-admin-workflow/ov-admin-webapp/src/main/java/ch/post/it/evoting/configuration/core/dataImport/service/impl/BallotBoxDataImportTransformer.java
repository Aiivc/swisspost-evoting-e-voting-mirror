/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.Map;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;

/**
 * The Class BallotBoxDataImportTransformer.
 */
@Component
class BallotBoxDataImportTransformer {

	/**
	 * From import to ballot box create request.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @param electionEventId the election event id
	 * @return the creates the update ballot box request
	 */
	public CreateUpdateBallotBoxRequest fromImportToBallotBoxCreateRequest(final BallotBoxImport ballotBoxImport, final String electionEventId) {

		final CreateUpdateBallotBoxRequest createUpdateBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		createUpdateBallotBoxRequest.setTitle(ballotBoxImport.getTitle());
		createUpdateBallotBoxRequest.setAlias(ballotBoxImport.getAlias());
		createUpdateBallotBoxRequest.setDescription(ballotBoxImport.getDescription());
		createUpdateBallotBoxRequest.setDateFrom(ballotBoxImport.getDateFrom());
		createUpdateBallotBoxRequest.setDateTo(ballotBoxImport.getDateTo());
		createUpdateBallotBoxRequest.setTimeZone(ballotBoxImport.getTimeZone());
		createUpdateBallotBoxRequest.setMode("create");
		createUpdateBallotBoxRequest.setElectionEventId(electionEventId);
		createUpdateBallotBoxRequest.setTest(getBallotBoxTestFlag(ballotBoxImport));
		createUpdateBallotBoxRequest.setGracePeriod(ballotBoxImport.getGracePeriod());

		return createUpdateBallotBoxRequest;
	}

	/**
	 * From import to ballot box update request.
	 *
	 * @param ballotBoxImport                     the ballot box import
	 * @param ballotIdsAliasCreated               the ballot ids alias created
	 * @param electoralAuthoritiesIdsAliasCreated the electoral authorities ids alias created
	 * @param electionEventId                     the election event id
	 * @return the creates the update ballot box request
	 */
	public CreateUpdateBallotBoxRequest fromImportToBallotBoxUpdateRequest(final BallotBoxImport ballotBoxImport,
			final Map<String, String> ballotIdsAliasCreated, final Map<String, String> electoralAuthoritiesIdsAliasCreated,
			final String electionEventId) {

		// Update BallotBox
		final CreateUpdateBallotBoxRequest createUpdateBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		createUpdateBallotBoxRequest.setTitle(ballotBoxImport.getTitle());
		createUpdateBallotBoxRequest.setAlias(ballotBoxImport.getAlias());
		createUpdateBallotBoxRequest.setDescription(ballotBoxImport.getDescription());
		createUpdateBallotBoxRequest.setDateFrom(ballotBoxImport.getDateFrom());
		createUpdateBallotBoxRequest.setDateTo(ballotBoxImport.getDateTo());
		createUpdateBallotBoxRequest.setMode("update");
		createUpdateBallotBoxRequest.setTimeZone(ballotBoxImport.getTimeZone());
		createUpdateBallotBoxRequest.setTest(getBallotBoxTestFlag(ballotBoxImport));
		createUpdateBallotBoxRequest.setGracePeriod(ballotBoxImport.getGracePeriod());
		if (ballotBoxImport.getBallot() != null) {

			final String boundBallotId = ballotIdsAliasCreated.get(ballotBoxImport.getBallot().getEntityId());

			if (boundBallotId != null) {
				createUpdateBallotBoxRequest.setBoundBallotId(boundBallotId);
			}
		}
		if (ballotBoxImport.getElectoralAuthority() != null) {

			final String boundElectoralAuthorityId = electoralAuthoritiesIdsAliasCreated.get(ballotBoxImport.getElectoralAuthority().getEntityId());

			if (boundElectoralAuthorityId != null) {
				createUpdateBallotBoxRequest.setBoundElectoralAuthorityId(boundElectoralAuthorityId);
			}
		}
		createUpdateBallotBoxRequest.setElectionEventId(electionEventId);

		return createUpdateBallotBoxRequest;
	}

	/**
	 * Gets the ballot box test flag.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @return the ballot box test flag
	 */
	private String getBallotBoxTestFlag(final BallotBoxImport ballotBoxImport) {
		final String value;
		if (ballotBoxImport.getTest() == null) {
			value = "false";
		} else {
			value = ballotBoxImport.getTest();
		}
		return value;
	}
}
