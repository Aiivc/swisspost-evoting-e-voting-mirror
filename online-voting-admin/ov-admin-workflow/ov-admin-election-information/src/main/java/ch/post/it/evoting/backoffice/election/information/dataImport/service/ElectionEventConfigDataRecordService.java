/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.dataImport.service;

import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.CreateElectionEventConfigDataRecordRequest;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.ImportRecordPage;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateElectionEventConfigDataRecordResponse;

/**
 * The Interface ElectionEventConfigDataRecordService.
 */
public interface ElectionEventConfigDataRecordService {

	/**
	 * Creates the election event config data record.
	 *
	 * @param createElectionEventConfigDataRecordRequest the create election event config data record
	 *                                                   request
	 * @return the creates the election event config data record response
	 */
	CreateElectionEventConfigDataRecordResponse createElectionEventConfigDataRecord(
			final CreateElectionEventConfigDataRecordRequest createElectionEventConfigDataRecordRequest);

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
