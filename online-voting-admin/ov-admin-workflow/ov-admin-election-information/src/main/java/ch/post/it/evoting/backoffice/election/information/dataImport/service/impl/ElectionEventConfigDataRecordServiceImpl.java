/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.dataImport.service.impl;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.ElectionEventConfigDataRecordService;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.CreateElectionEventConfigDataRecordRequest;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.ImportRecordPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Import;
import ch.post.it.evoting.backoffice.election.information.model.entity.ImportType;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.repository.ImportRepository;

/**
 * The Class ElectionEventConfigDataRecordServiceImpl.
 */
@Service
public class ElectionEventConfigDataRecordServiceImpl implements ElectionEventConfigDataRecordService {

	public static final String DELIMITER = "";
	/**
	 * The import repository.
	 */
	@Autowired
	private ImportRepository importRepository;

	/**
	 * Creates the election event config data record.
	 *
	 * @param createElectionEventConfigDataRecordRequest the create election event config data record
	 *                                                   request
	 * @return the created election event data record response
	 */
	@Override
	@Transactional
	public CreateElectionEventConfigDataRecordResponse createElectionEventConfigDataRecord(
			CreateElectionEventConfigDataRecordRequest createElectionEventConfigDataRecordRequest) {
		CreateElectionEventConfigDataRecordResponse createElectionEventConfigDataRecordResponse = new CreateElectionEventConfigDataRecordResponse();

		Import importToCreate = buildImportRecordToCreate(createElectionEventConfigDataRecordRequest, createElectionEventConfigDataRecordResponse);

		if (importToCreate != null) {
			importRepository.save(importToCreate);

			createElectionEventConfigDataRecordResponse.setId(importToCreate.getId());
		}

		return createElectionEventConfigDataRecordResponse;
	}

	/**
	 * Gets the import records.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the import records
	 */
	@Override
	public ImportRecordPage getImportRecords(Integer pageNumber, Integer pageSize, String[] orderFieldNames, String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting import records.");

		ImportRecordPage importRecordPage = null;

		try {

			importRecordPage = buildImportRecordPageRequestAndSendIt(pageNumber, pageSize, orderFieldNames, orderDirections);
		} catch (PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to get the import records.");
			importRecordPage = new ImportRecordPage(0, 0L, 0, 0, 0, new ArrayList<Import>());
			importRecordPage.getErrors().add(ResponseError.createError("Import", "N/A", "property.reference.exception"));
		}
		LogUtil.debug("Number of import records retrieved: " + importRecordPage.getTotalElements());

		return importRecordPage;
	}

	/**
	 * Builds the import record page request and send it.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the import record page
	 */
	private ImportRecordPage buildImportRecordPageRequestAndSendIt(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections) {

		ImportRecordPage importPage = null;

		Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sorting);

		Page<Import> page = null;

		try {
			page = importRepository.findAll(pageRequest);

			importPage = buildImportRecordPage(page);

		} catch (PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to build the import record page request and send it.");
			importPage = new ImportRecordPage(0, 0L, 0, 0, 0, new ArrayList<Import>());
		}

		return importPage;
	}

	/**
	 * Builds the import record page.
	 *
	 * @param page the page
	 * @return the import record page
	 */
	private ImportRecordPage buildImportRecordPage(final Page<Import> page) {

		ImportRecordPage importRecordPage;

		if (page == null) {
			importRecordPage = new ImportRecordPage(0, 0L, 0, 0, 0, new ArrayList<Import>());
		} else {
			importRecordPage = new ImportRecordPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(),
					page.getNumberOfElements(), page.getContent());
		}

		return importRecordPage;
	}

	/**
	 * Builds the import record to create.
	 *
	 * @param createElectionEventConfigDataRecordRequest  the create election event config data record
	 *                                                    request
	 * @param createElectionEventConfigDataRecordResponse the create election event config data record
	 *                                                    response
	 * @return the import
	 */
	private Import buildImportRecordToCreate(final CreateElectionEventConfigDataRecordRequest createElectionEventConfigDataRecordRequest,
			final CreateElectionEventConfigDataRecordResponse createElectionEventConfigDataRecordResponse) {

		Import fullJSONimport = new Import();

		String fileName = createElectionEventConfigDataRecordRequest.getFilename();

		if (fileName == null || fileName.isEmpty()) {
			LogUtil.error("File name is null or empty.");
			createElectionEventConfigDataRecordResponse.getErrors()
					.add(ResponseError.createError("import", "fileName", "import.json.fileName.null.or.empty"));
			return null;
		}

		fullJSONimport.setId(PrimaryKeyGenerator.generate());
		fullJSONimport.setElectionEventIds(concatenateElectionEvents(createElectionEventConfigDataRecordRequest.getElectionEventIds()));
		fullJSONimport.setContent(createElectionEventConfigDataRecordRequest.getContent());
		Calendar now = Calendar.getInstance();
		fullJSONimport.setCreated(now.getTime());
		fullJSONimport.setLastModified(now.getTime());
		fullJSONimport.setName(fileName);
		fullJSONimport.setLog(createElectionEventConfigDataRecordRequest.getLog());
		fullJSONimport.setStatus(createElectionEventConfigDataRecordRequest.getImportStatus());
		fullJSONimport.setImportType(ImportType.ELECTION_EVENT_JSON);

		return fullJSONimport;
	}

	/**
	 * Concatenate election events.
	 *
	 * @param electionEventIds the election event ids
	 * @return the string
	 */
	private String concatenateElectionEvents(final List<String> electionEventIds) {

		if (electionEventIds == null || electionEventIds.isEmpty()) {
			return null;
		}
		return String.join(DELIMITER, electionEventIds);

	}
}
