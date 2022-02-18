/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;

/**
 * The Class ElectoralAuthorityDataImportTransformer.
 */
@Component
class ElectoralAuthorityDataImportTransformer {

	/**
	 * From import to electoral authority create request.
	 *
	 * @param electoralAuthorityImport the electoral authority import
	 * @param electionEventId          the election event id
	 * @return the creates the update electoral authority request
	 */
	public CreateUpdateElectoralAuthorityRequest fromImportToElectoralAuthorityCreateRequest(final ElectoralAuthorityImport electoralAuthorityImport,
			final String electionEventId) {

		final CreateUpdateElectoralAuthorityRequest createElectoralAuthorityRequest = new CreateUpdateElectoralAuthorityRequest();
		createElectoralAuthorityRequest.setTitle(electoralAuthorityImport.getTitle());
		createElectoralAuthorityRequest.setDescription(electoralAuthorityImport.getDescription());
		createElectoralAuthorityRequest.setAlias(electoralAuthorityImport.getAlias());
		createElectoralAuthorityRequest.setMinimumThreshold(electoralAuthorityImport.getMinimumThreshold());
		// Create Electoral Authorities board members
		for (int i = 0; i < electoralAuthorityImport.getElectoralBoard().size(); i++) {
			final BoardMember boardMember = new BoardMember();
			boardMember.setMemberName(electoralAuthorityImport.getElectoralBoard().get(i));
			boardMember.setOrder(i);
			createElectoralAuthorityRequest.getElectoralBoardMembers().add(boardMember);
		}
		createElectoralAuthorityRequest.setElectionEventId(electionEventId);
		createElectoralAuthorityRequest.setMode("create");
		return createElectoralAuthorityRequest;
	}
}
