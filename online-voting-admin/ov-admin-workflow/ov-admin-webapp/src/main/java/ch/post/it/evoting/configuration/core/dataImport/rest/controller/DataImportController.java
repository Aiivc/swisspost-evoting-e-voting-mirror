/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateFullElectionEventDataRecordResponse;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordListResourceWithPagination;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataImportProxy;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataRecordProxy;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class DataImportController.
 */
@Controller
@RequestMapping("/api")
@Api(value = "/imports")
public class DataImportController {

	/**
	 * The full election event data import proxy.
	 */
	@Autowired
	private FullElectionEventDataImportProxy fullElectionEventDataImportProxy;

	/**
	 * The full election event data record proxy.
	 */
	@Autowired
	private FullElectionEventDataRecordProxy fullElectionEventDataRecordProxy;

	/**
	 * Import election events.
	 *
	 * @param jsonFile                    the json file
	 * @param jsonFileSignature
	 * @param encryptionParametersJWTFile the encryptionsParameters file with p, q, g and seed
	 * @param representationFile
	 * @param representationSignatureFile
	 * @return the response entity
	 */
	@ApiOperation(value = "Imports a json file with election events and related entities", response = FullElectionEventImportResponse.class)
	@RequestMapping(value = "/data/imports/json/file/all_entities", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<FullElectionEventImportResponse> importElectionEvents(
			@RequestParam("jsonFile")
			final MultipartFile jsonFile,
			@RequestParam("jsonFileSignature")
			final MultipartFile jsonFileSignature,
			@RequestParam("encryptionParametersJWTFile")
			final MultipartFile encryptionParametersJWTFile,
			@RequestParam("representationFile")
			final MultipartFile representationFile,
			@RequestParam("representationFileSignature")
			final MultipartFile representationFileSignature) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();

		final EncriptionParametersImportRequest encriptionParametersImportRequest = extractEncryptionParametersJsonRequestFromFile(
				encryptionParametersJWTFile, errors);

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = extractJsonRequestFromFile(jsonFile, jsonFileSignature, errors);

		final Stream<String> representations = extractRepresentationParameterRequestFromFile(representationFile, representationFileSignature, errors);

		if (errors.isEmpty()) {

			final ImportEntityCounterHolder importEntityCounterHolder = buildImportEntityCounterHolder(fullElectionEventDataImportRequest);

			try {
				fullElectionEventImportResponse = fullElectionEventDataImportProxy
						.storeImportedData(fullElectionEventDataImportRequest, encriptionParametersImportRequest, representations,
								representationFile.getBytes(), representationFileSignature.getBytes(), encryptionParametersJWTFile.getBytes());
			} catch (final FullElectionEventDataImportProxyException e) {
				LogUtil.error(e, "Import Failed!");
				fullElectionEventImportResponse = e.getFullElectionEventImportResponse();
			} catch (final IOException e) {
				LogUtil.error(e, "Import Failed!");
			}

			if (fullElectionEventImportResponse.isRecordCreateSet()) {
				writeImportResults(jsonFile, fullElectionEventImportResponse, importEntityCounterHolder);
			}
		} else {
			fullElectionEventImportResponse.setRecordCreateSet(true);
			fullElectionEventImportResponse.setErrors(errors);
		}

		HttpStatus httpStatus = HttpStatus.OK;
		if (fullElectionEventImportResponse.getErrors() != null && !fullElectionEventImportResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.BAD_REQUEST;
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Importing elections events");

		return new ResponseEntity<FullElectionEventImportResponse>(fullElectionEventImportResponse, httpStatus);
	}

	/**
	 * Gets the import record list.
	 *
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the import record list
	 */
	@ApiOperation(value = "Gets the list of imported attempts and results", response = ImportRecordListResourceWithPagination.class)
	@RequestMapping(value = "/data/imports", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ImportRecordListResourceWithPagination> getImportRecordList(
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "orderDirection", required = false)
			final String orderDirections,
			@RequestParam(value = "orderFieldName", required = false)
			final String orderFieldNames,
			@RequestParam(value = "size", required = false)
			final String size) {

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		final ImportRecordListResourceWithPagination imporRecordListResourceWithPagination = fullElectionEventDataRecordProxy
				.getImporRecordsWithPagination(paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = imporRecordListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting import record list");

		return new ResponseEntity<ImportRecordListResourceWithPagination>(imporRecordListResourceWithPagination, httpStatus);
	}

	/**
	 * Builds the import entity counter holder.
	 *
	 * @param fullElectionEventDataImportRequest the full election event data import request
	 * @return the import entity counter holder
	 */
	private ImportEntityCounterHolder buildImportEntityCounterHolder(final FullElectionEventDataImportRequest fullElectionEventDataImportRequest) {

		ImportEntityCounterHolder importEntityCounterHolder = null;

		if (fullElectionEventDataImportRequest != null && fullElectionEventDataImportRequest.getElectionEvents() != null) {

			importEntityCounterHolder = new ImportEntityCounterHolder();

			final int electionEventsCount = fullElectionEventDataImportRequest.getElectionEvents().size();
			int ballotsCount = 0;
			int contestsCount = 0;
			int ballotBoxesCount = 0;
			int votingCardSetsCount = 0;
			int electoralAuthoritiesCount = 0;

			for (final ElectionEventImport electionEventImport : fullElectionEventDataImportRequest.getElectionEvents()) {

				if (electionEventImport.getBallots() != null) {
					ballotsCount += electionEventImport.getBallots().size();
				}

				if (electionEventImport.getContests() != null) {
					contestsCount += electionEventImport.getContests().size();
				}

				if (electionEventImport.getBallotBoxes() != null) {
					ballotBoxesCount += electionEventImport.getBallotBoxes().size();
				}

				if (electionEventImport.getVotingCardSets() != null) {
					votingCardSetsCount += electionEventImport.getVotingCardSets().size();
				}

				if (electionEventImport.getElectoralAuthorities() != null) {
					electoralAuthoritiesCount += electionEventImport.getElectoralAuthorities().size();
				}
			}

			importEntityCounterHolder.setElectionEventsCount(electionEventsCount);
			importEntityCounterHolder.setBallotsCount(ballotsCount);
			importEntityCounterHolder.setContestsCount(contestsCount);
			importEntityCounterHolder.setBallotBoxesCount(ballotBoxesCount);
			importEntityCounterHolder.setVotingCardSetsCount(votingCardSetsCount);
			importEntityCounterHolder.setElectoralAuthoritiesCount(electoralAuthoritiesCount);
		}

		return importEntityCounterHolder;
	}

	/**
	 * Write import results.
	 *
	 * @param jsonFile                        the json file
	 * @param fullElectionEventImportResponse the full election event import response
	 * @param importEntityCounterHolder       the import entity counter holder
	 */
	private void writeImportResults(final MultipartFile jsonFile, final FullElectionEventImportResponse fullElectionEventImportResponse,
			final ImportEntityCounterHolder importEntityCounterHolder) {

		try {
			if (jsonFile != null && jsonFile.getBytes() != null) {
				final CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecordResponse = fullElectionEventDataRecordProxy
						.createFullElectionEventDataRecord(jsonFile.getOriginalFilename(), new String(jsonFile.getBytes(), StandardCharsets.UTF_8),
								fullElectionEventImportResponse, importEntityCounterHolder);

				fullElectionEventImportResponse.setId(createFullElectionEventDataRecordResponse.getId());
				fullElectionEventImportResponse.getErrors().addAll(createFullElectionEventDataRecordResponse.getErrors());
			}
		} catch (final IOException e) {
			LogUtil.error(e, "Import Failed!");
			fullElectionEventImportResponse.getErrors().add(ResponseError.createError("import", "N/A", "import.json.invalid.file.structure"));
		}
	}

	/**
	 * Extract json request from file.
	 *
	 * @param jsonFile
	 * @param jsonFileSignature
	 * @param errors            the errors
	 * @return the full election event data import request
	 */
	private FullElectionEventDataImportRequest extractJsonRequestFromFile(final MultipartFile jsonFile, final MultipartFile jsonFileSignature,
			final List<ResponseError> errors) {

		if (jsonFile == null || jsonFile.isEmpty()) {
			LogUtil.error("Import full json file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.json.empty"));
			return null;
		}

		if (jsonFileSignature == null || jsonFileSignature.isEmpty()) {
			LogUtil.error("Import full json file signature empty");
			errors.add(ResponseError.createError("import", "N/A", "import.jsonSignature.empty"));
			return null;
		}

		final ObjectMapper mapper = new ObjectMapper();

		try {
			final byte[] bytes = jsonFile.getBytes();
			return mapper.readValue(bytes, FullElectionEventDataImportRequest.class);

		} catch (final IOException e) {
			if (e instanceof JsonMappingException) {
				final JsonMappingException jme = (JsonMappingException) e;
				handleJsonMappingException(jme, errors);
			} else {
				errors.add(ResponseError.createError("import", "N/A", "import.json.invalid.file.structure"));
			}

			LogUtil.error(e, "Parsing of import full json invalid");
			return null;
		}
	}

	/**
	 * @param representationFile
	 * @param representationSignatureFile
	 * @param errors
	 * @return
	 */
	private Stream<String> extractRepresentationParameterRequestFromFile(final MultipartFile representationFile,
			final MultipartFile representationFileSignature, final List<ResponseError> errors) {

		if (representationFile == null || representationFile.isEmpty()) {
			LogUtil.error("Import Representation file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.representation.file.empty"));
			return null;
		}

		if (representationFileSignature == null || representationFileSignature.isEmpty()) {
			LogUtil.error("Import Representation signature file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.representationSignature.file.empty"));
			return null;
		}

