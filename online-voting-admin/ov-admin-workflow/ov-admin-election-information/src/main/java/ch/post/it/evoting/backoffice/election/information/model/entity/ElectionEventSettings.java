/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;

/**
 * The Class ElectionEventSettings.
 */
@Entity
@Table(name = "ovc_election_event_settings")
public class ElectionEventSettings implements Translatable, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -6897239817545000421L;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The language tag.
	 */
	@Transient
	private String languageTag;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The certificates validity period.
	 */
	@Column(name = "certificates_validity_period")
	private Integer certificatesValidityPeriod;

	/**
	 * The challenge length.
	 */
	@Column(name = "challenge_length")
	private Integer challengeLength;

	/**
	 * The challenge response expiration time.
	 */
	@Column(name = "challenge_resp_expiration_time")
	private Integer challengeResponseExpirationTime;

	/**
	 * The auth token expiration time.
	 */
	@Column(name = "auth_token_expiration_time")
	private Integer authTokenExpirationTime;

	/**
	 * The number votes per voting card.
	 */
	@Column(name = "number_votes_per_voting_card")
	private Integer numberVotesPerVotingCard;

	/**
	 * The number votes per auth token.
	 */
	@Column(name = "number_votes_per_auth_token")
	private Integer numberVotesPerAuthToken;

	/**
	 * The maximum number of attempts.
	 */
	@Column(name = "maximum_number_of_attempts")
	private Integer maximumNumberOfAttempts;

	/**
	 * The default supported translation locales.
	 */
	@Column(name = "supported_transl_locales")
	private String supportedTranslationLocales;

	/**
	 * The alphabet accepted on write in answers.
	 */
	@Column(name = "write_in_alphabet")
	private String writeInAlphabet;

	/**
	 * Gets the id.
	 *
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id the id to set
	 */
	public void setId(final String id) {
		this.id = id;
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

	/**
	 * Gets the supported translation locales.
	 *
	 * @return Returns the supportedTranslationLocales.
	 */
	public String getSupportedTranslationLocales() {
		return supportedTranslationLocales;
	}

	/**
	 * Sets the supported translation locales.
	 *
	 * @param supportedTranslationLocales The supportedTranslationLocales to set.
	 */
	public void setSupportedTranslationLocales(final String supportedTranslationLocales) {
		this.supportedTranslationLocales = supportedTranslationLocales;
	}

	public String getWriteInAlphabet() {
		return writeInAlphabet;
	}

	public void setWriteInAlphabet(final String writeInAlphabet) {
		this.writeInAlphabet = writeInAlphabet;
	}

	/**
	 * Gets the language tag.
	 *
	 * @return the languageTag
	 */
	@Override
	public String getLanguageTag() {
		return languageTag;
	}

	/**
	 * Sets the language tag.
	 *
	 * @param languageTag the languageTag to set
	 */
	@Override
	public void setLanguageTag(final String languageTag) {
		this.languageTag = languageTag;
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
		result = prime * result + ((id == null) ? 0 : id.hashCode());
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
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final ElectionEventSettings other = (ElectionEventSettings) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
