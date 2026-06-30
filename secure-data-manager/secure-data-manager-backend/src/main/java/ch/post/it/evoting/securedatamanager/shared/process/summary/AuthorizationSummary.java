/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

public class AuthorizationSummary {

	private final String authorizationIdentification;
	private final String authorizationName;
	private final boolean isTest;
	private final LocalDateTime fromDate;
	private final LocalDateTime toDate;
	private final long numberOfVoters;
	private final ImmutableList<String> domainOfInfluenceIdentifications;

	private AuthorizationSummary(final String authorizationIdentification, final String authorizationName, final boolean isTest,
			final LocalDateTime fromDate, final LocalDateTime toDate, final long numberOfVoters,
			final ImmutableList<String> domainOfInfluenceIdentifications) {
		this.authorizationIdentification = validateXsToken(authorizationIdentification);
		this.authorizationName = validateNonBlankUCS(authorizationName);
		this.isTest = isTest;
		checkNotNull(fromDate);
		checkNotNull(toDate);
		checkArgument(fromDate.isBefore(toDate), "The fromDate must be strictly before the toDate.");
		this.fromDate = fromDate;
		this.toDate = toDate;
		checkArgument(numberOfVoters > 0, "The number of voters must be strictly positive.");
		this.numberOfVoters = numberOfVoters;
		this.domainOfInfluenceIdentifications = checkNotNull(domainOfInfluenceIdentifications);
		domainOfInfluenceIdentifications.forEach(Validations::validateXsToken);
	}

	public String getAuthorizationIdentification() {
		return authorizationIdentification;
	}

	public String getAuthorizationName() {
		return authorizationName;
	}

	@JsonProperty("isTest")
	public boolean isTest() {
		return isTest;
	}

	public LocalDateTime getFromDate() {
		return fromDate;
	}

	public LocalDateTime getToDate() {
		return toDate;
	}

	public long getNumberOfVoters() {
		return numberOfVoters;
	}

	public ImmutableList<String> getDomainOfInfluenceIdentifications() {
		return domainOfInfluenceIdentifications;
	}

	public static class Builder {

		private String authorizationIdentification;
		private String authorizationName;
		private boolean isTest;
		private LocalDateTime fromDate;
		private LocalDateTime toDate;
		private long numberOfVoters;
		private ImmutableList<String> domainOfInfluenceIdentifications;

		public Builder setAuthorizationIdentification(final String authorizationIdentification) {
			this.authorizationIdentification = authorizationIdentification;
			return this;
		}

		public Builder setAuthorizationName(final String authorization) {
			this.authorizationName = authorization;
			return this;
		}

		public Builder setIsTest(final boolean isTest) {
			this.isTest = isTest;
			return this;
		}

		public Builder setFromDate(final LocalDateTime fromDate) {
			this.fromDate = fromDate;
			return this;
		}

		public Builder setToDate(final LocalDateTime toDate) {
			this.toDate = toDate;
			return this;
		}

		public Builder setNumberOfVoters(final long numberOfVoters) {
			this.numberOfVoters = numberOfVoters;
			return this;
		}

		public Builder setDomainOfInfluenceIdentifications(final ImmutableList<String> domainOfInfluenceIdentifications) {
			this.domainOfInfluenceIdentifications = domainOfInfluenceIdentifications;
			return this;
		}

		public AuthorizationSummary build() {
			return new AuthorizationSummary(authorizationIdentification, authorizationName, isTest, fromDate, toDate, numberOfVoters,
					domainOfInfluenceIdentifications);
		}
	}
}
