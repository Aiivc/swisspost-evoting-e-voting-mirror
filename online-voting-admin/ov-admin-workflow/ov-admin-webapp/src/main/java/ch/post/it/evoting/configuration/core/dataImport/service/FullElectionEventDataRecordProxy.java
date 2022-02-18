/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service;

import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateFullElectionEventDataRecordResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordListResourceWithPagination;

/**
 * The Interface FullElectionEventDataRecordProxy.
 */
public interface FullElectionEventDataRecordProxy {

	/**
	 * Creates the full election event data record.
	 *
	 * @param filename                        the filename
	 * @param content                         the content
	 * @param fullElectionEventImportResponse the full election event import response
	 * @param importEntityCounterHolder       the import entity counter holder
	 * @return the creates the full election event data record response
	 */
	CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecord(final String filename, final String content,
			final FullElectionEventImportResponse fullElectionEventImportResponse, final ImportEntityCounterHolder importEntityCounterHolder);

	/**
	 * Gets the import records with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the impor records with pagination
	 */
	ImportRecordListResourceWithPagination getImporRecordsWithPagination(final PaginationInfo paginationInfo);

}
