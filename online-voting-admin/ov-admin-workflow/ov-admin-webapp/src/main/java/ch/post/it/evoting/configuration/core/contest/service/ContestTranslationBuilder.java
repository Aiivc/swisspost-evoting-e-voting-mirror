/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestTranslationRESTResource;

/**
 * The Interface ContestTranslationBuilder.
 */
public interface ContestTranslationBuilder {

	Set<ContestTranslation> buildTranslation(final String contestId, final UpdateContestRequest updateContestRequest,
			final List<ContestTranslationRESTResource> contestTranslationResources);

}
