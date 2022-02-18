/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * The Class GeneralSettings.
 */
@Entity
@Table(name = "ovc_general_settings")
public class GeneralSettings {

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_500.
	 */
	private static final int LEN_500 = 500;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The certificates validity period.
	 */
	@Column(name = "default_crt_validity_period")
	private Integer defaultCertificatesValidityPeriod;

	/**
	 * The challenge length.
	 */
	@Column(name = "default_challenge_length")
	private Integer defaultChallengeLength;

	/**
	 * The challenge response expiration time.
	 */
	@Column(name = "default_challenge_res_exp_time")
	private Integer defaultChallengeResponseExpirationTime;

	/**
	 * The auth token expiration time.
	 */
	@Column(name = "default_auth_token_exp_time")
	private Integer defaultAuthTokenExpirationTime;

	/**
	 * The number votes per voting card.
	 */
	@Column(name = "default_num_votes_per_vot_card")
	private Integer defaultNumberVotesPerVotingCard;

	/**
	 * The number votes per auth token.
	 */
	@Column(name = "default_num_vot_per_auth_token")
	private Integer defaultNumberVotesPerAuthToken;

	/**
	 * The maximum number of attempts.
	 */
	@Column(name = "default_max_num_of_attempts")
	private Integer defaultMaximumNumberOfAttempts;

	/**
	 * The default locale.
	 */
	@Column(name = "default_translation_locale")
	private String defaultTranslationLocale;

	/**
	 * The use_default_data.
	 */
	@Column(name = "use_default_data")
	private Integer useDefaultData;

	/**
	 * The export only locked.
	 */
	@Column(name = "export_only_locked")
	private Integer exportOnlyLocked;

	/**
	 * The voter material context url.
	 */
	@Column(name = "vm_context_url", length = LEN_500)
	private String voterMaterialContextUrl;

	/**
	 * The voter material credentials path.
	 */
	@Column(name = "vm_credentials_path", length = LEN_500)
	private String voterMaterialCredentialsPath;

	/**
	 * The voting workflow context url.
	 */
	@Column(name = "vw_context_url", length = LEN_500)
	private String votingWorkflowContextUrl;

	/**
	 * The voting workflow informations path.
	 */
	@Column(name = "vw_informations_path", length = LEN_500)
	private String votingWorkflowInformationsPath;

	/**
	 * The default supported translation locales.
	 */
	@Column(name = "def_supported_transl_locales")
	private String defaultSupportedTranslationLocales;

	@Column(name = "ea_context_url", length = LEN_500)
	private String extendedAuthenticationContextUrl;

	@Column(name = "md_context_url", length = LEN_500)
	private String mixDecryptContextUrl;

	@Column(name = "md_process_path", length = LEN_500)
	private String mixDecryptProcessPath;

	@Column(name = "cc_context_url", length = LEN_500)
	private String choiceCodesContextUrl;

	@Column(name = "cc_process_path", length = LEN_500)
	private String choiceCodesProcessPath;

	/**
	 * The alphabet accepted on write in answers.
	 */
	@Column(name = "write_in_alphabet")
	private String defaultWriteInAlphabet;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the default certificates validity period.
	 *
	 * @return Returns the defaultCertificatesValidityPeriod.
	 */
	public Integer getDefaultCertificatesValidityPeriod() {
		return defaultCertificatesValidityPeriod;
	}

	/**
	 * Sets the default certificates validity period.
	 *
	 * @param defaultCertificatesValidityPeriod The defaultCertificatesValidityPeriod to set.
	 */
	public void setDefaultCertificatesValidityPeriod(final Integer defaultCertificatesValidityPeriod) {
		this.defaultCertificatesValidityPeriod = defaultCertificatesValidityPeriod;
	}

	/**
	 * Gets the default challenge length.
	 *
	 * @return Returns the defaultChallengeLength.
	 */
	public Integer getDefaultChallengeLength() {
		return defaultChallengeLength;
	}

	/**
	 * Sets the default challenge length.
	 *
	 * @param defaultChallengeLength The defaultChallengeLength to set.
	 */
	public void setDefaultChallengeLength(final Integer defaultChallengeLength) {
		this.defaultChallengeLength = defaultChallengeLength;
	}

	/**
	 * Gets the default challenge response expiration time.
	 *
	 * @return Returns the defaultChallengeResponseExpirationTime.
	 */
	public Integer getDefaultChallengeResponseExpirationTime() {
		return defaultChallengeResponseExpirationTime;
	}

