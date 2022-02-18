/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

/**
 * The Class SettingsExportResource.
 */
public class SettingsExportResource implements Comparable<SettingsExportResource> {

	/**
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * The encryption parameters export resource.
	 */
	private EncryptionParametersExportResource encryptionParameters;

	/**
	 * The certificates validity period.
	 */
	private Integer certificatesValidityPeriod;

	/**
	 * The challenge length.
	 */
	private Integer challengeLength;

	/**
	 * The challenge response expiration time.
	 */
	private Integer challengeResponseExpirationTime;

	/**
	 * The auth token expiration time.
	 */
	private Integer authTokenExpirationTime;

	/**
	 * The number votes per voting card.
	 */
	private Integer numberVotesPerVotingCard;

	/**
	 * The number votes per auth token.
	 */
	private Integer numberVotesPerAuthToken;

	/**
	 * The maximum number of attempts.
	 */
	private Integer maximumNumberOfAttempts;

	/**
	 * The alphabet accepted on write in answers.
	 */
	private String writeInAlphabet;

	/**
	 * Gets the election event.
	 *
	 * @return the electionEvent
	 */
	public ResourceId getElectionEvent() {
		if (electionEvent == null) {
			electionEvent = new ResourceId();
		}
		return electionEvent;
	}

	/**
	 * Gets the encryption parameters.
	 *
	 * @return the encryption parameters
	 */
	public EncryptionParametersExportResource getEncryptionParameters() {
		return encryptionParameters;
	}

	/**
	 * Sets the encryption parameters.
	 *
	 * @param encryptionParameters the new encryption parameters
	 */
	public void setEncryptionParameters(final EncryptionParametersExportResource encryptionParameters) {
		this.encryptionParameters = encryptionParameters;
	}

	/**
	 * Gets the certificates validity period.
	 *
	 * @return the certificatesValidityPeriod
	 */
	public Integer getCertificatesValidityPeriod() {
		return certificatesValidityPeriod;
	}

	/**
	 * Sets the certificates validity period.
	 *
	 * @param certificatesValidityPeriod the certificatesValidityPeriod to set
	 */
	public void setCertificatesValidityPeriod(final Integer certificatesValidityPeriod) {
		this.certificatesValidityPeriod = certificatesValidityPeriod;
	}

	/**
	 * Gets the challenge length.
	 *
	 * @return the challengeLength
	 */
	public Integer getChallengeLength() {
		return challengeLength;
	}

	/**
	 * Sets the challenge length.
	 *
	 * @param challengeLength the challengeLength to set
	 */
	public void setChallengeLength(final Integer challengeLength) {
		this.challengeLength = challengeLength;
	}

	/**
	 * Gets the challenge response expiration time.
	 *
	 * @return the challengeResponseExpirationTime
	 */
	public Integer getChallengeResponseExpirationTime() {
		return challengeResponseExpirationTime;
	}

	/**
	 * Sets the challenge response expiration time.
	 *
	 * @param challengeResponseExpirationTime the challengeResponseExpirationTime to set
	 */
	public void setChallengeResponseExpirationTime(final Integer challengeResponseExpirationTime) {
		this.challengeResponseExpirationTime = challengeResponseExpirationTime;
	}

	/**
	 * Gets the auth token expiration time.
	 *
	 * @return the authTokenExpirationTime
	 */
	public Integer getAuthTokenExpirationTime() {
		return authTokenExpirationTime;
	}

	/**
	 * Sets the auth token expiration time.
	 *
	 * @param authTokenExpirationTime the authTokenExpirationTime to set
	 */
	public void setAuthTokenExpirationTime(final Integer authTokenExpirationTime) {
		this.authTokenExpirationTime = authTokenExpirationTime;
	}

	/**
	 * Gets the number votes per voting card.
	 *
	 * @return the numberVotesPerVotingCard
	 */
	public Integer getNumberVotesPerVotingCard() {
		return numberVotesPerVotingCard;
	}

	/**
	 * Sets the number votes per voting card.
	 *
	 * @param numberVotesPerVotingCard the numberVotesPerVotingCard to set
	 */
	public void setNumberVotesPerVotingCard(final Integer numberVotesPerVotingCard) {
		this.numberVotesPerVotingCard = numberVotesPerVotingCard;
	}

	/**
	 * Gets the number votes per auth token.
	 *
	 * @return the numberVotesPerAuthToken
	 */
	public Integer getNumberVotesPerAuthToken() {
		return numberVotesPerAuthToken;
	}

	/**
	 * Sets the number votes per auth token.
	 *
	 * @param numberVotesPerAuthToken the numberVotesPerAuthToken to set
	 */
	public void setNumberVotesPerAuthToken(final Integer numberVotesPerAuthToken) {
		this.numberVotesPerAuthToken = numberVotesPerAuthToken;
	}

	/**
	 * Gets the maximum number of attempts.
	 *
	 * @return the maximumNumberOfAttempts
	 */
	public Integer getMaximumNumberOfAttempts() {
		return maximumNumberOfAttempts;
	}

	/**
	 * Sets the maximum number of attempts.
	 *
	 * @param maximumNumberOfAttempts the maximumNumberOfAttempts to set
	 */
	public void setMaximumNumberOfAttempts(final Integer maximumNumberOfAttempts) {
		this.maximumNumberOfAttempts = maximumNumberOfAttempts;
	}

	public String getWriteInAlphabet() {
		return writeInAlphabet;
	}

	public void setWriteInAlphabet(final String writeInAlphabet) {
		this.writeInAlphabet = writeInAlphabet;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final SettingsExportResource other) {
		final String otherOrderInt = other.getElectionEvent().getId();
		final String thisOrderInt = getElectionEvent().getId();
		return thisOrderInt.compareTo(otherOrderInt);
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((getElectionEvent().getId() == null) ? 0 : getElectionEvent().getId().hashCode());
		return result;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final SettingsExportResource other = (SettingsExportResource) obj;
			if (getElectionEvent().getId() == null) {
				if (other.getElectionEvent().getId() != null) {
					equals = false;
				}
			} else if (!getElectionEvent().getId().equals(other.getElectionEvent().getId())) {
				equals = false;
			}

		}
		return equals;
	}

}
