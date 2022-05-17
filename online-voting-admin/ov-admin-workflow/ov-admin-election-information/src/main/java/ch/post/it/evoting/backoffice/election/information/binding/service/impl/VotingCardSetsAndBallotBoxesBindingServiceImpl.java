/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.VotingCardSetsBallotBoxesBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;

/**
 * The Class VotingCardSetsBallotBoxesBindingServiceImpl.
 */
@Service
public class VotingCardSetsAndBallotBoxesBindingServiceImpl implements VotingCardSetsAndBallotBoxesBindingService {

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * Gets the not bound voting cards for ballot box.
	 *
	 * @param ballotBoxId              the ballot box id
	 * @param excludedVotingCardSetIds the excluded voting card set ids
	 * @param pageNumber               the page number
	 * @param pageSize                 the page size
	 * @param orderFieldNames          the order field names
	 * @param orderDirections          the order directions
	 * @return the not bound voting cards for ballot box
	 */
	@Override
	public VotingCardSetPage getNotBoundVotingCardsForBallotBox(final String ballotBoxId, final List<String> excludedVotingCardSetIds,
			final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + ballotBoxId + " Getting not bound voting cards to ballot box.");

		final VotingCardSetPage emptyVotingCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<VotingCardSet>(), "N/A", "N/A");

		final Optional<BallotBox> ballotBoxOpt = ballotBoxRepository.findById(ballotBoxId);

		if (!ballotBoxOpt.isPresent()) {
			return emptyVotingCardSetPage;
		}
		final BallotBox ballotBox = ballotBoxOpt.get();

		if (ballotBox.getElectionEvent() == null || ballotBox.getElectionEvent().getId().length() == 0) {
			return emptyVotingCardSetPage;
		}

		final String electionEventId = ballotBox.getElectionEvent().getId();
		final String electionEventTitle = ballotBox.getElectionEvent().getTitle();

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<VotingCardSet> page = null;
		VotingCardSetPage votingCardSetPage = null;

		try {
			page = getVotingCardSets(excludedVotingCardSetIds, electionEventId, ballotBoxId, pageRequest);

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotBoxId + " Got not bound voting cards to ballot box.");

			votingCardSetPage = buildVotingCardSetPage(page, electionEventId, electionEventTitle);

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the not bound voting cards for ballot box.");
			return emptyVotingCardSetPage;
		}

		return votingCardSetPage;
	}

	/**
	 * Bind voting card sets.
	 *
	 * @param ballotBoxId      the ballot box id
	 * @param votingCardSetIds the voting card set ids
	 * @return the sets the
	 */
	@Override
	@Transactional
	public Set<VotingCardSet> bindVotingCardSetsToBallotBox(final String ballotBoxId, final List<String> votingCardSetIds) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotBoxId + " Binding voting card sets to ballot box.");

		final BallotBox ballotBox = ballotBoxRepository.findById(ballotBoxId)
				.orElseThrow(() -> new VotingCardSetsBallotBoxesBindingException("Ballot box id not found"));

		for (final String votingCardSetId : votingCardSetIds) {

			final VotingCardSet votingCardSet = votingCardSetRepository.findById(votingCardSetId)
					.orElseThrow(() -> new VotingCardSetsBallotBoxesBindingException("Voting card set id not found"));

			// In case a voting card set belongs to a ballot box unbind it
			final BallotBox balBox = votingCardSet.getBallotBox();

			if (balBox != null) {
				balBox.getVotingCardSets().remove(votingCardSet);
				votingCardSet.setBallotBox(null);
			}

			// Make the bind
			votingCardSet.setBallotBox(ballotBox);
			ballotBox.getVotingCardSets().add(votingCardSet);

			LogUtil.debug(ActionOnResource.BIND,
					"OBJECT_ID=" + ballotBoxId + " Bound voting card set with id " + votingCardSetId + " to ballot box.");
		}

		return ballotBox.getVotingCardSets();
	}

	/**
	 * Unbind voting card sets.
	 *
	 * @param ballotBoxId the ballot box id
	 */
	@Override
	@Transactional
	public void unbindVotingCardSetsFromBallotBox(final String ballotBoxId) {

		LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + ballotBoxId + " Unbinding voting card sets from ballot box.");

		final BallotBox ballotBox = ballotBoxRepository.findById(ballotBoxId)
				.orElseThrow(() -> new VotingCardSetsBallotBoxesBindingException("Ballot box id not found"));

		if (ballotBox.getVotingCardSets().isEmpty()) {
			return;
		}

		for (final VotingCardSet votingCardSet : ballotBox.getVotingCardSets()) {
			votingCardSet.setBallotBox(null);
			votingCardSetRepository.saveAndFlush(votingCardSet);

			LogUtil.debug(ActionOnResource.UNBIND,
					"OBJECT_ID=" + ballotBoxId + " Unbound voting card set with id " + ballotBoxId + " from ballot box.");
		}

		ballotBox.getVotingCardSets().clear();
		ballotBoxRepository.saveAndFlush(ballotBox);
	}

	/**
	 * Bind ballot box to voting card set.
	 *
	 * @param votingCardSet    the voting card set
	 * @param boundBallotBoxId the bound ballot box id
	 */
	@Override
	@Transactional
	public void bindBallotBoxToVotingCardSet(final VotingCardSet votingCardSet, final String boundBallotBoxId) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + votingCardSet.getId() + " Binding ballot box to voting card set.");

		BallotBox ballotBox = null;

		if (boundBallotBoxId != null) {
			ballotBox = ballotBoxRepository.findById(boundBallotBoxId)
					.orElseThrow(() -> new BallotBoxesBallotsBindingException("Ballot box id not found"));
		}

		votingCardSet.setBallotBox(ballotBox);
		votingCardSetRepository.save(votingCardSet);

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + votingCardSet.getId() + " Bound ballot box to voting card set.");
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @param excludedVotingCardSetIds the excluded voting card set ids
	 * @param electionEventId          the election event id
	 * @param ballotBoxId              the ballot box id
	 * @param pageRequest              the page request
	 * @return the voting card sets
	 */
	private Page<VotingCardSet> getVotingCardSets(final List<String> excludedVotingCardSetIds, final String electionEventId, final String ballotBoxId,
			final PageRequest pageRequest) {

		final Page<VotingCardSet> page;

		if (excludedVotingCardSetIds == null || excludedVotingCardSetIds.isEmpty()) {
			page = votingCardSetRepository.findNotBoundToBallotBoxVotingCardSets(electionEventId, ballotBoxId, pageRequest);
		} else {
			page = votingCardSetRepository.findNotBoundToBallotBoxVotingCardSets(electionEventId, ballotBoxId, excludedVotingCardSetIds, pageRequest);
		}

		return page;
	}

	/**
	 * Builds the voting card set page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the voting card set page
	 */
	private VotingCardSetPage buildVotingCardSetPage(final Page<VotingCardSet> page, final String electionEventId, final String electionEventTitle) {

		final VotingCardSetPage votingCardSetPage;

		if (page == null) {
			votingCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<VotingCardSet>(), "N/A", "N/A");
		} else {
			votingCardSetPage = new VotingCardSetPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(),
					page.getNumberOfElements(), page.getContent(), electionEventId, electionEventTitle);
		}

		return votingCardSetPage;
	}

}
