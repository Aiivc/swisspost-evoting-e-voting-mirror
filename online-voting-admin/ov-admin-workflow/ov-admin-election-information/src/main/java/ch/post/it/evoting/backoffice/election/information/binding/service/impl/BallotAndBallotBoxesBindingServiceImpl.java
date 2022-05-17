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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;

/**
 * The Class BallotToBallotBoxesBindingServiceImpl.
 */
@Service
public class BallotAndBallotBoxesBindingServiceImpl implements BallotAndBallotBoxesBindingService {

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * Gets the not bound ballot boxes for ballot.
	 *
	 * @param ballotId             the ballot id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param pageNumber           the page number
	 * @param pageSize             the page size
	 * @param orderFieldNames      the order field names
	 * @param orderDirections      the order directions
	 * @return the not bound ballot boxes for ballot
	 */
	@Override
	public BallotBoxPage getNotBoundBallotBoxesForBallot(final String ballotId, final List<String> excludedBallotBoxIds, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + ballotId + " Getting not bound ballot boxes to ballot.");

		final BallotBoxPage emptyBallotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<BallotBox>(), "N/A", "N/A");

		final Optional<Ballot> ballotOpt = ballotRepository.findById(ballotId);

		if (!ballotOpt.isPresent()) {
			return emptyBallotBoxPage;
		}

		final Ballot ballot = ballotOpt.get();
		if (ballot.getElectionEvent() == null) {
			return emptyBallotBoxPage;
		}

		final String electionEventId = ballot.getElectionEvent().getId();
		final String electionEventTitle = ballot.getElectionEvent().getTitle();

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<BallotBox> page;
		BallotBoxPage ballotBoxPage;

		try {
			if (excludedBallotBoxIds == null || excludedBallotBoxIds.isEmpty()) {
				page = ballotBoxRepository.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, pageRequest);
			} else {
				page = ballotBoxRepository.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, excludedBallotBoxIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotId + " Got not bound ballot boxes to ballot.");
			ballotBoxPage = buildBallotBoxPage(page, electionEventId, electionEventTitle);

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the not bound ballot boxes for ballot.");
			return emptyBallotBoxPage;
		}

		return ballotBoxPage;
	}

	/**
	 * Bind ballot boxes to ballot.
	 *
	 * @param ballotId     the ballot id
	 * @param ballotBoxIds the ballot box ids
	 * @return the sets the
	 */
	@Override
	@Transactional
	public Set<BallotBox> bindBallotBoxesToBallot(final String ballotId, final List<String> ballotBoxIds) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotId + " Binding ballotBoxes to ballot.");

		final Optional<Ballot> ballotOpt = ballotRepository.findById(ballotId);

		if (!ballotOpt.isPresent()) {
			throw new BallotBoxesBallotsBindingException("Ballot id not found");
		}
		final Ballot ballot = ballotOpt.get();

		for (final String ballotBoxId : ballotBoxIds) {

			final Optional<BallotBox> ballotBoxOpt = ballotBoxRepository.findById(ballotBoxId);

			if (!ballotBoxOpt.isPresent()) {
				throw new BallotBoxesBallotsBindingException("Ballot Box id not found");
			}
			final BallotBox ballotBox = ballotBoxOpt.get();

			// In case a ballotBox belongs to a ballot, unbind it!
			final Ballot bal = ballotBox.getBallot();

			if (bal != null) {
				bal.getBallotBoxes().remove(ballotBox);
				ballotBox.setBallot(null);
			}

			// Make the bind
			ballotBox.setBallot(ballot);
			ballot.getBallotBoxes().add(ballotBox);

			LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotId + " Bound ballotBox with id " + ballotBoxId + " to ballot.");
		}

		return ballot.getBallotBoxes();
	}

	/**
	 * Unbind ballot boxes from ballot.
	 *
	 * @param ballotId the ballot id
	 */
	@Override
	@Transactional
	public void unbindBallotBoxesFromBallot(final String ballotId) {

		LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + ballotId + " Unbinding ballot boxes from ballot.");

		final Optional<Ballot> ballotOpt = ballotRepository.findById(ballotId);

		if (!ballotOpt.isPresent()) {
			throw new BallotBoxesBallotsBindingException("Ballot id not found");
		}
		final Ballot ballot = ballotOpt.get();

		if (ballot.getBallotBoxes().isEmpty()) {
			return;
		}

		for (final BallotBox ballotBox : ballot.getBallotBoxes()) {
			ballotBox.setBallot(null);
			ballotBoxRepository.saveAndFlush(ballotBox);

			LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + ballotId + " Unbound ballot box with id " + ballotBox.getId() + " from ballot.");
		}

		ballot.getBallotBoxes().clear();
		ballotRepository.saveAndFlush(ballot);

	}

	/**
	 * Bind ballot to ballot box.
	 *
	 * @param ballotBox     the ballot box
	 * @param boundBallotId the bound ballot id
	 */
	@Override
	@Transactional
	public void bindBallotToBallotBox(final BallotBox ballotBox, final String boundBallotId) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotBox.getId() + " Binding ballot with id " + boundBallotId + " to ballot box.");

		Optional<Ballot> ballot = Optional.empty();

		if (boundBallotId != null) {
			ballot = ballotRepository.findById(boundBallotId);

			if (!ballot.isPresent()) {
				throw new BallotBoxesBallotsBindingException("Ballot id not found");
			}
		}

		ballotBox.setBallot(ballot.orElse(null));
		ballotBoxRepository.save(ballotBox);

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotBox.getId() + " Bound ballot with id " + boundBallotId + " to ballot box.");
	}

	/**
	 * Builds the ballot box page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the ballot box page
	 */
	private BallotBoxPage buildBallotBoxPage(final Page<BallotBox> page, final String electionEventId, final String electionEventTitle) {

		final BallotBoxPage ballotBoxPage;

		if (page == null) {
			ballotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<BallotBox>(), "N/A", "N/A");
		} else {
			ballotBoxPage = new BallotBoxPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(),
					page.getNumberOfElements(), page.getContent(), electionEventId, electionEventTitle);
		}

		return ballotBoxPage;
	}
}
