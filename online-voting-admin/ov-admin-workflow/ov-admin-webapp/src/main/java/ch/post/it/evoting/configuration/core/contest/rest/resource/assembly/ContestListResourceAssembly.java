/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource.assembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.transformer.AttributesTransformer;
import ch.post.it.evoting.configuration.core.contest.transformer.ExtraDataTypesTransformer;
import ch.post.it.evoting.configuration.core.contest.transformer.QuestionsTransformer;

/**
 * The Class ContestListResourceWithPaginationAssembly.
 */
@Service
public class ContestListResourceAssembly {

	/**
	 * The Constant CONTEST.
	 */
	private static final String CONTEST = "Contest";

	@Autowired
	private ContestTranslationAssembly contestTranslationAssembly;

	@Autowired
	private ExtraDataTypesTransformer extraDataTypesTransformer;

	@Autowired
	private AttributesTransformer attributesTransformer;

	@Autowired
	private QuestionsTransformer questionsTransformer;

	/**
	 * To resource.
	 *
	 * @return the contest list resource with pagination
	 */
	public ContestListRESTResource toResource(final ContestData contestData, final ContestListRESTResource contestListResource) {

		contestListResource.setElectionEventTitle(contestData.getElectionEventTitle());
		contestListResource.setResourceType(CONTEST);

		buildList(contestData, contestListResource);

		return contestListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param contestData
	 * @param contestListResource
	 * @return the contest list resource with pagination
	 */
	private ContestListRESTResource buildList(final ContestData contestData, final ContestListRESTResource contestListResource) {

		final List<Contest> contests = contestData.getContests();

		contestListResource.setElectionEventTitle(contestData.getElectionEventTitle());

		contestListResource.setResourceType(CONTEST);

		for (final Contest contest : contests) {

			final ContestRESTResource contestResource = new ContestRESTResource();

			contestResource.setResourceId(contest.getId());
			contestResource.setContestId(contest.getId());
			contestResource.setTitle(contest.getTitle());
			contestResource.setAlias(contest.getAlias() == null ? "" : contest.getAlias());

			contestResource.setDescription(contest.getDescription() == null ? "" : contest.getDescription());
			contestResource.setExplanationText(contest.getExplanationText() == null ? "" : contest.getExplanationText());
			contestResource.setStatus(contest.getStatus().getStatusKeyWord());
			contestResource.setElectionEventId(contest.getElectionEvent().getId());
			contestResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(contest.getLastModified()));
			contestResource.setTemplate(contest.getTemplate());
			contestResource.setFullBlank(contest.isFullBlank().toString());

			final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = extraDataTypesTransformer
					.fromExtraDataTypeValuesToExtraDataTypes(contest.getExtraDataTypeValues());
			contestResource.setExtraDataTypes(extraDataTypes);

			removeSystemAttributesAndDuplicatedChildren(contest.getAttributes(), extraDataTypes);

			final List<AttributeRESTData> attributes = attributesTransformer.fromAttributesToAttributesData(contest.getAttributes());
			contestResource.setAttributes(attributes);

			final List<QuestionRESTData> questions = questionsTransformer.fromQuestionToQuestionData(contest.getQuestions());
			contestResource.setQuestions(questions);

			final List<BallotResource> boundBallots = buildBoundBallots(contest);
			contestResource.setBoundBallots(boundBallots);

			contestTranslationAssembly.contestTranslationsToResource(contest, contestResource);

			contestListResource.getEntities().add(contestResource);
		}

		return contestListResource;
	}

	private void removeSystemAttributesAndDuplicatedChildren(final Set<Attribute> attributes,
			final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes) {
		final Set<String> extraDataTypeKeys = extraDataTypes.keySet();
		final Set<Attribute> attributesToRemove = getAttributesToRemove(attributes, extraDataTypeKeys);
		attributes.removeAll(attributesToRemove);

	}

	private Set<Attribute> getAttributesToRemove(final Set<Attribute> attributes, final Set<String> extraDataTypeKeys) {
		final Set<Attribute> attributesToRemove = new HashSet<>();
		for (final Attribute attribute : attributes) {
			if (isSystemAttribute(extraDataTypeKeys, attribute)) {
				attributesToRemove.add(attribute);
			}
			attributesToRemove.addAll(attribute.getStructureRelations());
			attributesToRemove.addAll(getAttributesToRemove(attribute.getStructureRelations(), extraDataTypeKeys));
		}
		return attributesToRemove;
	}

	private boolean isSystemAttribute(final Set<String> extraDataTypeKeys, final Attribute attribute) {
		return !extraDataTypeKeys.contains(attribute.getExtraDataType());
	}

	private List<BallotResource> buildBoundBallots(final Contest contest) {

		final Set<ContestsBallots> contestsBallots = contest.getContestsBallots();

		if (contestsBallots == null || contestsBallots.isEmpty()) {
			return Collections.emptyList();
		}

		final List<BallotResource> boundBallots = new ArrayList<>();

		for (final ContestsBallots contestsBallot : contestsBallots) {

			final Ballot ballot = contestsBallot.getPrimaryKey().getBallot();
			final BallotResource ballotResource = new BallotResource();

			buildBasicBallotFields(ballotResource, ballot);

			final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(ballot.getLastModified());
			ballotResource.setModificationDate(formattedDate);
			boundBallots.add(ballotResource);
		}

		return boundBallots;
	}

	private void buildBasicBallotFields(final BallotResource ballotResource, final Ballot ballot) {

		ballotResource.setResourceId(ballot.getId());
		ballotResource.setAlias(ballot.getAlias() == null ? "" : ballot.getAlias());
		ballotResource.setDescription(ballot.getDescription() == null ? "" : ballot.getDescription());
		ballotResource.setTitle(ballot.getTitle());
		ballotResource.setStatus(ballot.getStatus().getStatusKeyWord());
		ballotResource.setElectionEventId(ballot.getElectionEvent().getId());
	}

}
