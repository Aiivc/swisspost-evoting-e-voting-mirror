/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.service.BallotProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * The Class BallotFullDataImportHandler.
 */
@Component
public class BallotFullDataImportHandler {

	/**
	 * The ballot data import transformer.
	 */
	@Autowired
	private BallotDataImportTransformer ballotDataImportTransformer;

	/**
	 * The ballot proxy.
	 */
	@Autowired
	private BallotProxy ballotProxy;

	/**
	 * Do ballots create.
	 *
	 * @param electionEventImport               the election event import
	 * @param electionEventId                   the election event id
	 * @param ballotIdsAndExternalIdsRelations  the ballot ids and external ids relations
	 * @param contestIdsAndExternalIdsRelations the contest ids and external ids relations
	 * @param errors                            the errors
	 */
	public void doBallotsCreate(final ElectionEventImport electionEventImport, final String electionEventId,
			final Map<String, String> ballotIdsAndExternalIdsRelations, final Map<String, String> contestIdsAndExternalIdsRelations,
			final List<ResponseError> errors) {

		if (electionEventImport.getBallots() == null) {
			return;
		}

		for (final BallotImport ballotImport : electionEventImport.getBallots()) {

			final CreateUpdateBallotRequest createBallotRequest = ballotDataImportTransformer
					.fromImportToBallotCreateRequest(ballotImport, electionEventId);

			final CreateBallotResponse createBallotResponse = ballotProxy.createBallot(createBallotRequest);

			if (!createBallotResponse.getErrors().isEmpty()) {
				errors.addAll(createBallotResponse.getErrors());
				return;
			}
			ballotIdsAndExternalIdsRelations.put(ballotImport.getEntityId(), createBallotResponse.getId());

			doBallotUpdate(createBallotResponse.getId(), electionEventId, ballotImport, contestIdsAndExternalIdsRelations, errors);
		}
	}

	/**
	 * Do ballot update.
	 *
	 * @param ballotId                          the ballot id
	 * @param electionEventId                   the election event id
	 * @param ballotImport                      the ballot import
	 * @param contestIdsAndExternalIdsRelations the contest ids and external ids relations
	 * @param errors                            the errors
	 */
	private void doBallotUpdate(final String ballotId, final String electionEventId, final BallotImport ballotImport,
			final Map<String, String> contestIdsAndExternalIdsRelations, final List<ResponseError> errors) {

		final CreateUpdateBallotRequest updateBallotRequest = ballotDataImportTransformer
				.fromImportToBallotUpdateRequest(ballotImport, contestIdsAndExternalIdsRelations, electionEventId);

		final BallotListResource ballotListResource = ballotProxy.updateBallots(updateBallotRequest, "id", ballotId);
		if (!ballotListResource.getErrors().isEmpty()) {
			errors.addAll(ballotListResource.getErrors());
			return;
		}
	}
}
