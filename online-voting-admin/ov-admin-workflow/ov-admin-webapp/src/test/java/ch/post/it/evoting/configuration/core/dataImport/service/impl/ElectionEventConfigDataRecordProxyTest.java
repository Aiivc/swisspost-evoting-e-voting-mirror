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
import ch.post.it.evoting.backoffice.election.information.dataImport.service.ElectionEventConfigDataRecordService;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventConfigImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.service.ElectionEvenConfigDataRecordProxy;

/**
 * The class ElectionEventConfigDataRecordProxyTest
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventConfigDataRecordProxyTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEvenConfigDataRecordProxy classUnderTest = new ElectionEventConfigDataRecordProxyImpl();
	/**
	 * The pagination info validator.
	 */
	@Spy
	private final PaginationInfoValidator paginationInfoValidator = new PaginationInfoValidator();
	/**
	 * The mock full election event data record service.
	 */
	@Mock
	private ElectionEventConfigDataRecordService electionEventConfigDataRecordService;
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
		final ElectionEventConfigImportResponse electionEventConfigImportResponse = new ElectionEventConfigImportResponse();
		electionEventConfigImportResponse.setId("xxxxx");
		electionEventConfigImportResponse.setRecordCreateSet(true);

		/* Execution */
		classUnderTest
				.createElectionEventConfigDataRecord("test.json", "contest", electionEventConfigImportResponse, new ImportEntityCounterHolder());
	}

	/**
	 * Test create full election event data record with errors1.
	 */
	@Test
	public void testCreateFullElectionEventDataRecordWithErrors1() {

		/* Preparation */
		final ElectionEventConfigImportResponse ElectionEventConfigImportResponse = new ElectionEventConfigImportResponse();
		ElectionEventConfigImportResponse.setId("xxxxx");
		ElectionEventConfigImportResponse.setRecordCreateSet(true);
		ElectionEventConfigImportResponse.getErrors().add(ResponseError.createError("test", "test", "test", "test", "test"));

		/* Execution */
		classUnderTest
				.createElectionEventConfigDataRecord("test.json", "contest", ElectionEventConfigImportResponse, new ImportEntityCounterHolder());
	}

	/**
	 * Test create full election event data record with errors2.
	 */
	@Test
	public void testCreateFullElectionEventDataRecordWithErrors2() {

		/* Preparation */
		final ElectionEventConfigImportResponse ElectionEventConfigImportResponse = new ElectionEventConfigImportResponse();
		ElectionEventConfigImportResponse.setId("xxxxx");
		ElectionEventConfigImportResponse.setRecordCreateSet(true);
		ElectionEventConfigImportResponse.getErrors().add(ResponseError.createError("test", "test", "test", "test", "test"));

		/* Execution */
		classUnderTest.createElectionEventConfigDataRecord(null, "contest", ElectionEventConfigImportResponse, new ImportEntityCounterHolder());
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
