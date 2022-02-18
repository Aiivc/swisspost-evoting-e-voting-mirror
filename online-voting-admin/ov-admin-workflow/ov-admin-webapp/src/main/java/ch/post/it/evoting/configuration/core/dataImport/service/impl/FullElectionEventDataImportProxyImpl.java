/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.configuration.core.commons.application.properties.ConfigPropertiesNames;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataImportProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;

/**
 * The Class FullElectionEventDataImportProxyImpl.
 */
@Service
public class FullElectionEventDataImportProxyImpl implements FullElectionEventDataImportProxy {

	/**
	 * The Constant IMPORT.
	 */
	private static final String IMPORT = "Import";

	/**
	 * The contest data import handler.
	 */
	@Autowired
	private ContestFullDataImportHandler contestDataImportHandler;

	/**
	 * The ballot full data import handler.
	 */
	@Autowired
	private BallotFullDataImportHandler ballotFullDataImportHandler;

	/**
	 * The electoral authority full data import handler.
	 */
	@Autowired
	private ElectoralAuthorityFullDataImportHandler electoralAuthorityFullDataImportHandler;

	/**
	 * The ballot box full data import handler.
	 */
	@Autowired
	private BallotBoxFullDataImportHandler ballotBoxFullDataImportHandler;

	/**
	 * The voting card set full data import handler.
	 */
	@Autowired
	private VotingCardSetFullDataImportHandler votingCardSetFullDataImportHandler;

	/**
	 * The full election event data import validator.
	 */
	@Autowired
	private FullElectionEventDataImportValidator fullElectionEventDataImportValidator;

	/**
	 * The election event data import transformer.
	 */
	@Autowired
	private ElectionEventDataImportTransformer electionEventDataImportTransformer;

	/**
	 * The election event proxy.
	 */
	@Autowired
	private ElectionEventProxy electionEventProxy;

	/**
	 * Store imported data.
	 *
	 * @param fullElectionEventDataImportRequest the full election event data import request
	 * @return the full election event import response
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy exception
	 */
	@Override
	@Transactional(rollbackFor = { FullElectionEventDataImportProxyException.class })
	public FullElectionEventImportResponse storeImportedData(final FullElectionEventDataImportRequest fullElectionEventDataImportRequest,
			final EncriptionParametersImportRequest encriptionParametersImportRequest, final Stream<String> representations,
			final byte[] representationsFile, final byte[] representationsFileSignature, final byte[] encryptionParametersJWTFile)
			throws FullElectionEventDataImportProxyException {

		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		fullElectionEventDataImportValidator.validate(fullElectionEventDataImportRequest, errorsHolder);

		final FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();

		if (errorsHolder.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(fullElectionEventImportResponse.getErrors(), IMPORT, errorsHolder.getFieldErrors());
			throw new FullElectionEventDataImportProxyException(fullElectionEventImportResponse);
		} else if (errorsHolder.hasErrors()) {
			ErrorResults.buildAllErrors(fullElectionEventImportResponse.getErrors(), IMPORT, errorsHolder.getAllErrors());
			throw new FullElectionEventDataImportProxyException(fullElectionEventImportResponse);
		}

		// Create Election Events
		for (final ElectionEventImport electionEventImport : fullElectionEventDataImportRequest.getElectionEvents()) {

			final CreateUpdateElectionEventRequest createElectionEventRequest = electionEventDataImportTransformer
					.fromImportToElectionEventCreateRequest(electionEventImport, encriptionParametersImportRequest, representations,
							representationsFile, representationsFileSignature, encryptionParametersJWTFile);

			updateRequestDataToAddTenantId(createElectionEventRequest);
			final CreateElectionEventResponse createElectionEventResponse = electionEventProxy.createElectionEvent(createElectionEventRequest);
			if (!createElectionEventResponse.getErrors().isEmpty()) {
				fullElectionEventImportResponse.getErrors().addAll(createElectionEventResponse.getErrors());
				throw new FullElectionEventDataImportProxyException(fullElectionEventImportResponse);
			}

			doEntitiesCreateAndUppdateRequests(electionEventImport, createElectionEventResponse.getId(), fullElectionEventImportResponse.getErrors());

			if (!fullElectionEventImportResponse.getErrors().isEmpty()) {
				throw new FullElectionEventDataImportProxyException(fullElectionEventImportResponse);
			}

			fullElectionEventImportResponse.getElectionEventIdsCreated().add(createElectionEventResponse.getId());

		}

		return fullElectionEventImportResponse;
	}

	/**
	 * Do entities create and uppdate requests.
	 *
	 * @param electionEventImport the election event import
	 * @param electionEventId     the election event id
	 * @param errors              the errors
	 */
	private void doEntitiesCreateAndUppdateRequests(final ElectionEventImport electionEventImport, final String electionEventId,
			final List<ResponseError> errors) {

		final Map<String, String> contestIdsAliasCreated = new HashMap<>();

		final Map<String, String> ballotIdsAliasCreated = new HashMap<>();

		final Map<String, String> electoralAuthoritiesIdsAliasCreated = new HashMap<>();

		final Map<String, String> ballotBoxIdsAliasCreated = new HashMap<>();

		final Map<String, String> votingCardSetIdsAliasCreated = new HashMap<>();

		contestDataImportHandler.doContestsCreate(electionEventImport, electionEventId, contestIdsAliasCreated, errors);

		ballotFullDataImportHandler.doBallotsCreate(electionEventImport, electionEventId, ballotIdsAliasCreated, contestIdsAliasCreated, errors);

		electoralAuthorityFullDataImportHandler
				.doElectoralAuthorityCreate(electionEventImport, electionEventId, electoralAuthoritiesIdsAliasCreated, errors);

		ballotBoxFullDataImportHandler.doBallotBoxCreate(electionEventImport, electionEventId, ballotBoxIdsAliasCreated, ballotIdsAliasCreated,
				electoralAuthoritiesIdsAliasCreated, errors);

		votingCardSetFullDataImportHandler
				.doVotingCardSetCreate(electionEventImport, electionEventId, votingCardSetIdsAliasCreated, ballotBoxIdsAliasCreated, errors);
	}

	/**
	 * If the requests does not contain the Tenant Id, it is retrieved from the config.properties file.
	 *
	 * @param requestData
	 */
	private void updateRequestDataToAddTenantId(final CreateUpdateElectionEventRequest requestData) {
		if (requestData.getTenantId() == null || requestData.getTenantId().isEmpty()) {
			requestData.setTenantId(PropertiesLoader.getProperty(ConfigPropertiesNames.TENANT_ID.getNameKeyword()));
		}
	}

}
