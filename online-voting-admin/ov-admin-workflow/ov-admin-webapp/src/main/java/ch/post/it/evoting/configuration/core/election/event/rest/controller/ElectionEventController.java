/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.configuration.core.binding.service.AdministrationAuthorityAndElectionEventsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.application.properties.ConfigPropertiesNames;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.locale.rest.resource.ContentLocaleSettingsResource;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ExcludedElectionEvents;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventLockProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventRemoveProxy;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class ElectionEventController.
 */
@Controller
@Api(value = "/election_events")
public class ElectionEventController {

	/**
	 * The election proxy.
	 */
	@Autowired
	private ElectionEventProxy electionProxy;

	/**
	 * The election event remove proxy.
	 */
	@Autowired
	private ElectionEventRemoveProxy electionEventRemoveProxy;

	/**
	 * The election event translation service.
	 */
	@Autowired
	private ElectionEventTranslationService electionEventTranslationService;

	/**
	 * The administration authority and election events binding proxy service.
	 */
	@Autowired
	private AdministrationAuthorityAndElectionEventsBindingProxyService administrationAuthorityAndElectionEventsBindingProxyService;

	/**
	 * The election event lock proxy.
	 */
	@Autowired
	private ElectionEventLockProxy electionEventLockProxy;

	/**
	 * Gets the election event list.
	 *
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the election event list
	 */
	@ApiOperation(value = "Get all election events with pagination", response = ElectionEventListResourceWithPagination.class)
	@RequestMapping(value = "/api/election_events", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('BLOCKER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectionEventListResourceWithPagination> getElectionEventList(
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "orderDirection", required = false)
			final String orderDirections,
			@RequestParam(value = "orderFieldName", required = false)
			final String orderFieldNames,
			@RequestParam(value = "size", required = false)
			final String size) {

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		final ElectionEventListResourceWithPagination electionEventListResource = electionProxy.getElectionEventsWithPagination(paginationInfo);

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting the election event list.");

		return new ResponseEntity<ElectionEventListResourceWithPagination>(electionEventListResource, HttpStatus.OK);
	}

