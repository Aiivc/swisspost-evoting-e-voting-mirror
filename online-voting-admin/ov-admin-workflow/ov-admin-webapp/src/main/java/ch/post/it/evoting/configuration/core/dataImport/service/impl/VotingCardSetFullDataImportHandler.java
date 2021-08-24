/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetProxy;

/**
 * The Class VotingCardSetFullDataImportHandler.
 */
@Component
public class VotingCardSetFullDataImportHandler {

	/**
	 * The voting card set data import transformer.
	 */
	@Autowired
	private VotingCardSetDataImportTransformer votingCardSetDataImportTransformer;

	/**
	 * The voting card set proxy.
	 */
	@Autowired
	private VotingCardSetProxy votingCardSetProxy;

	/**
	 * Do voting card set create.
	 *
	 * @param electionEventImport                     the election event import
	 * @param electionEventId                         the election event id
	 * @param votingCardSetIdsAndExternalIdsRelations the voting card set ids and external ids
	 *                                                relations
	 * @param ballotBoxIdsAndExternalIdsRelations     the ballot box ids and external ids relations
	 * @param errors                                  the errors
	 */
	public void doVotingCardSetCreate(final ElectionEventImport electionEventImport, final String electionEventId,
			final Map<String, String> votingCardSetIdsAndExternalIdsRelations, final Map<String, String> ballotBoxIdsAndExternalIdsRelations,
			final List<ResponseError> errors) {

		if (electionEventImport.getVotingCardSets() == null) {
			return;
		}

		for (VotingCardSetImport votingCardSetImport : electionEventImport.getVotingCardSets()) {

			CreateUpdateVotingCardSetRequest createVotingCardSetRequest = votingCardSetDataImportTransformer
					.fromImportToBallotBoxCreateRequest(votingCardSetImport, electionEventId);

			CreateVotingCardSetResponse createVotingCardSetResponse = votingCardSetProxy.createVotingCardSet(createVotingCardSetRequest);
			if (!createVotingCardSetResponse.getErrors().isEmpty()) {
				errors.addAll(createVotingCardSetResponse.getErrors());
				return;
			}
			votingCardSetIdsAndExternalIdsRelations.put(votingCardSetImport.getEntityId(), createVotingCardSetResponse.getId());

			doVotingCardSetUpdate(createVotingCardSetResponse.getId(), electionEventId, votingCardSetImport, ballotBoxIdsAndExternalIdsRelations,
					errors);
		}
	}

	/**
	 * Do voting card set update.
	 *
	 * @param votingCardSetId                     the voting card set id
	 * @param electionEventId                     the election event id
	 * @param votingCardSetImport                 the voting card set import
	 * @param ballotBoxIdsAndExternalIdsRelations the ballot box ids and external ids relations
	 * @param errors                              the errors
	 */
	private void doVotingCardSetUpdate(final String votingCardSetId, final String electionEventId, final VotingCardSetImport votingCardSetImport,
			final Map<String, String> ballotBoxIdsAndExternalIdsRelations, final List<ResponseError> errors) {

		CreateUpdateVotingCardSetRequest updateVotingCardSetRequest = votingCardSetDataImportTransformer
				.fromImportToBallotBoxUpdateRequest(votingCardSetImport, ballotBoxIdsAndExternalIdsRelations, electionEventId);

		VotingCardSetListResource votingCardSetListResource = votingCardSetProxy
				.updateVotingCardSets(updateVotingCardSetRequest, "id", votingCardSetId, electionEventId);
		if (!votingCardSetListResource.getErrors().isEmpty()) {
			errors.addAll(votingCardSetListResource.getErrors());
			return;
		}
	}
}