	/**
	 * Sets the default challenge response expiration time.
	 *
	 * @param defaultChallengeResponseExpirationTime The defaultChallengeResponseExpirationTime to set.
	 */
	public void setDefaultChallengeResponseExpirationTime(final Integer defaultChallengeResponseExpirationTime) {
		this.defaultChallengeResponseExpirationTime = defaultChallengeResponseExpirationTime;
	}

	/**
	 * Gets the default auth token expiration time.
	 *
	 * @return Returns the defaultAuthTokenExpirationTime.
	 */
	public Integer getDefaultAuthTokenExpirationTime() {
		return defaultAuthTokenExpirationTime;
	}

	/**
	 * Sets the default auth token expiration time.
	 *
	 * @param defaultAuthTokenExpirationTime The defaultAuthTokenExpirationTime to set.
	 */
	public void setDefaultAuthTokenExpirationTime(final Integer defaultAuthTokenExpirationTime) {
		this.defaultAuthTokenExpirationTime = defaultAuthTokenExpirationTime;
	}

	/**
	 * Gets the default number votes per voting card.
	 *
	 * @return Returns the defaultNumberVotesPerVotingCard.
	 */
	public Integer getDefaultNumberVotesPerVotingCard() {
		return defaultNumberVotesPerVotingCard;
	}

	/**
	 * Sets the default number votes per voting card.
	 *
	 * @param defaultNumberVotesPerVotingCard The defaultNumberVotesPerVotingCard to set.
	 */
	public void setDefaultNumberVotesPerVotingCard(final Integer defaultNumberVotesPerVotingCard) {
		this.defaultNumberVotesPerVotingCard = defaultNumberVotesPerVotingCard;
	}

	/**
	 * Gets the default number votes per auth token.
	 *
	 * @return Returns the defaultNumberVotesPerAuthToken.
	 */
	public Integer getDefaultNumberVotesPerAuthToken() {
		return defaultNumberVotesPerAuthToken;
	}

	/**
	 * Sets the default number votes per auth token.
	 *
	 * @param defaultNumberVotesPerAuthToken The defaultNumberVotesPerAuthToken to set.
	 */
	public void setDefaultNumberVotesPerAuthToken(final Integer defaultNumberVotesPerAuthToken) {
		this.defaultNumberVotesPerAuthToken = defaultNumberVotesPerAuthToken;
	}

	/**
	 * Gets the default maximum number of attempts.
	 *
	 * @return Returns the defaultMaximumNumberOfAttempts.
	 */
	public Integer getDefaultMaximumNumberOfAttempts() {
		return defaultMaximumNumberOfAttempts;
	}

	/**
	 * Sets the default maximum number of attempts.
	 *
	 * @param defaultMaximumNumberOfAttempts The defaultMaximumNumberOfAttempts to set.
	 */
	public void setDefaultMaximumNumberOfAttempts(final Integer defaultMaximumNumberOfAttempts) {
		this.defaultMaximumNumberOfAttempts = defaultMaximumNumberOfAttempts;
	}

	/**
	 * Gets the default translation locale.
	 *
	 * @return Returns the defaultTranslationLocale.
	 */
	public String getDefaultTranslationLocale() {
		return defaultTranslationLocale;
	}

	/**
	 * Sets the default translation locale.
	 *
	 * @param defaultTranslationLocale The defaultTranslationLocale to set.
	 */
	public void setDefaultTranslationLocale(final String defaultTranslationLocale) {
		this.defaultTranslationLocale = defaultTranslationLocale;
	}

	/**
	 * Is the use default data set.
	 *
	 * @return Returns the useDefaultData.
	 */
	public Boolean isUseDefaultData() {
		return useDefaultData != null && useDefaultData.equals(1);
	}

	/**
	 * Sets the use default data.
	 *
	 * @param useDefaultData The useDefaultData to set.
	 */
	public void setUseDefaultData(final Boolean useDefaultData) {
		this.useDefaultData = useDefaultData != null && useDefaultData ? Integer.valueOf(1) : Integer.valueOf(0);
	}

	/**
	 * Checks if is export only locked.
	 *
	 * @return Returns the exportOnlyLocked.
	 */
	public Boolean isExportOnlyLocked() {
		return exportOnlyLocked != null && exportOnlyLocked.equals(1);
	}

	/**
	 * Sets the export only locked.
	 *
	 * @param exportOnlyLocked The exportOnlyLocked to set.
	 */
	public void setExportOnlyLocked(final Boolean exportOnlyLocked) {
		this.exportOnlyLocked = exportOnlyLocked != null && exportOnlyLocked ? Integer.valueOf(1) : Integer.valueOf(0);
	}

