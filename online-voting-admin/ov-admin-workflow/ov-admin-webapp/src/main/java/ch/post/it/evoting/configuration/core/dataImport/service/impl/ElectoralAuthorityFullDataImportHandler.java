/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;

/**
 * The Class ElectoralAuthorityFullDataImportHandler.
 */
@Component
public class ElectoralAuthorityFullDataImportHandler {

	/**
	 * The electoral authority data import transformer.
	 */
	@Autowired
	private ElectoralAuthorityDataImportTransformer electoralAuthorityDataImportTransformer;

	/**
	 * The electoral authority proxy.
	 */
	@Autowired
	private ElectoralAuthorityProxy electoralAuthorityProxy;

	/**
	 * Do electoral authority create.
	 *
	 * @param electionEventImport                           the election event import
	 * @param electionEventId                               the election event id
	 * @param electoralAuthoritiesIdsAndExternalIdsRelation the electoral authorities ids and external
	 *                                                      ids relation
	 * @param errors                                        the errors
	 */
	public void doElectoralAuthorityCreate(final ElectionEventImport electionEventImport, final String electionEventId,
			final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelation, final List<ResponseError> errors) {

		if (electionEventImport.getElectoralAuthorities() == null) {
			return;
		}

		for (ElectoralAuthorityImport electoralAuthorityImport : electionEventImport.getElectoralAuthorities()) {

			CreateUpdateElectoralAuthorityRequest createElectoralAuthorityRequest = electoralAuthorityDataImportTransformer
					.fromImportToElectoralAuthorityCreateRequest(electoralAuthorityImport, electionEventId);

			CreateElectoralAuthorityResponse createElectoralAuthorityResponse = electoralAuthorityProxy
					.createElectoralAuthority(createElectoralAuthorityRequest);
			if (!createElectoralAuthorityResponse.getErrors().isEmpty()) {
				errors.addAll(createElectoralAuthorityResponse.getErrors());
				return;
			}
			electoralAuthoritiesIdsAndExternalIdsRelation.put(electoralAuthorityImport.getEntityId(), createElectoralAuthorityResponse.getId());
		}
	}
}
