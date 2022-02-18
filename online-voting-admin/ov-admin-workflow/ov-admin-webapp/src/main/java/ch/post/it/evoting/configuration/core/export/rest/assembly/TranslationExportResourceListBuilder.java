/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.contest.SystemExtraDataTypes;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.AttributeFieldTranslationExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.BallotFieldTranslationExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.ContestFieldTranslationExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.TranslationExportResource;

/**
 * The Class TranslationExportResourceListBuilder.
 */
@Component
class TranslationExportResourceListBuilder {

	private static final String TRANSLATION_KEY_SEPARATOR = "_";

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the Translation Export Resource List.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<TranslationExportResource> build(final ExportData exportData) {

		final List<TranslationExportResource> translationExportResources = new ArrayList<>();

		final List<Translatable> exportDataTranslations = exportData.getTranslations();

		for (final Translatable translation : exportDataTranslations) {

			if (!(translation instanceof Ballot)) {
				continue;
			}

			final Ballot ballot = (Ballot) translation;

			if (isExportLockSettingSetAndStatusNotLocked(ballot)) {
				continue;
			}

			final TranslationExportResource translationExportResource = new TranslationExportResource();

			translationExportResource.getBallot().setId(ballot.getId());
			translationExportResource.setLocale(ballot.getLanguageTag());
			translationExportResource.setStatus(ballot.getStatus());

			mapTranslationsRelatedToBallot(ballot, exportDataTranslations, translationExportResource);

			translationExportResources.add(translationExportResource);
		}

		Collections.sort(translationExportResources);

		return translationExportResources;
	}

	/**
	 * Map translations related to ballot.
	 *
	 * @param ballot                    the ballot
	 * @param exportDataTranslations    the export data translations
	 * @param translationExportResource the translation export resource
	 */
	private void mapTranslationsRelatedToBallot(final Ballot ballot, final List<Translatable> exportDataTranslations,
			final TranslationExportResource translationExportResource) {

		final String ballotId = ballot.getId();

		for (final Translatable translation : exportDataTranslations) {

			if (!translation.getLanguageTag().equals(translationExportResource.getLocale())) {
				continue;
			}

			if (translation instanceof Ballot) {

				final Ballot translatedBallot = (Ballot) translation;

				if (translatedBallot.equals(ballot)) {
					mapTranslatedBallotBasicFields(translationExportResource, translatedBallot);
				}

			} else if (translation instanceof Contest) {

				final Contest translatedContest = (Contest) translation;

				final List<String> allBallotIdsRelatedToThisContest = getAllBallotIdsRelatedToContestsBallots(translatedContest.getContestsBallots());

				if (allBallotIdsRelatedToThisContest.contains(ballotId)) {
					mapTranslatedContestBasicFields(translationExportResource, translatedContest);
				}

			} else if (translation instanceof Attribute) {

				final Attribute translatedAttribute = (Attribute) translation;

				final List<String> allBallotIdsRelatedToThisAttribute = getAllBallotIdsRelatedToContestsBallots(
						translatedAttribute.getContest().getContestsBallots());

				if (allBallotIdsRelatedToThisAttribute.contains(ballotId)) {
					final AttributeFieldTranslationExportResource resource = getAttributeFieldTranslationExportResource(translatedAttribute);
					translationExportResource.getTexts().put(translatedAttribute.getId(), resource);
				}
			}
		}
	}

	private List<String> getAllBallotIdsRelatedToContestsBallots(final Set<ContestsBallots> contestsBallots) {

		final List<String> allBallotIdsRelatedToThisElement = new ArrayList<>();
		for (final ContestsBallots contestBallot : contestsBallots) {
			allBallotIdsRelatedToThisElement.add(contestBallot.getPrimaryKey().getBallot().getId());
		}
		return allBallotIdsRelatedToThisElement;
	}

	private AttributeFieldTranslationExportResource getAttributeFieldTranslationExportResource(final Attribute translatedAttribute) {

		final AttributeFieldTranslationExportResource.AttributeFieldTranslationExportResourceBuilder attributeFieldTranslationExportResourceBuilder = new AttributeFieldTranslationExportResource.AttributeFieldTranslationExportResourceBuilder();

		for (final AttributeData data : translatedAttribute.getAttributeData()) {
			final ExtraDataTypeValue extraTypeValue = data.getExtraDataTypeValue();
			final String translationKey;
			final Integer dataOrder;
			if (extraTypeValue != null) {
				dataOrder = extraTypeValue.getOrder();
				translationKey = buildTranslationKey(extraTypeValue);
			} else {
				dataOrder = -1;
				translationKey = SystemExtraDataTypes.BLANK.getTranslationKeys()[0];
			}

			final String value = data.getValue();
			attributeFieldTranslationExportResourceBuilder.append(dataOrder, translationKey, value);
		}

		return attributeFieldTranslationExportResourceBuilder.createAttributeFieldTranslationExportResource();
	}

	private String buildTranslationKey(final ExtraDataTypeValue extraTypeValue) {
		return new StringBuilder(extraTypeValue.getType()).append(TRANSLATION_KEY_SEPARATOR).append(extraTypeValue.getKey()).toString();
	}

	/**
	 * Map translated ballot basic fields.
	 *
	 * @param translationExportResource the translation export resource
	 * @param translatedBallot          the translated ballot
	 */
	private void mapTranslatedBallotBasicFields(final TranslationExportResource translationExportResource, final Ballot translatedBallot) {

		final BallotFieldTranslationExportResource ballotFieldTranslationExportResource = new BallotFieldTranslationExportResource();

		ballotFieldTranslationExportResource.setTitle(translatedBallot.getTitle());
		ballotFieldTranslationExportResource.setDescription(translatedBallot.getDescription());

		translationExportResource.getTexts().put(translatedBallot.getId(), ballotFieldTranslationExportResource);
	}

	/**
	 * Map translated contest basic fields.
	 *
	 * @param translationExportResource the translation export resource
	 * @param translatedContest         the translated contest
	 */
	private void mapTranslatedContestBasicFields(final TranslationExportResource translationExportResource, final Contest translatedContest) {

		final ContestFieldTranslationExportResource contestFieldTranslationExportResource = new ContestFieldTranslationExportResource();

		contestFieldTranslationExportResource.setTitle(translatedContest.getTitle());
		contestFieldTranslationExportResource.setDescription(translatedContest.getDescription());
		contestFieldTranslationExportResource.setHowToVote(translatedContest.getExplanationText());

		for (final ExtraDataTypeValue translatedExtraDataTypeValue : translatedContest.getExtraDataTypeValues()) {
			final String translationKey = buildTranslationKey(translatedExtraDataTypeValue);
			final String translatedKey = translatedExtraDataTypeValue.getValue();
			contestFieldTranslationExportResource.getAttributeKeys().put(translationKey, translatedKey);
		}

		translationExportResource.getTexts().put(translatedContest.getId(), contestFieldTranslationExportResource);
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param ballot the ballot
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final Ballot ballot) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && (
				!ballot.getElectionEvent().getStatus().equals(Status.LOCKED) || !ballot.getStatus().equals(Status.LOCKED));
	}
}
