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
import ch.post.it.evoting.backoffice.election.information.dataImport.service.FullElectionEventDataRecordService;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.CreateFullElectionEventDataRecordRequest;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.ImportRecordPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Import;
import ch.post.it.evoting.backoffice.election.information.model.entity.ImportType;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.repository.ImportRepository;

/**
 * The Class FullElectionEventDataRecordServiceImpl.
 */
@Service
public class FullElectionEventDataRecordServiceImpl implements FullElectionEventDataRecordService {

	public static final String DELIMITER = "";
	/**
	 * The import repository.
	 */
	@Autowired
	private ImportRepository importRepository;

	/**
	 * Creates the full election event data record.
	 *
	 * @param createFullElectionEventDataRecordRequest the create full election event data record
	 *                                                 request
	 * @return the creates the full election event data record response
	 */
	@Override
	@Transactional
	public CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecord(
			final CreateFullElectionEventDataRecordRequest createFullElectionEventDataRecordRequest) {

		CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecordResponse = new CreateFullElectionEventDataRecordResponse();

		Import importToCreate = buildImportRecordToCreate(createFullElectionEventDataRecordRequest, createFullElectionEventDataRecordResponse);

		if (importToCreate != null) {
			importRepository.save(importToCreate);

			createFullElectionEventDataRecordResponse.setId(importToCreate.getId());
		}

		return createFullElectionEventDataRecordResponse;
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
	public ImportRecordPage getImportRecords(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting import records.");

		ImportRecordPage importRecordPage = null;

		try {

			importRecordPage = buildImportRecordPageRequestAndSendIt(pageNumber, pageSize, orderFieldNames, orderDirections);
		} catch (PropertyReferenceException pre) {
			LogUtil.warn(pre, "Error trying to get import records.");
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
			LogUtil.warn(pre, "Error trying build the import record page request and send it.");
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
	 * @param createFullElectionEventDataRecordRequest  the create full election event data record
	 *                                                  request
	 * @param createFullElectionEventDataRecordResponse the create full election event data record
	 *                                                  response
	 * @return the import
	 */
	private Import buildImportRecordToCreate(final CreateFullElectionEventDataRecordRequest createFullElectionEventDataRecordRequest,
			final CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecordResponse) {

		Import fullJSONimport = new Import();

		String fileName = createFullElectionEventDataRecordRequest.getFilename();

		if (fileName == null || fileName.isEmpty()) {
			LogUtil.error("File name is null or empty.");
			createFullElectionEventDataRecordResponse.getErrors()
					.add(ResponseError.createError("import", "fileName", "import.json.fileName.null.or.empty"));
			return null;
		}

		fullJSONimport.setId(PrimaryKeyGenerator.generate());
		fullJSONimport.setElectionEventIds(concatenateElectionEvents(createFullElectionEventDataRecordRequest.getElectionEventIds()));
		fullJSONimport.setContent(createFullElectionEventDataRecordRequest.getContent());
		Calendar now = Calendar.getInstance();
		fullJSONimport.setCreated(now.getTime());
		fullJSONimport.setLastModified(now.getTime());
		fullJSONimport.setName(fileName);
		fullJSONimport.setLog(createFullElectionEventDataRecordRequest.getLog());
		fullJSONimport.setStatus(createFullElectionEventDataRecordRequest.getImportStatus());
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
