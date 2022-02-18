/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest.MODE_TYPE;
import ch.post.it.evoting.configuration.core.commons.application.properties.ConfigPropertiesNames;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;

/**
 * The Class ElectionEventDataImportTransformer.
 */
@Component
class ElectionEventDataImportTransformer {

	/**
	 * From import to election event create request.
	 *
	 * @param electionEventImport the election event import
	 * @return the creates the update election event request
	 */
	public CreateUpdateElectionEventRequest fromImportToElectionEventCreateRequest(final ElectionEventImport electionEventImport,
			final EncriptionParametersImportRequest encriptionParametersImportRequest, final Stream<String> representations,
			final byte[] representationsFile, final byte[] representationsFileSignature, final byte[] encryptionParametersJWTFile) {

		final CreateUpdateElectionEventRequest createElectionEventRequest = new CreateUpdateElectionEventRequest();
		createElectionEventRequest.setTitle(electionEventImport.getTitle());
		createElectionEventRequest.setAlias(electionEventImport.getAlias());
		createElectionEventRequest.setDescription(electionEventImport.getDescription());
		createElectionEventRequest.setDateFrom(electionEventImport.getDateFrom());
		createElectionEventRequest.setDateTo(electionEventImport.getDateTo());
		createElectionEventRequest.setTimeZone(electionEventImport.getTimeZone());
		createElectionEventRequest.setMode(MODE_TYPE.CREATE);
		createElectionEventRequest.setSkipDefaultDataCreationSet(true);
		createElectionEventRequest.setGracePeriod(electionEventImport.getGracePeriod());
		createElectionEventRequest.setTenantId(PropertiesLoader.getProperty(ConfigPropertiesNames.TENANT_ID.getNameKeyword()));

		createElectionEventRequest.setP(encriptionParametersImportRequest.getP());
		createElectionEventRequest.setQ(encriptionParametersImportRequest.getQ());
		createElectionEventRequest.setSeed(encriptionParametersImportRequest.getSeed());
		createElectionEventRequest.setG(encriptionParametersImportRequest.getG());
		createElectionEventRequest.setpCounter(encriptionParametersImportRequest.getpCounter());
		createElectionEventRequest.setqCounter(encriptionParametersImportRequest.getqCounter());

		createElectionEventRequest.setRepresentations(representations);
		createElectionEventRequest.setRepresentationsFile(representationsFile);
		createElectionEventRequest.setRepresentationsFileSignature(representationsFileSignature);
		createElectionEventRequest.setEncryptionParametersFile(encryptionParametersJWTFile);

		return createElectionEventRequest;
	}
}
