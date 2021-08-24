/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service;

import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateElectionEventConfigDataRecordResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventConfigImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordListResourceWithPagination;

public interface ElectionEvenConfigDataRecordProxy {

	/**
	 * Creates the election event config data record.
	 *
	 * @param filename                          the filename
	 * @param content                           the content
	 * @param electionEventConfigImportResponse the election event config import response
	 * @param importEntityCounterHolder         the import entity counter holder
	 * @return the creates the config election event data record response
	 */
	CreateElectionEventConfigDataRecordResponse createElectionEventConfigDataRecord(final String filename, final String content,
			final ElectionEventConfigImportResponse electionEventConfigImportResponse, final ImportEntityCounterHolder importEntityCounterHolder);

	/**
	 * Gets the import records with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the impor records with pagination
	 */
	ImportRecordListResourceWithPagination getImporRecordsWithPagination(final PaginationInfo paginationInfo);
}
