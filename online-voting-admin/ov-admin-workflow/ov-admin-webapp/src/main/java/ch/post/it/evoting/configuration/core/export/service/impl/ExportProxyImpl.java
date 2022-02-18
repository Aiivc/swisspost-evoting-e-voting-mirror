/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.service.impl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.TranslationService;
import ch.post.it.evoting.backoffice.election.information.export.service.ExportService;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ContestBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;
import ch.post.it.evoting.configuration.core.export.rest.assembly.SDMTenantExportResourceAssembly;
import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;
import ch.post.it.evoting.configuration.core.export.service.ExportProxy;

/**
 * The Class ExportProxyImpl.
 */
@Service
public class ExportProxyImpl implements ExportProxy {

	/**
	 * The export service.
	 */
	@Autowired
	private ExportService exportService;

	/**
	 * The translation service.
	 */
	@Autowired
	private TranslationService translationService;

	/**
	 * The s dm tenant export resource assembly.
	 */
	@Autowired
	private SDMTenantExportResourceAssembly sDMTenantExportResourceAssembly;

	/**
	 * The election event translation service.
	 */
	@Autowired
	private ElectionEventTranslationService electionEventTranslationService;

	/**
	 * Gets the export of election events.
	 *
	 * @param tenantId the tenant id
	 * @return the export of election events
	 */
	@Override
	@Transactional
	public SDMTenantExportResource getExportOfElectionEvents(final String tenantId) {

		final ExportData exportData = exportService.getExportForElectionEventsForTenant(tenantId);

		translateBallots(exportData);

		return sDMTenantExportResourceAssembly.toResource(exportData);
	}

	/**
	 * Translate ballots.
	 *
	 * @param exportData the export data
	 */
	private void translateBallots(final ExportData exportData) {

		final List<Translatable> translations = exportData.getTranslations();
		final Set<String> electionEventIds = new HashSet<>();
		for (final BallotBundle ballotBundle : exportData.getBallotBundles()) {
			final Ballot ballot = ballotBundle.getBallot();
			final String electionEventId = ballot.getElectionEvent().getId();
			electionEventIds.add(electionEventId);
		}

		final Map<String, List<Locale>> electionLocales = new HashMap<>();
		for (final String electionEventId : electionEventIds) {
			final List<Locale> locales = electionEventTranslationService.getTranslationLocales(electionEventId);
			electionLocales.put(electionEventId, locales);
		}

		for (final BallotBundle ballotBundle : exportData.getBallotBundles()) {
			final Ballot ballot = ballotBundle.getBallot();
			final String electionEventId = ballot.getElectionEvent().getId();
			final List<Locale> locales = electionLocales.get(electionEventId);
			for (final Locale locale : locales) {

				final Ballot translatedBallot = (Ballot) translationService.translate(ballot, locale);
				translatedBallot.setLanguageTag(locale.toLanguageTag());

				translations.add(translatedBallot);

				translateContests(translations, ballotBundle, locale);
			}
		}
	}

	/**
	 * Translate contests.
	 *
	 * @param translations the translations
	 * @param ballotBundle the ballot bundle
	 * @param locale       the locale
	 */
	private void translateContests(final List<Translatable> translations, final BallotBundle ballotBundle, final Locale locale) {

		for (final ContestBundle contestBundle : ballotBundle.getBoundContestBundles()) {

			final Contest contest = contestBundle.getContest();
			final Translatable translatedContest = translationService.translate(contest, locale);

			if (translatedContest == null) {
				continue;
			}

			translations.add(translatedContest);

			for (final Attribute attribute : contest.getAttributes()) {
				final Translatable translatedAttribute = translationService.translateAttribute(attribute, locale);
				if (translatedAttribute != null) {
					translations.add(translatedAttribute);
				}
			}
		}
	}
}
