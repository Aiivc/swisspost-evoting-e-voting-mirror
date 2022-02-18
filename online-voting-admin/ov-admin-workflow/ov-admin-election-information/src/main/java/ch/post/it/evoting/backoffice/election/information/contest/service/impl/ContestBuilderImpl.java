/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.impl;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestBuilder;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.exception.ContestException;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ContestBuilderImpl.
 */
public class ContestBuilderImpl implements ContestBuilder {

	/**
	 * The status.
	 */
	private static final Status STATUS_NEW = Status.NEW;
	/**
	 * The election event.
	 */
	private final ElectionEvent electionEvent;
	/**
	 * The alias.
	 */
	private final String title;
	/**
	 * The explanation text.
	 */
	private final String explanationText;
	/**
	 * The status.
	 */
	private final String fullBlank;
	/**
	 * The template is a type of the Context.
	 */
	private final String template;
	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The questions.
	 */
	private Set<ExtraDataTypeValue> extraDataTypeValues = new HashSet<>(0);

	/**
	 * The attributes.
	 */
	private Set<Attribute> attributes = new HashSet<>(0);

	/**
	 * The questions.
	 */
	private Set<Question> questions = new HashSet<>(0);

	/**
	 * The contest translations.
	 */
	private Set<ContestTranslation> contestTranslations = new HashSet<>(0);

	/**
	 * The contest.
	 */
	private Contest contest;

	public ContestBuilderImpl(final ElectionEvent electionEvent, final CreateContestRequest createContestRequest) {
		super();
		this.electionEvent = electionEvent;
		this.title = createContestRequest.getTitle();
		this.alias = createContestRequest.getAlias();
		this.description = createContestRequest.getDescription();
		this.explanationText = createContestRequest.getExplanationText();
		this.fullBlank = createContestRequest.getFullBlank();
		this.template = createContestRequest.getTemplate();
		this.attributes = createContestRequest.getAttributes();
		this.questions = createContestRequest.getQuestions();
		this.extraDataTypeValues = createContestRequest.getExtraDataTypeValues();
	}

	public ContestBuilderImpl(final Contest contest, final UpdateContestRequest updateContestRequest) {
		super();
		this.contest = contest;
		this.electionEvent = contest.getElectionEvent();
		this.title = updateContestRequest.getTitle();
		this.alias = updateContestRequest.getAlias();
		this.description = updateContestRequest.getDescription();
		this.explanationText = updateContestRequest.getExplanationText();
		this.fullBlank = updateContestRequest.getFullBlank();
		this.template = updateContestRequest.getTemplate();
		this.extraDataTypeValues = updateContestRequest.getExtraDataTypeValues();
		this.attributes = updateContestRequest.getAttributes();
		this.questions = updateContestRequest.getQuestions();
		this.contestTranslations = updateContestRequest.getContestTranslations();
	}

	/**
	 * Builds the contest.
	 *
	 * @return the contest
	 */
	@Override
	public Contest build() {

		validateFields();
		Date now = new Date();
		if (contest == null) {

			contest = new Contest();
			contest.setId(PrimaryKeyGenerator.generate());
			contest.setCreated(now);
		} else {
			contest.getExtraDataTypeValues().clear();
			contest.getAttributes().clear();
			contest.getQuestions().clear();
			contest.getContestTranslations().clear();
		}

		contest.setAlias(alias);
		contest.setElectionEvent(electionEvent);
		contest.setLastModified(now);
		contest.setTitle(title.trim());
		contest.setDescription(description);
		contest.setExplanationText(explanationText);
		contest.setTemplate(template);
		contest.setStatus(STATUS_NEW);
		contest.setFullBlank("true".equals(fullBlank));
		contest.getAttributes().addAll(attributes);
		contest.getQuestions().addAll(questions);
		contest.getExtraDataTypeValues().addAll(extraDataTypeValues);
		contest.getContestTranslations().addAll(contestTranslations);

		attributes.forEach(attr -> assignContestToAttributes(attr, contest));
		extraDataTypeValues.forEach(extraDataTypeValue -> extraDataTypeValue.setContest(contest));
		questions.forEach(question -> assignContestToAttributes(question, contest));

		return contest;
	}

	private void assignContestToAttributes(Attribute attr, Contest contest) {
		attr.setContest(contest);
		attr.getStructureRelations().forEach(children -> assignContestToAttributes(children, contest));
	}

	private void assignContestToAttributes(Question question, Contest contest) {
		question.setContest(contest);
		question.getAttribute().setContest(contest);
		question.getBlankAttribute().setContest(contest);
		question.getWriteInAttribute().setContest(contest);
		question.getOptions().forEach(option -> option.getAttribute().setContest(contest));
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		if (electionEvent == null) {
			LogUtil.error("Election Event is null");
			throw new ContestException("Election Event is null");
		}

		if (title == null || title.isEmpty()) {
			LogUtil.info("Title must not be null in Contest");
			throw new ContestException("Title must not be null in Contest");
		}

		if (alias != null) {
			alias = alias.trim();
		}

		if (description != null) {
			description = description.trim();
		}
	}

}
