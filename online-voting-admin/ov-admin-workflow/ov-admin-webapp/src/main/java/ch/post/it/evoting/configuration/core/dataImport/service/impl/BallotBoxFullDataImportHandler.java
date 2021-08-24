/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * The Class BallotBoxFullDataImportHandler.
 */
@Component
public class BallotBoxFullDataImportHandler {

	/**
	 * The ballot box data import transformer.
	 */
	@Autowired
	private BallotBoxDataImportTransformer ballotBoxDataImportTransformer;

	/**
	 * The ballot box proxy.
	 */
	@Autowired
	private BallotBoxProxy ballotBoxProxy;

	/**
	 * Do ballot box create.
	 *
	 * @param electionEventImport                            the election event import
	 * @param electionEventId                                the election event id
	 * @param ballotBoxIdsAndExternalIdsRelations            the ballot box ids and external ids relations
	 * @param ballotIdsAndExternalIdsRelations               the ballot ids and external ids relations
	 * @param electoralAuthoritiesIdsAndExternalIdsRelations the electoral authorities ids and
	 *                                                       external ids relations
	 * @param errors                                         the errors
	 */
	public void doBallotBoxCreate(final ElectionEventImport electionEventImport, final String electionEventId,
			final Map<String, String> ballotBoxIdsAndExternalIdsRelations, final Map<String, String> ballotIdsAndExternalIdsRelations,
			final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelations, final List<ResponseError> errors) {

		if (electionEventImport.getBallotBoxes() == null) {
			return;
		}

		for (BallotBoxImport ballotBoxImport : electionEventImport.getBallotBoxes()) {

			CreateUpdateBallotBoxRequest createBallotBoxRequest = ballotBoxDataImportTransformer
					.fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId);

			CreateBallotBoxResponse createBallotBoxResponse = ballotBoxProxy.createBallotBox(createBallotBoxRequest);
			if (!createBallotBoxResponse.getErrors().isEmpty()) {
				errors.addAll(createBallotBoxResponse.getErrors());
				return;
			}
			ballotBoxIdsAndExternalIdsRelations.put(ballotBoxImport.getEntityId(), createBallotBoxResponse.getId());

			doBallotBoxUpdate(createBallotBoxResponse.getId(), electionEventId, ballotBoxImport, ballotIdsAndExternalIdsRelations,
					electoralAuthoritiesIdsAndExternalIdsRelations, errors);
		}
	}

	/**
	 * Do ballot box update.
	 *
	 * @param ballotBoxId                                    the ballot box id
	 * @param electionEventId                                the election event id
	 * @param ballotBoxImport                                the ballot box import
	 * @param ballotIdsAndExternalIdsRelations               the ballot ids and external ids relations
	 * @param electoralAuthoritiesIdsAndExternalIdsRelations the electoral authorities ids and
	 *                                                       external ids relations
	 * @param errors                                         the errors
	 */
	private void doBallotBoxUpdate(final String ballotBoxId, final String electionEventId, final BallotBoxImport ballotBoxImport,
			final Map<String, String> ballotIdsAndExternalIdsRelations, final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelations,
			final List<ResponseError> errors) {

		CreateUpdateBallotBoxRequest updateBallotBoxRequest = ballotBoxDataImportTransformer
				.fromImportToBallotBoxUpdateRequest(ballotBoxImport, ballotIdsAndExternalIdsRelations, electoralAuthoritiesIdsAndExternalIdsRelations,
						electionEventId);

		BallotBoxListResource ballotBoxListResource = ballotBoxProxy.updateBallotBoxes(updateBallotBoxRequest, "id", ballotBoxId, electionEventId);
		if (!ballotBoxListResource.getErrors().isEmpty()) {
			errors.addAll(ballotBoxListResource.getErrors());
			return;
		}
	}
}
