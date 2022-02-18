/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestResponse;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.service.ContestProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * The Class ContestDataImportHandler.
 */
@Component
class ContestFullDataImportHandler {

	/**
	 * The contest data import transformer.
	 */
	@Autowired
	private ContestDataImportTransformer contestDataImportTransformer;

	/**
	 * The contest proxy.
	 */
	@Autowired
	private ContestProxy contestProxy;

	/**
	 * Do contests create.
	 *
	 * @param electionEventImport               the election event import
	 * @param electionEventId                   the election event id
	 * @param contestIdsAndExternalIdsRelations the contest ids and external ids relations
	 * @param errors                            the errors
	 */
	public void doContestsCreate(final ElectionEventImport electionEventImport, final String electionEventId,
			final Map<String, String> contestIdsAndExternalIdsRelations, final List<ResponseError> errors) {

		CreateContestResponse createContestResponse;

		if (electionEventImport.getContests() == null) {
			return;
		}

		for (final ContestImport contestImport : electionEventImport.getContests()) {

			createContestResponse =

					doContestCreate(contestImport, electionEventId, contestIdsAndExternalIdsRelations, errors);

			if (!createContestResponse.getErrors().isEmpty()) {
				return;
			}

			// TODO: Import what was updated here -> Translations?
			doContestsUpdate(createContestResponse.getId(), electionEventId, contestImport, electionEventImport, errors);
		}
	}

	/**
	 * Do contest create.
	 *
	 * @param contestImport                     the contest import
	 * @param electionEventId                   the election event id
	 * @param contestIdsAndExternalIdsRelations the contest ids and external ids relations
	 * @param errors                            the errors
	 * @return the creates the contest response
	 */
	private CreateContestResponse doContestCreate(final ContestImport contestImport, final String electionEventId,
			final Map<String, String> contestIdsAndExternalIdsRelations, final List<ResponseError> errors) {

		final CreateUpdateContestRESTRequest createVotationRESTRequest = contestDataImportTransformer
				.fromImportToContestCreateRequest(contestImport, electionEventId);

		final CreateContestResponse createContestResponse = contestProxy.createContest(createVotationRESTRequest);

		if (!createContestResponse.getErrors().isEmpty()) {
			errors.addAll(createContestResponse.getErrors());
			return createContestResponse;
		}
		contestIdsAndExternalIdsRelations.put(contestImport.getEntityId(), createContestResponse.getId());

		return createContestResponse;
	}

	/**
	 * Do contests update.
	 *
	 * @param contestId           the contest id
	 * @param electionEventId     the election event id
	 * @param contestImport       the contest import
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void doContestsUpdate(final String contestId, final String electionEventId, final ContestImport contestImport,
			final ElectionEventImport electionEventImport, final List<ResponseError> errors) {

		final CreateUpdateContestRESTRequest updateContestRESTRequest = contestDataImportTransformer
				.fromImportToContestUpdateRequest(contestImport, electionEventId, electionEventImport.getTranslations());

		final ContestListRESTResource contestListResource = contestProxy
				.updateContestTranslations(updateContestRESTRequest, "id", contestId, electionEventId);

		if (!contestListResource.getErrors().isEmpty()) {
			errors.addAll(contestListResource.getErrors());

		}
	}

}