	/**
	 * Gets the voter material context url.
	 *
	 * @return Returns the voterMaterialContextUrl.
	 */
	public String getVoterMaterialContextUrl() {
		return voterMaterialContextUrl;
	}

	/**
	 * Sets the voter material context url.
	 *
	 * @param voterMaterialContextUrl The voterMaterialContextUrl to set.
	 */
	public void setVoterMaterialContextUrl(final String voterMaterialContextUrl) {
		this.voterMaterialContextUrl = voterMaterialContextUrl;
	}

	/**
	 * Gets the voter material credentials path.
	 *
	 * @return Returns the voterMaterialCredentialsPath.
	 */
	public String getVoterMaterialCredentialsPath() {
		return voterMaterialCredentialsPath;
	}

	/**
	 * Sets the voter material credentials path.
	 *
	 * @param voterMaterialCredentialsPath The voterMaterialCredentialsPath to set.
	 */
	public void setVoterMaterialCredentialsPath(final String voterMaterialCredentialsPath) {
		this.voterMaterialCredentialsPath = voterMaterialCredentialsPath;
	}

	/**
	 * Gets the voting workflow context url.
	 *
	 * @return Returns the votingWorkflowContextUrl.
	 */
	public String getVotingWorkflowContextUrl() {
		return votingWorkflowContextUrl;
	}

	/**
	 * Sets the voting workflow context url.
	 *
	 * @param votingWorkflowContextUrl The votingWorkflowContextUrl to set.
	 */
	public void setVotingWorkflowContextUrl(final String votingWorkflowContextUrl) {
		this.votingWorkflowContextUrl = votingWorkflowContextUrl;
	}

	/**
	 * Gets the voting workflow informations path.
	 *
	 * @return Returns the votingWorkflowInformationsPath.
	 */
	public String getVotingWorkflowInformationsPath() {
		return votingWorkflowInformationsPath;
	}

	/**
	 * Sets the voting workflow informations path.
	 *
	 * @param votingWorkflowInformationsPath The votingWorkflowInformationsPath to set.
	 */
	public void setVotingWorkflowInformationsPath(final String votingWorkflowInformationsPath) {
		this.votingWorkflowInformationsPath = votingWorkflowInformationsPath;
	}

	/**
	 * Gets the default supported translation locales.
	 *
	 * @return Returns the defaultSupportedTranslationLocales.
	 */
	public String getDefaultSupportedTranslationLocales() {
		return defaultSupportedTranslationLocales;
	}

	/**
	 * Sets the default supported translation locales.
	 *
	 * @param defaultSupportedTranslationLocales The defaultSupportedTranslationLocales to set.
	 */
	public void setDefaultSupportedTranslationLocales(final String defaultSupportedTranslationLocales) {
		this.defaultSupportedTranslationLocales = defaultSupportedTranslationLocales;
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
			final GeneralSettings other = (GeneralSettings) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

	/**
	 * Gets the extended authentication context url.
	 *
	 * @return the extended authentication context url.
	 */
	public String getExtendedAuthenticationContextUrl() {
		return extendedAuthenticationContextUrl;
	}

	/**
	 * Sets the extended authentication context url.
	 *
	 * @param extendedAuthenticationContextUrl the extended authentication url
	 */
	public void setExtendedAuthenticationContextUrl(final String extendedAuthenticationContextUrl) {
		this.extendedAuthenticationContextUrl = extendedAuthenticationContextUrl;
	}

	public String getMixDecryptContextUrl() {
		return mixDecryptContextUrl;
	}

	public void setMixDecryptContextUrl(final String mixDecryptContextUrl) {
		this.mixDecryptContextUrl = mixDecryptContextUrl;
	}

	public String getMixDecryptProcessPath() {
		return mixDecryptProcessPath;
	}

	public void setMixDecryptProcessPath(final String mixDecryptProcessPath) {
		this.mixDecryptProcessPath = mixDecryptProcessPath;
	}

	public String getChoiceCodesContextUrl() {
		return choiceCodesContextUrl;
	}

	public void setChoiceCodesContextUrl(final String choiceCodesContextUrl) {
		this.choiceCodesContextUrl = choiceCodesContextUrl;
	}

	public String getChoiceCodesProcessPath() {
		return choiceCodesProcessPath;
	}

	public void setChoiceCodesProcessPath(final String choiceCodesProcessPath) {
		this.choiceCodesProcessPath = choiceCodesProcessPath;
	}

	public String getDefaultWriteInAlphabet() {
		return defaultWriteInAlphabet;
	}

	public void setDefaultWriteInAlphabet(final String defaultWriteInAlphabet) {
		this.defaultWriteInAlphabet = defaultWriteInAlphabet;
	}

}
