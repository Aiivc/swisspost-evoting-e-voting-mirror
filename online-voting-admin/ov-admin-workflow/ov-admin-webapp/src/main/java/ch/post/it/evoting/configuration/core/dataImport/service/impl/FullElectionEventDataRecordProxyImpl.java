/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.ArrayList;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.FullElectionEventDataRecordService;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.CreateFullElectionEventDataRecordRequest;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.ImportRecordPage;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateFullElectionEventDataRecordResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.Import;
import ch.post.it.evoting.backoffice.election.information.model.entity.ImportStatus;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordListResourceWithPagination;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.assembly.ImportRecordListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataRecordProxy;

/**
 * The Class FullElectionEventDataRecordProxyImpl.
 */
@Service
public class FullElectionEventDataRecordProxyImpl implements FullElectionEventDataRecordProxy {

	/**
	 * The full election event data record service.
	 */
	@Autowired
	private FullElectionEventDataRecordService fullElectionEventDataRecordService;

	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * Creates the full election event data record.
	 *
	 * @param filename                        the filename
	 * @param content                         the content
	 * @param fullElectionEventImportResponse the full election event import response
	 * @param importEntityCounterHolder       the import entity counter holder
	 * @return the creates the full election event data record response
	 */
	@Override
	@Transactional
	public CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecord(final String filename, final String content,
			final FullElectionEventImportResponse fullElectionEventImportResponse, final ImportEntityCounterHolder importEntityCounterHolder) {

		final CreateFullElectionEventDataRecordRequest createFullElectionEventDataRecordRequest = buildCreateRequest(filename, content,
				fullElectionEventImportResponse, importEntityCounterHolder);

		return fullElectionEventDataRecordService.createFullElectionEventDataRecord(createFullElectionEventDataRecordRequest);
	}

	/**
	 * Gets the import records with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the import records with pagination
	 */
	@Override
	public ImportRecordListResourceWithPagination getImporRecordsWithPagination(final PaginationInfo paginationInfo) {

		paginationInfoValidator.setSortField("modificationDate");
		paginationInfoValidator.setOrderDirection("desc");
		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		ImportRecordPage importRecordPage = fullElectionEventDataRecordService
				.getImportRecords(paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(), paginationInfo.getOrderFieldNamesStrArray(),
						paginationInfo.getOrderDirectionsStrArray());

		importRecordPage = validateImportRecords(importRecordPage);

		return new ImportRecordListResourceWithPaginationAssembly(importRecordPage, paginationInfo, localeService.getCurrentUserLocale())
				.toResource();
	}

	/**
	 * Validate import records.
	 *
	 * @param importRecordPage the import record page
	 * @return the import record page
	 */
	private ImportRecordPage validateImportRecords(final ImportRecordPage importRecordPage) {

		ImportRecordPage impRecordPage = importRecordPage;

		if (impRecordPage == null || impRecordPage.getImports() == null) {
			impRecordPage = new ImportRecordPage(0, 0L, 0, 0, 0, new ArrayList<Import>());
		}

		return impRecordPage;
	}

	/**
	 * Builds the create request.
	 *
	 * @param filename                        the filename
	 * @param content                         the content
	 * @param fullElectionEventImportResponse the full election event import response
	 * @param importEntityCounterHolder       the import entity counter holder
	 * @return the creates the full election event data record request
	 */
	private CreateFullElectionEventDataRecordRequest buildCreateRequest(final String filename, final String content,
			final FullElectionEventImportResponse fullElectionEventImportResponse, final ImportEntityCounterHolder importEntityCounterHolder) {

		final CreateFullElectionEventDataRecordRequest createFullElectionEventDataRecordRequest = new CreateFullElectionEventDataRecordRequest();
		createFullElectionEventDataRecordRequest.setFilename(filename);

		if (!fullElectionEventImportResponse.getErrors().isEmpty()) {
			createFullElectionEventDataRecordRequest.setImportStatus(ImportStatus.FAILED);
		} else {
			createFullElectionEventDataRecordRequest.setImportStatus(ImportStatus.IMPORTED);
		}

		if (filename == null) {
			createFullElectionEventDataRecordRequest.setFilename("N/A");
		}

		createFullElectionEventDataRecordRequest.setContent(content);
		createFullElectionEventDataRecordRequest.setElectionEventIds(fullElectionEventImportResponse.getElectionEventIdsCreated());

		createFullElectionEventDataRecordRequest.setLog(buildLog(filename, fullElectionEventImportResponse, importEntityCounterHolder));

		return createFullElectionEventDataRecordRequest;
	}

