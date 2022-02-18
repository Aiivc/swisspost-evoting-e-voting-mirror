/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;

/**
 * The Class SystemInterfacesPropertyProvider.
 */
public class SystemInterfacesPropertyProvider implements ApplicationListener<ContextRefreshedEvent> {

	/**
	 * The Constant VOTER_MATERIAL_CONTEXT_URL_PROPERTY.
	 */
	private static final String VOTER_MATERIAL_CONTEXT_URL_PROPERTY = "VOTER_MATERIAL_CONTEXT_URL";

	/**
	 * The Constant VOTER_MATERIAL_CREDENTIALS_PATH_PROPERTY.
	 */
	private static final String VOTER_MATERIAL_CREDENTIALS_PATH_PROPERTY = "VOTER_MATERIAL_CREDENTIALS_PATH";

	/**
	 * The Constant VOTING_WORKFLOW_CONTEXT_URL_PROPERTY.
	 */
	private static final String VOTING_WORKFLOW_CONTEXT_URL_PROPERTY = "VOTING_WORKFLOW_CONTEXT_URL";

	/**
	 * The Constant VOTING_WORKFLOW_INFORMATIONS_PATH_PROPERTY.
	 */
	private static final String VOTING_WORKFLOW_INFORMATIONS_PATH_PROPERTY = "VOTING_WORKFLOW_INFORMATIONS_PATH";

	/**
	 * The Constant EXTENDED_AUTHENTICATION_CONTEXT_URL_PROPERTY.
	 */
	private static final String EXTENDED_AUTHENTICATION_CONTEXT_URL_PROPERTY = "EXTENDED_AUTHENTICATION_CONTEXT_URL";

	private static final String OR_CONTEXT_URL = "OR_CONTEXT_URL";

	private static final String MIXING_DECRYPTION_PROCESS_PATH_PROPERTY = "MIXING_DECRYPTION_PROCESS_PATH";

	private static final String CHOICE_CODES_PROCESS_PATH_PROPERTY = "CHOICE_CODES_PROCESS_PATH";

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * On application event.
	 *
	 * @param event the event
	 * @see org.springframework.context.ApplicationListener#onApplicationEvent(org.springframework.context.ApplicationEvent)
	 */
	@Override
	@Transactional
	public void onApplicationEvent(final ContextRefreshedEvent event) {

		final String voterMaterialContextUrl = PropertiesLoader.getProperty(VOTER_MATERIAL_CONTEXT_URL_PROPERTY);

		final String voterMaterialCredentialsPath = PropertiesLoader.getProperty(VOTER_MATERIAL_CREDENTIALS_PATH_PROPERTY);

		final String voterWorkflowContextUrl = PropertiesLoader.getProperty(VOTING_WORKFLOW_CONTEXT_URL_PROPERTY);

		final String voterWorkflowPath = PropertiesLoader.getProperty(VOTING_WORKFLOW_INFORMATIONS_PATH_PROPERTY);

		final String extendedAuthenticationContextUrl = PropertiesLoader.getProperty(EXTENDED_AUTHENTICATION_CONTEXT_URL_PROPERTY);

		final String mixDecryptContextUrl = PropertiesLoader.getProperty(OR_CONTEXT_URL);
		final String mixDecryptProcessPath = PropertiesLoader.getProperty(MIXING_DECRYPTION_PROCESS_PATH_PROPERTY);

		final String choiceCodesContextUrl = PropertiesLoader.getProperty(OR_CONTEXT_URL);
		final String choiceCodesProcessPath = PropertiesLoader.getProperty(CHOICE_CODES_PROCESS_PATH_PROPERTY);

		final GeneralSettings generalSettings = generalSettingsService.getGeneralSettings().getGeneralSettings();
		generalSettings.setVoterMaterialContextUrl(voterMaterialContextUrl);
		generalSettings.setVoterMaterialCredentialsPath(voterMaterialCredentialsPath);
		generalSettings.setVotingWorkflowContextUrl(voterWorkflowContextUrl);
		generalSettings.setVotingWorkflowInformationsPath(voterWorkflowPath);
		generalSettings.setExtendedAuthenticationContextUrl(extendedAuthenticationContextUrl);
		generalSettings.setMixDecryptContextUrl(mixDecryptContextUrl);
		generalSettings.setMixDecryptProcessPath(mixDecryptProcessPath);
		generalSettings.setChoiceCodesContextUrl(choiceCodesContextUrl);
		generalSettings.setChoiceCodesProcessPath(choiceCodesProcessPath);

		generalSettingsService.saveGeneralSettings(generalSettings);
	}
}