	/**
	 * Gets the election events by some field and value.
	 *
	 * @param fieldName  the field name
	 * @param fieldValue the field value
	 * @return the election event
	 */
	@ApiOperation(value = "Get election events by fieldName and value. Use as fieldName the \"id\"", response = ElectionEventListResource.class)
	@RequestMapping(value = "/api/election_events/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('BLOCKER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectionEventListResource> getElectionEvents(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue) {

		final ElectionEventListResource electionEventListResource = electionProxy.getElectionEvents(fieldName, fieldValue);
		HttpStatus httpStatus = HttpStatus.OK;

		if (electionEventListResource.getErrors() != null && !electionEventListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(electionEventListResource.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting election events by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<ElectionEventListResource>(electionEventListResource, httpStatus);
	}

	/**
	 * Creates an election event
	 *
	 * @param requestJsonData
	 * @param encryptionParametersFile
	 * @param representationFile
	 * @param representationFileSignature
	 * @return
	 */
	@ApiOperation(value = "Creates a new election event", response = CreateElectionEventResponse.class)
	@RequestMapping(value = "/api/election_events", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateElectionEventResponse> createElectionEvent(
			@RequestParam("newEvent")
			final String requestJsonData,
			@RequestParam("encryptionParametersJWTFile")
			final MultipartFile encryptionParametersJWTFile,
			@RequestParam("representationFile")
			final MultipartFile representationFile,
			@RequestParam("representationFileSignature")
			final MultipartFile representationFileSignature) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();

		final CreateUpdateElectionEventRequest requestData = extractCreateUpdateElectionEventRequest(requestJsonData, errors);

		extractEncryptionParametersAndRepresentationsFromRequest(requestData, encryptionParametersJWTFile, representationFile,
				representationFileSignature, errors);

		HttpStatus httpStatus = HttpStatus.OK;
		if (errors.isEmpty()) {
			updateRequestDataToAddTenantId(requestData);
			createElectionEventResponse = electionProxy.createElectionEvent(requestData);
			if (createElectionEventResponse.getErrors() != null && !createElectionEventResponse.getErrors().isEmpty()) {
				httpStatus = resolveError(createElectionEventResponse.getErrors());
			}

		} else {
			createElectionEventResponse.setErrors(errors);
			httpStatus = HttpStatus.BAD_REQUEST;
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Creating election event.");

		return new ResponseEntity<CreateElectionEventResponse>(createElectionEventResponse, httpStatus);
	}

	/**
	 * Gets the election event overview.
	 *
	 * @param electionEventId the election event id
	 * @return the election event overview
	 */
	@ApiOperation(value = "Get election event overview. The response contains also counters for the related entities of this election event", response = ElectionEventOverview.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/counters", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('BLOCKER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectionEventOverview> getElectionEventOverview(
			@PathVariable
			final String electionEventId) {

		final ElectionEventOverview electionEventOverview = electionProxy.getElectionEventOverview(electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;

		if (electionEventOverview.getErrors() != null && !electionEventOverview.getErrors().isEmpty()) {
			httpStatus = resolveError(electionEventOverview.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting election event overview.");

		return new ResponseEntity<ElectionEventOverview>(electionEventOverview, httpStatus);
	}

	/**
	 * Update election events.
	 *
	 * @param updateElectionEventRequest the update election event request
	 * @param fieldName                  the field name
	 * @param fieldValue                 the field value
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates an election event by fieldName and values. Use as fieldName the \"id\"", response = ElectionEventListResource.class)
	@RequestMapping(value = "/api/election_events/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectionEventListResource> updateElectionEvents(
			@RequestBody
			final CreateUpdateElectionEventRequest updateElectionEventRequest,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue) {

		updateRequestDataToAddTenantId(updateElectionEventRequest);

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();
		HttpStatus httpStatus = HttpStatus.OK;
		try {
			electionEventListResource = electionProxy.updateElectionEvents(updateElectionEventRequest, fieldName, fieldValue);

			if (electionEventListResource.getErrors() != null && !electionEventListResource.getErrors().isEmpty()) {
				httpStatus = resolveError(electionEventListResource.getErrors());
				return new ResponseEntity<ElectionEventListResource>(electionEventListResource, httpStatus);
			}
		} catch (final TransactionSystemException rbe) {
			LogUtil.warn(rbe, "Error trying to update election events.");
			httpStatus = HttpStatus.BAD_REQUEST;
			electionEventListResource.getErrors().add(ResponseError.createError("ElectionEvent", "N/A", "system.election.event.could.not.update"));
		}

		LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "Updating election events by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<ElectionEventListResource>(electionEventListResource, httpStatus);
	}

	/**
	 * Removes the election events.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove election events by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/api/election_events", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeElectionEvents(
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeElectionEventsResponse = electionEventRemoveProxy.removeElectionEvents(entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeElectionEventsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Removing election events.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeElectionEventsResponse, httpStatus);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Returns if the election event is related with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/api/election_events/has_bindings", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindings(
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final HasBindingsResponse hasBindingsResponse = electionEventRemoveProxy.hasBindings(entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking election event for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Gets the election event list not bound to administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param excludedElectionEvents    the excluded election events
	 * @return the election event list not bound to administration authority
	 */
	@ApiOperation(value = "Get all unrelated election events with administration authorities with pagination", response = ElectionEventListResourceWithPagination.class)
	@RequestMapping(value = "/api/administration_authorities/{administrationAuthorityId}/unbound_election_events", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectionEventListResourceWithPagination> getElectionEventListNotBoundToAdministrationAuthority(
			@PathVariable
			final String administrationAuthorityId,
			@RequestBody
			final ExcludedElectionEvents excludedElectionEvents) {

		final PaginationInfo paginationInfo = new PaginationInfo(excludedElectionEvents.getOffset(), excludedElectionEvents.getSize(),
				excludedElectionEvents.getOrderFieldName(), excludedElectionEvents.getOrderDirection());

		final ElectionEventListResourceWithPagination ballotBoxListResourceWithPagination = administrationAuthorityAndElectionEventsBindingProxyService
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority(administrationAuthorityId,
						excludedElectionEvents.getExcludedElectionEventIds(), paginationInfo);

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting election event list not bound to administration authority.");

		return new ResponseEntity<ElectionEventListResourceWithPagination>(ballotBoxListResourceWithPagination, HttpStatus.OK);
	}

	/**
	 * Lock election events.
	 *
	 * @param entitiesToLock the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the election events given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/api/election_events/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockElectionEvents(
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse lockBallotBoxesResponse = electionEventLockProxy.lockElectionEvents(entitiesToLock);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockBallotBoxesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking election events.");

		return new ResponseEntity<LockEntitiesResponse>(lockBallotBoxesResponse, httpStatus);
	}

	/**
	 * Gets the content translation locales.
	 *
	 * @param electionEventId the election event id
	 * @return the content translation locales
	 */
	@ApiOperation(value = "Get the election event locale settings", response = ContentLocaleSettingsResource.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/content/locale/settings", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ContentLocaleSettingsResource> getContentTranslationLocales(
			@PathVariable
			final String electionEventId) {

		final ContentLocaleSettingsResource contentLocaleSettingsResource = electionEventTranslationService.getContentLocaleSettings(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (contentLocaleSettingsResource.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the content translation locales.");

		return new ResponseEntity<ContentLocaleSettingsResource>(contentLocaleSettingsResource, httpStatus);
	}

	/**
	 * Resolve error HttpStatus that should be sent.
	 *
	 * @param errors the errors
	 * @return the http status
	 */
	private HttpStatus resolveError(final List<ResponseError> errors) {

		HttpStatus status = HttpStatus.BAD_REQUEST;

		for (final ResponseError error : errors) {
			if (error.getCode().startsWith("system.")) {
				status = HttpStatus.NOT_FOUND;
				break;
			}
		}
		return status;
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

	/**
	 * Handle json mapping exception.
	 *
	 * @param jme    the jme
	 * @param errors the errors
	 */
	private void handleJsonMappingException(final JsonMappingException jme, final List<ResponseError> errors) {

		String message = jme.getOriginalMessage();
		if (message != null && message.contains("for class")) {
			message = message.replaceAll("  \\(for class.*", "");
		}

		if (jme.getLocation() == null) {
			errors.add(ResponseError.createError("import", "N/A", "import.json.invalid.file.structure"));
		} else {
			errors.add(ResponseError
					.createError("import", jme.getLocation().getLineNr(), jme.getLocation().getColumnNr(), "import.json.parsing.error", message));
		}
	}

	private CreateUpdateElectionEventRequest extractCreateUpdateElectionEventRequest(final String jsonData, final List<ResponseError> errors) {
		final ObjectMapper mapper = new ObjectMapper();

		if (jsonData == null || jsonData.isEmpty()) {
			LogUtil.error("Create ElectionEvent with empty json file");
			errors.add(ResponseError.createError("import", "N/A", "import.json.invalid.file.structure"));
			return new CreateUpdateElectionEventRequest();
		}

		try {
			return mapper.readValue(jsonData, CreateUpdateElectionEventRequest.class);

		} catch (final IOException e) {
			if (e instanceof JsonMappingException) {
				final JsonMappingException jme = (JsonMappingException) e;
				handleJsonMappingException(jme, errors);
			} else {
				errors.add(ResponseError.createError("import", "N/A", "import.json.invalid.file.structure"));
			}

			LogUtil.error(e, "Parsing of import full json invalid");
			return new CreateUpdateElectionEventRequest();
		}
	}

	private void extractEncryptionParametersAndRepresentationsFromRequest(final CreateUpdateElectionEventRequest requestData,
			final MultipartFile encryptionParametersJWTFile, final MultipartFile representationsFile,
			final MultipartFile representationsFileSignature, final List<ResponseError> errors) {

		if (encryptionParametersJWTFile == null || encryptionParametersJWTFile.isEmpty()) {
			LogUtil.error("Import encryption parameters file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.encryptionParameters.file.empty"));
			return;
		}

		if (representationsFile == null || representationsFile.isEmpty()) {
			LogUtil.error("Import Representation file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.representation.file.empty"));
			return;
		}

		if (representationsFileSignature == null || representationsFileSignature.isEmpty()) {
			LogUtil.error("Import Representation signature file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.representationSignature.file.empty"));
			return;
		}

		final ObjectMapper mapper = new ObjectMapper();
		try {
			final JsonNode signatureNode = mapper.readTree(encryptionParametersJWTFile.getBytes()).path("signature");
			final String jwtPublicDataBase64 = signatureNode.asText().split("\\.")[1];
			final JsonNode objectToSignNode = mapper.readTree(Base64.getDecoder().decode(jwtPublicDataBase64)).path("objectToSign");

			final EncriptionParametersImportRequest encriptionParametersImportRequest = mapper
					.treeToValue(objectToSignNode, EncriptionParametersImportRequest.class);

			requestData.setQ(encriptionParametersImportRequest.getQ());
			requestData.setP(encriptionParametersImportRequest.getP());
			requestData.setG(encriptionParametersImportRequest.getG());
			requestData.setSeed(encriptionParametersImportRequest.getSeed());

			requestData.setRepresentationsFile(representationsFile.getBytes());
			requestData.setRepresentationsFileSignature(representationsFileSignature.getBytes());
			requestData.setEncryptionParametersFile(encryptionParametersJWTFile.getBytes());

		} catch (final IOException e) {
			if (e instanceof JsonMappingException) {
				final JsonMappingException jme = (JsonMappingException) e;
				handleJsonMappingException(jme, errors);
			} else {
				LogUtil.error(e, "Parsing of encryption parameters file failed");
				errors.add(ResponseError.createError("import", "N/A", "import.encryptionParameters.parsing.error"));
			}
			return;
		}

		try {
			final Stream<String> representations = new BufferedReader(new InputStreamReader(representationsFile.getInputStream())).lines();
			requestData.setRepresentations(representations);

		} catch (final IOException e) {
			LogUtil.error(e, "Import Failed! Error happened processing the Representations file");
			errors.add(ResponseError.createError("import", "N/A", "import.representation.file.invalid"));
		}
	}
}