		Stream<String> representations = null;
		try {
			representations = new BufferedReader(new InputStreamReader(representationFile.getInputStream())).lines();
		} catch (final IOException e) {
			LogUtil.error(e, "Import Failed! Error happened processing the Representations file");
			errors.add(ResponseError.createError("import", "N/A", "import.representation.file.invalid"));
		}

		return representations;
	}

	/**
	 * Extract the encryption parameters from the sign file
	 *
	 * @param jsonFile
	 * @param errors
	 * @return
	 */
	private EncriptionParametersImportRequest extractEncryptionParametersJsonRequestFromFile(final MultipartFile encryptionParametersJWTFile,
			final List<ResponseError> errors) {

		if (encryptionParametersJWTFile == null || encryptionParametersJWTFile.isEmpty()) {
			LogUtil.error("Import encryption parameters file empty");
			errors.add(ResponseError.createError("import", "N/A", "import.encryptionParameters.file.empty"));
			return null;
		}

		final ObjectMapper mapper = new ObjectMapper();
		try {

			final JsonNode signatureNode = mapper.readTree(encryptionParametersJWTFile.getBytes()).path("signature");
			final String jwtPublicDataBase64 = signatureNode.asText().split("\\.")[1];
			final JsonNode objectToSignNode = mapper.readTree(Base64.getDecoder().decode(jwtPublicDataBase64)).path("objectToSign");

			return mapper.treeToValue(objectToSignNode, EncriptionParametersImportRequest.class);

		} catch (final IOException e) {
			if (e instanceof JsonMappingException) {
				final JsonMappingException jme = (JsonMappingException) e;
				handleJsonMappingException(jme, errors);
			} else {
				LogUtil.error(e, "Parsing of encryption parameters file failed");
				errors.add(ResponseError.createError("import", "N/A", "import.encryptionParameters.parsing.error"));
			}
			return null;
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
}
