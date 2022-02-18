/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.anyString;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.stream.Stream;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest.MODE_TYPE;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.commons.validation.TimeZoneOffset;

/**
 * The Class CreateElectionEventRequestValidatorTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(Locale.class)
public class ElectionEventDataValidatorTest {

	/**
	 * The Constant TITLE_MAX_LENGTH.
	 */
	private static final int TITLE_MAX_LENGTH = 100;

	/**
	 * The Constant ALIAS_MAX_LENGTH.
	 */
	private static final int ALIAS_MAX_LENGTH = 50;

	/**
	 * The Constant DESCRIPTION_MAX_LENGTH.
	 */
	private static final int DESCRIPTION_MAX_LENGTH = 200;
	/**
	 * The field strictness validator.
	 */
	private final FieldStrictnessValidator fieldStrictnessValidator = new FieldStrictnessValidator();
	/**
	 * The create election event request.
	 */
	private CreateUpdateElectionEventRequest createElectionEventRequest;
	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;
	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectionEventDataValidator classUnderTest;
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		createElectionEventRequest = new CreateUpdateElectionEventRequest();

		createElectionEventRequest.setTitle("Paris municipalty elections 2015");
		createElectionEventRequest.setAlias("Paris mun-el 2015");
		createElectionEventRequest.setDescription("French capital elections");
		createElectionEventRequest.setTimeZone("+05:00");
		createElectionEventRequest.setDateFrom("12/05/2015 23:15");
		createElectionEventRequest.setDateTo("15/07/2015 13:15");
		createElectionEventRequest.setGracePeriod("5555");
		createElectionEventRequest
				.setP("25515082852221325227734875679796454760326467690112538918409444238866830264288928368643860210692030230970372642053699673880830938513755311613746769767735066124931265104230246714327140720231537205767076779634365989939295710998787785801877310580401262530818848712843191597770750843711630250668056368624192328749556025449493888902777252341817892959006585132698115406972938429732386814317498812002229915393331703423250137659204137625584559844531972832055617091033311878843608854983169553055109029654797488332746885443611918764277292979134833642098989040604523427961162591459163821790507259475762650859921432844527734894939");
		createElectionEventRequest
				.setQ("12757541426110662613867437839898227380163233845056269459204722119433415132144464184321930105346015115485186321026849836940415469256877655806873384883867533062465632552115123357163570360115768602883538389817182994969647855499393892900938655290200631265409424356421595798885375421855815125334028184312096164374778012724746944451388626170908946479503292566349057703486469214866193407158749406001114957696665851711625068829602068812792279922265986416027808545516655939421804427491584776527554514827398744166373442721805959382138646489567416821049494520302261713980581295729581910895253629737881325429960716422263867447469");
		createElectionEventRequest.setG("3");
		createElectionEventRequest.setSeed(
				"MDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMDAwMA0K");

		Stream<String> representations = new BufferedReader(new InputStreamReader(getClass().getClassLoader().getResourceAsStream("primes.csv")))
				.lines();
		createElectionEventRequest.setRepresentations(representations);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectionEventDataValidator(mockLocaleService);

		MockitoAnnotations.initMocks(this);

		Whitebox.setInternalState(classUnderTest, "localeService", mockLocaleService);

		Whitebox.setInternalState(classUnderTest, "fieldStrictnessValidator", fieldStrictnessValidator);
	}

	/**
	 * Test validate.
	 */
	@Test
	public void testValidate() throws ParseException {

		/* Preparation */
		String electionEventId = "1";

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		ElectionEventData electionEventData = new ElectionEventData();
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		Date dateFrom = df.parse("22/05/2015 10:15");
		Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEventData.getElectionEvents().add(electionEvent);

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		// executing
		classUnderTest.validate(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate title null.
	 */
	@Test
	public void testValidateTitleNull() {
		// executing
		classUnderTest.validateTitle(null, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.null", fieldError.getCode());
	}

	/**
	 * Test validate title empty.
	 */
	@Test
	public void testValidateTitleEmpty() {
		// executing
		classUnderTest.validateTitle("", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.empty", fieldError.getCode());
	}

	/**
	 * Test validate title too long.
	 */
	@Test
	public void testValidateTitleTooLong() {
		String str = "";

		for (int i = 0; i < TITLE_MAX_LENGTH + 1; i++) {
			str += "a";
		}

		// executing
		classUnderTest.validateTitle(str, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate title html tags.
	 */
	@Test
	public void testValidateTitleHtmlTags() {
		// executing
		classUnderTest.validateTitle("lkasdj<Paris Elections>blabla", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate title with change line.
	 */
	@Test
	public void testValidateTitleWithChangeLine() {
		// executing
		classUnderTest.validateTitle("lkasdj \n Paris Electionsblabla", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.contains.illegal.character", fieldError.getCode());
	}

	/**
	 * Test validate alias null.
	 */
	@Test
	public void testValidateAliasNull() {
		// executing
		classUnderTest.validateAlias(null, MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertNull(fieldError);
	}

	/**
	 * Test validate alias too long.
	 */
	@Test
	public void testValidateAliasTooLong() {
		String str = "";

		for (int i = 0; i < ALIAS_MAX_LENGTH + 1; i++) {
			str += "a";
		}

		// executing
		classUnderTest.validateAlias(str, MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertEquals("election.event.alias.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate alias html tags.
	 */
	@Test
	public void testValidateAliasHtmlTags() {
		// executing
		classUnderTest.validateAlias("lkasdj<Paris mun-el 2015>blabla", MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertEquals("election.event.alias.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate description null.
	 */
	@Test
	public void testValidateDescriptionNull() {
		// executing
		classUnderTest.validateDescription(null, MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertNull(fieldError);
	}

	/**
	 * Test validate description too long.
	 */
	@Test
	public void testValidateDescriptionTooLong() {
		String str = "";

		for (int i = 0; i < DESCRIPTION_MAX_LENGTH + 1; i++) {
			str += "a";
		}

		// executing
		classUnderTest.validateDescription(str, MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertEquals("election.event.description.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate description html tags.
	 */
	@Test
	public void testValidateDescriptionHtmlTags() {
		// executing
		classUnderTest.validateDescription("lkasdj<French capital elections>blabla", MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertEquals("election.event.description.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate date format null.
	 */
	@Test
	public void testValidateDateFormatNull() {
		// stubbings
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateDate("dateFrom", "12-05/2015 23:15", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateFrom");
		assertEquals("election.event.dateFrom.invalidFormat", fieldError.getCode());
	}

	/**
	 * Test validate date invalid format.
	 */
	@Test
	public void testValidateDateInvalidFormat() {
		// stubbing
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateDate("dateFrom", "12-05/2015 23:15", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateFrom");
		assertEquals("election.event.dateFrom.invalidFormat", fieldError.getCode());
	}

	/**
	 * Test validate date no time.
	 */
	@Test
	public void testValidateDateNoTime() {
		// stubbing
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateDate("dateFrom", "2/5/2015", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateFrom");
		assertEquals("election.event.dateFrom.invalidFormat", fieldError.getCode());
	}

	/**
	 * Test validate to before from.
	 */
	@Test
	public void testValidateToBeforeFrom() {
		// stubbing
		Calendar cal = Calendar.getInstance();

		cal.set(2015, 11, 27, 11, 56);
		Date dateFrom = cal.getTime();

		cal.set(2015, 11, 27, 10, 56);
		Date dateTo = cal.getTime();

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateFromAndTo(dateFrom, dateTo, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateTo");
		assertEquals("election.event.dateTo.beforeDateFrom", fieldError.getCode());
	}

	/**
	 * Test validate from and to equal.
	 */
	@Test
	public void testValidateFromAndToEqual() {
		// stubbing
		Calendar cal = Calendar.getInstance();

		cal.set(2015, 11, 27, 11, 56);
		Date dateFrom = cal.getTime();

		cal.set(2015, 11, 27, 11, 56);
		Date dateTo = cal.getTime();

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateFromAndTo(dateFrom, dateTo, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateTo");
		assertEquals("election.event.dateTo.equals.dateFrom", fieldError.getCode());
	}

	/**
	 * Test time zone correct.
	 */
	@Test
	public void testTimeZoneCorrect() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// executing
		for (TimeZoneOffset offset : TimeZoneOffset.values()) {
			classUnderTest.validateTimeZone(offset.getTimeZoneOffset(), customAbstractBindingResult);
		}

		// verifying
		assertEquals(false, customAbstractBindingResult.hasErrors());
	}

	/**
	 * Test time zone invalid.
	 */
	@Test
	public void testTimeZoneInvalid() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// executing
		classUnderTest.validateTimeZone("+24:00", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("election.event.timeZone.invalid.format", fieldError.getCode());
	}

	/**
	 * Test time zone null.
	 */
	@Test
	public void testTimeZoneNull() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// executing
		classUnderTest.validateTimeZone(null, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("election.event.timeZone.null", fieldError.getCode());
	}

	/**
	 * Test time zone not available.
	 */
	@Test
	public void testTimeZoneNotAvailable() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// executing
		classUnderTest.validateTimeZone("+04:33", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("election.event.timeZone.not.available", fieldError.getCode());
	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testNUllGracePeriod() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		// executing
		classUnderTest.validateElectionEventGracePeriod(null, customAbstractBindingResult);
		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.null", fieldError.getCode());

	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testNotNumberGracePeriod() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		// executing
		classUnderTest.validateElectionEventGracePeriod("invalid", customAbstractBindingResult);
		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.notNumberOrNumberOutOfLimits", fieldError.getCode());

	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testEmptyGracePeriod() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		// executing
		classUnderTest.validateElectionEventGracePeriod("", customAbstractBindingResult);
		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.empty", fieldError.getCode());

	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testOutOfRangeGracePeriod() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		// executing
		classUnderTest.validateElectionEventGracePeriod("999999999999999", customAbstractBindingResult);
		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.notNumberOrNumberOutOfLimits", fieldError.getCode());

	}

	@Test
	public void testValidateEmptyP() {
		createElectionEventRequest.setP("");
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("p");
		assertEquals("election.event.p.empty", fieldError.getCode());

		createElectionEventRequest.setP(null);
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		fieldError = customAbstractBindingResult.getFieldError("p");
		assertEquals("election.event.p.empty", fieldError.getCode());
	}

	@Test
	public void testValidateEmptyQ() {
		createElectionEventRequest.setQ("");
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("q");
		assertEquals("election.event.q.empty", fieldError.getCode());

		createElectionEventRequest.setQ(null);
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		fieldError = customAbstractBindingResult.getFieldError("q");
		assertEquals("election.event.q.empty", fieldError.getCode());
	}

	@Test
	public void testValidateEmptyG() {
		createElectionEventRequest.setG("");
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("g");
		assertEquals("election.event.g.empty", fieldError.getCode());

		createElectionEventRequest.setG(null);
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		fieldError = customAbstractBindingResult.getFieldError("g");
		assertEquals("election.event.g.empty", fieldError.getCode());
	}

	@Test
	public void testValidateEmptySeed() {
		createElectionEventRequest.setSeed("");
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("seed");
		assertEquals("election.event.seed.empty", fieldError.getCode());

		createElectionEventRequest.setSeed(null);
		// executing
		classUnderTest.validatePQGSeed(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		fieldError = customAbstractBindingResult.getFieldError("seed");
		assertEquals("election.event.seed.empty", fieldError.getCode());
	}

}
