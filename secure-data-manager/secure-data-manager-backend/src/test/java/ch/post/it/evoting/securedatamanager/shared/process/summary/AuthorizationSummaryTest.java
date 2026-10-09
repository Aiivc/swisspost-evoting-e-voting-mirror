/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

class AuthorizationSummaryTest {

	private String authorizationId;
	private String authorizationName;
	private boolean isTest;
	private LocalDateTime fromDate;
	private LocalDateTime toDate;
	private long numberOfVoters;
	private ImmutableList<String> domainOfInfluenceIdentifications;

	@BeforeEach
	void setUp() {
		final SummaryGenerator summaryGenerator = new SummaryGenerator();
		final AuthorizationSummary authorizationSummary = summaryGenerator.generateAuthorizationSummary();
		authorizationId = authorizationSummary.getAuthorizationIdentification();
		authorizationName = authorizationSummary.getAuthorizationName();
		isTest = authorizationSummary.isTest();
		fromDate = authorizationSummary.getFromDate();
		toDate = authorizationSummary.getToDate();
		numberOfVoters = authorizationSummary.getNumberOfVoters();
		domainOfInfluenceIdentifications = authorizationSummary.getDomainOfInfluenceIdentifications();
	}

	@Test
	@DisplayName("should create instance with valid inputs")
	void shouldCreateInstanceWithValidInputs() {
		assertDoesNotThrow(() -> new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications)
				.build());
	}

	@Test
	@DisplayName("should throw exception when authorizationId is null")
	void shouldThrowExceptionWhenAuthorizationIdIsNull() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(null)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when authorizationName is null")
	void shouldThrowExceptionWhenAuthorizationNameIsNull() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(null)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when fromDate is null")
	void shouldThrowExceptionWhenFromDateIsNull() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(null)
				.setToDate(toDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when toDate is null")
	void shouldThrowExceptionWhenToDateIsNull() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(null)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when fromDate is after toDate")
	void shouldThrowExceptionWhenFromDateIsAfterToDate() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(fromDate.minusSeconds(30))
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The fromDate must be strictly before the toDate.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when fromDate equals toDate")
	void shouldThrowExceptionWhenFromDateEqualsToDate() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(fromDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The fromDate must be strictly before the toDate.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when numberOfVoters is zero")
	void shouldThrowExceptionWhenNumberOfVotersIsZero() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(0)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The number of voters must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when numberOfVoters is negative")
	void shouldThrowExceptionWhenNumberOfVotersIsNegative() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(-1)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The number of voters must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when domainOfInfluenceIdentifications is null")
	void shouldThrowExceptionWhenDomainOfInfluenceIdentificationsIsNull() {
		final AuthorizationSummary.Builder builder = new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationId)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(null);
		assertThrows(NullPointerException.class, builder::build);
	}
}
