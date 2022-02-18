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

import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ContestBundle;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly.ContestsBallotsSort;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.ContestExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.OptionExportResource;

/**
 * The Class ContestExportResourceListBuilder.
 */
@Component
class ContestExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	@Autowired
	private OptionExportResourceListBuilder optionExportResourceListBuilder;

	@Autowired
	private AttributeExportResourceListBuilder attributeExportResourceListBuilder;

	@Autowired
	private QuestionExportResourceListBuilder questionExportResourceListBuilder;

	/**
	 * Builds the.
	 *
	 * @param ballotBundle the ballot bundle
	 * @return the list
	 */
	public List<ContestExportResource> build(final BallotBundle ballotBundle) {

		LogUtil.info("Building list of ContestExportResource...");

		final List<ContestExportResource> contestExportResources = new ArrayList<ContestExportResource>();

		final Set<ContestsBallots> contestsBallotsSet = ballotBundle.getBallot().getContestsBallots();

		final List<ContestsBallots> contestsBallots = new ArrayList<ContestsBallots>(contestsBallotsSet);

		Collections.sort(contestsBallots, new ContestsBallotsSort());

		final List<ContestBundle> contestBundles = ballotBundle.getBoundContestBundles();

		for (final ContestsBallots cb : contestsBallots) {

			for (final ContestBundle contestBundle : contestBundles) {

				if (cb.getPrimaryKey().getContest().equals(contestBundle.getContest())) {

					final Contest contest = contestBundle.getContest();

					if (isExportLockSettingSetAndStatusNotLocked(contest)) {
						continue;
					}

					final ContestExportResource contestExportResource = new ContestExportResource();

					buildContestFields(contest, contestExportResource);

					contestExportResources.add(contestExportResource);

					break;
				}
			}

		}

		return contestExportResources;
	}

	/**
	 * Builds the contest contest type unaware fields.
	 *
	 * @param contest               the contest
	 * @param contestExportResource the contest export resource
	 */
	private void buildContestFields(final Contest contest, final ContestExportResource contestExportResource) {

		defineCorrectness(contest);
		contestExportResource.setId(contest.getId());
		contestExportResource.setDefaultTitle(contest.getTitle());
		contestExportResource.setDefaultDescription(contest.getDescription());
		contestExportResource.setAlias(contest.getAlias());
		contestExportResource.getElectionEvent().setId(contest.getElectionEvent().getId());
		contestExportResource.setTemplate(contest.getTemplate());
		contestExportResource.setFullBlank(contest.getFullBlank().equals(Integer.valueOf(1)) ? "true" : "false");

		final List<OptionExportResource> exportOptions = optionExportResourceListBuilder.build(contest.getQuestions());
		contestExportResource.setOptions(exportOptions);
		contestExportResource.setQuestions(questionExportResourceListBuilder.build(contest.getQuestions()));
		contestExportResource.setAttributes(attributeExportResourceListBuilder.build(contest.getAttributes(), contest.getQuestions()));

	}

	private void defineCorrectness(final Contest contest) {
		for (final Question question : contest.getQuestions()) {
			question.getAttribute().setCorrectness(true);
		}
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param contest the contest
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final Contest contest) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && (
				!contest.getElectionEvent().getStatus().equals(Status.LOCKED) || !contest.getStatus().equals(Status.LOCKED));
	}
}