	/**
	 * Builds the log.
	 *
	 * @param filename                        the filename
	 * @param fullElectionEventImportResponse the full election event import response
	 * @param importEntityCounterHolder       the import entity counter holder
	 * @return the string
	 */
	private String buildLog(final String filename, final FullElectionEventImportResponse fullElectionEventImportResponse,
			final ImportEntityCounterHolder importEntityCounterHolder) {

		final StringBuilder logRecords = new StringBuilder(128);

		if (!fullElectionEventImportResponse.getErrors().isEmpty()) {
			buildErrors(fullElectionEventImportResponse, logRecords, filename);
		} else {
			buildSuccessFullImportLog(importEntityCounterHolder, logRecords, filename);
		}

		return logRecords.toString();
	}

	/**
	 * Builds the success full import log.
	 *
	 * @param importEntityCounterHolder the import entity counter holder
	 * @param logRecords                the log records
	 * @param filename                  the filename
	 */
	private void buildSuccessFullImportLog(final ImportEntityCounterHolder importEntityCounterHolder, final StringBuilder logRecords,
			final String filename) {

		logRecords.append("Successful Import!\nFilename: ");
		logRecords.append(filename + "\nServer Timestamp: " + new Date().toString() + "\n");

		if (importEntityCounterHolder != null) {
			logRecords
					.append("--------------------------------------\nImported Entities:\n--------------------------------------\nElection Events: ");
			logRecords.append(importEntityCounterHolder.getElectionEventsCount());
			logRecords.append("\nBallots: ");
			logRecords.append(importEntityCounterHolder.getBallotsCount());
			logRecords.append("\nContests: ");
			logRecords.append(importEntityCounterHolder.getContestsCount());
			logRecords.append("\nBallot Boxes: ");
			logRecords.append(importEntityCounterHolder.getBallotBoxesCount());
			logRecords.append("\nVoting Card Sets: ");
			logRecords.append(importEntityCounterHolder.getVotingCardSetsCount());
			logRecords.append("\nElectoral Authorities: ");
			logRecords.append(importEntityCounterHolder.getElectoralAuthoritiesCount());
			logRecords.append("\n--------------------------------------\nTotal: ");
			logRecords.append(importEntityCounterHolder.getTotalCount());
			logRecords.append("\n");
		}
	}

	/**
	 * Builds the errors.
	 *
	 * @param fullElectionEventImportResponse the full election event import response
	 * @param logRecords                      the log records
	 * @param filename                        the filename
	 */
	private void buildErrors(final FullElectionEventImportResponse fullElectionEventImportResponse, final StringBuilder logRecords,
			final String filename) {

		logRecords.append("The file used for import has errors\nFilename: ");
		logRecords.append(filename);
		logRecords.append("\nServer Timestamp: ");
		logRecords.append(new Date().toString());
		logRecords.append("\nErrors\n-------------------------------------\n");

		for (final ResponseError responseError : fullElectionEventImportResponse.getErrors()) {

			if (responseError.getResource() != null) {
				logRecords.append("Resource: ");
				logRecords.append(responseError.getResource());
				logRecords.append("\n");
			}

			if (responseError.getField() != null) {
				logRecords.append("Field: ");
				logRecords.append(responseError.getField());
				logRecords.append("\n");
			}

			if (responseError.getValue() != null) {
				logRecords.append("Value: ");
				logRecords.append(responseError.getValue());
				logRecords.append("\n");
			}

			if (responseError.getCode() != null) {
				logRecords.append("Code: ");
				logRecords.append(responseError.getCode());
				logRecords.append("\n");
			}

			if (responseError.getMessage() != null) {
				logRecords.append("Message: ");
				logRecords.append(responseError.getMessage());
				logRecords.append("\n");
			}

			if (responseError.getLineNumber() != null) {
				logRecords.append("Line: ");
				logRecords.append(responseError.getLineNumber());
				logRecords.append("\n");
			}

			if (responseError.getLineNumber() != null) {
				logRecords.append("Column: ");
				logRecords.append(responseError.getColumnNumber());
				logRecords.append("\n");
			}

			logRecords.append("--------------------------------------\n");
		}
	}
}
