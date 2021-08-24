/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.dataImport.service;

import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.CreateFullElectionEventDataRecordRequest;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.ImportRecordPage;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateFullElectionEventDataRecordResponse;

/**
 * The Interface FullElectionEventDataRecordService.
 */
public interface FullElectionEventDataRecordService {

	/**
	 * Creates the full election event data record.
	 *
	 * @param createFullElectionEventDataRecordRequest the create full election event data record
	 *                                                 request
	 * @return the creates the full election event data record response
	 */
	CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecord(
			final CreateFullElectionEventDataRecordRequest createFullElectionEventDataRecordRequest);

	/**
	 * Gets the import records.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the import records
	 */
	ImportRecordPage getImportRecords(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections);
}
