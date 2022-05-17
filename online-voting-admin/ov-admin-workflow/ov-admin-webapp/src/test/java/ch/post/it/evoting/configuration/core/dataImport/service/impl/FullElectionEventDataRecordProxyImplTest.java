/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.FullElectionEventDataRecordService;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataRecordProxy;

/**
 * The Class FullElectionEventDataRecordProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class FullElectionEventDataRecordProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final FullElectionEventDataRecordProxy classUnderTest = new FullElectionEventDataRecordProxyImpl();
	/**
	 * The pagination info validator.
	 */
	@Spy
	private final PaginationInfoValidator paginationInfoValidator = new PaginationInfoValidator();
	/**
	 * The mock full election event data record service.
	 */
	@Mock
	private FullElectionEventDataRecordService mockFullElectionEventDataRecordService;
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;

	/**
	 * Test create full election event data record happy path.
	 */
	@Test
	public void testCreateFullElectionEventDataRecordHappyPath() {

		/* Preparation */
		final FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();
		fullElectionEventImportResponse.setId("xxxxx");
		fullElectionEventImportResponse.setRecordCreateSet(true);

		/* Execution */
		classUnderTest.createFullElectionEventDataRecord("test.json", "contest", fullElectionEventImportResponse, new ImportEntityCounterHolder());
	}

	/**
	 * Test create full election event data record with errors1.
	 */
	@Test
	public void testCreateFullElectionEventDataRecordWithErrors1() {

		/* Preparation */
		final FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();
		fullElectionEventImportResponse.setId("xxxxx");
		fullElectionEventImportResponse.setRecordCreateSet(true);
		fullElectionEventImportResponse.getErrors().add(ResponseError.createError("test", "test", "test", "test", "test"));

		/* Execution */
		classUnderTest.createFullElectionEventDataRecord("test.json", "contest", fullElectionEventImportResponse, new ImportEntityCounterHolder());
	}

	/**
	 * Test create full election event data record with errors2.
	 */
	@Test
	public void testCreateFullElectionEventDataRecordWithErrors2() {

		/* Preparation */
		final FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();
		fullElectionEventImportResponse.setId("xxxxx");
		fullElectionEventImportResponse.setRecordCreateSet(true);
		fullElectionEventImportResponse.getErrors().add(ResponseError.createError("test", "test", "test", "test", "test"));

		/* Execution */
		classUnderTest.createFullElectionEventDataRecord(null, "contest", fullElectionEventImportResponse, new ImportEntityCounterHolder());
	}

	/**
	 * Test get impor records with pagination happy path.
	 */
	@Test
	public void testGetImporRecordsWithPaginationHappyPath() {

		/* Preparation */
		final PaginationInfo paginationInfo = new PaginationInfo("0", "10", "name", "DESC");

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		classUnderTest.getImporRecordsWithPagination(paginationInfo);

		Mockito.verify(mockLocaleService).getCurrentUserLocale();
	}

}
