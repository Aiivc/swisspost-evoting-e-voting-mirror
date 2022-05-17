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
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesElectoralAuthoritiesBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;

/**
 * The Class ElectoralAuthorityAndBallotBoxesBindingServiceImpl.
 */
@Service
public class ElectoralAuthorityAndBallotBoxesBindingServiceImpl implements ElectoralAuthorityAndBallotBoxesBindingService {

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * The electoralAuthority box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * Gets the not bound ballot boxes for electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param pageNumber           the page number
	 * @param pageSize             the page size
	 * @param orderFieldNames      the order field names
	 * @param orderDirections      the order directions
	 * @return the not bound ballot boxes for electoral authority
	 */
	@Override
	public BallotBoxPage getNotBoundBallotBoxesForElectoralAuthority(final String electoralAuthorityId, final List<String> excludedBallotBoxIds,
			final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + electoralAuthorityId + " Getting not bound ballot boxes to electoral authority.");

		final BallotBoxPage emptyBallotBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<BallotBox>(), "N/A", "N/A");

		final Optional<ElectoralAuthority> electoralAuthorityOpt = electoralAuthorityRepository.findById(electoralAuthorityId);

		if (!electoralAuthorityOpt.isPresent()) {
			return emptyBallotBoxPage;
		}
		final ElectoralAuthority electoralAuthority = electoralAuthorityOpt.get();

		if (electoralAuthority.getElectionEvent() == null) {
			return emptyBallotBoxPage;
		}

		final String electionEventId = electoralAuthority.getElectionEvent().getId();
		final String electionEventTitle = electoralAuthority.getElectionEvent().getTitle();

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<BallotBox> page;
		BallotBoxPage ballotBoxPage;

		try {
			if (excludedBallotBoxIds == null || excludedBallotBoxIds.isEmpty()) {
				page = ballotBoxRepository.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, pageRequest);
			} else {
				page = ballotBoxRepository
						.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, excludedBallotBoxIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electoralAuthorityId + " Got not bound ballot boxes to electoral authority.");
			ballotBoxPage = buildBallotBoxPage(page, electionEventId, electionEventTitle);

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the not bound ballot boxes for electoral authority.");
			return emptyBallotBoxPage;
		}

		return ballotBoxPage;
	}

	/**
	 * Bind electoralAuthority boxes to electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param ballotBoxIds         the electoralAuthority box ids
	 * @return the sets the
	 */
	@Override
	@Transactional
	public Set<BallotBox> bindBallotBoxesToElectoralAuthority(final String electoralAuthorityId, final List<String> ballotBoxIds) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + electoralAuthorityId + " Binding ballot boxes to the electoral authority.");

		final Optional<ElectoralAuthority> electoralAuthority = electoralAuthorityRepository.findById(electoralAuthorityId);
		if (!electoralAuthority.isPresent()) {
			throw new BallotBoxesElectoralAuthoritiesBindingException("Electoral authority id not found");
		}

		for (final String ballotBoxId : ballotBoxIds) {

			final Optional<BallotBox> ballotBoxOpt = ballotBoxRepository.findById(ballotBoxId);
			if (!ballotBoxOpt.isPresent()) {
				throw new BallotBoxesElectoralAuthoritiesBindingException("Ballot Box id not found");
			}

			final BallotBox ballotBox = ballotBoxOpt.get();

			// In case a ballotBox belongs to an electoralAuthority, unbind it!
			final ElectoralAuthority electAuth = ballotBox.getElectoralAuthority();

			if (electAuth != null) {
				electAuth.getBallotBoxes().remove(ballotBox);
				ballotBox.setElectoralAuthority(null);
			}

			// Make the bind
			ballotBox.setElectoralAuthority(electoralAuthority.get());
			electoralAuthority.get().getBallotBoxes().add(ballotBox);

			LogUtil.debug(ActionOnResource.BIND,
					"OBJECT_ID=" + electoralAuthorityId + " Bound ballot box with id " + ballotBoxId + " to the electoral authority.");
		}

		return electoralAuthority.get().getBallotBoxes();
	}

	/**
	 * Unbind electoralAuthority boxes from electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 */
	@Override
	@Transactional
	public void unbindBallotBoxesFromElectoralAuthority(final String electoralAuthorityId) {

		LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + electoralAuthorityId + " Unbinding ballot boxes from the electoral authority.");

		final Optional<ElectoralAuthority> electoralAuthorityOpt = electoralAuthorityRepository.findById(electoralAuthorityId);
		if (!electoralAuthorityOpt.isPresent()) {
			throw new BallotBoxesElectoralAuthoritiesBindingException("ElectoralAuthority id not found");
		}
		final ElectoralAuthority electoralAuthority = electoralAuthorityOpt.get();

		if (electoralAuthority.getBallotBoxes().isEmpty()) {
			return;
		}

		for (final BallotBox ballotBox : electoralAuthority.getBallotBoxes()) {
			ballotBox.setElectoralAuthority(null);
			ballotBoxRepository.saveAndFlush(ballotBox);

			LogUtil.debug(ActionOnResource.UNBIND,
					"OBJECT_ID=" + electoralAuthorityId + " Unbound ballot box with id " + ballotBox.getId() + " from the electoral authority.");
		}

		electoralAuthority.getBallotBoxes().clear();
		electoralAuthorityRepository.saveAndFlush(electoralAuthority);

	}

	/**
	 * Bind electoral authority to ballot box.
	 *
	 * @param ballotBox                 the ballot box
	 * @param boundElectoralAuthorityId the bound electoral authority id
	 */
	@Override
	@Transactional
	public void bindElectoralAuthorityToBallotBox(final BallotBox ballotBox, final String boundElectoralAuthorityId) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotBox.getId() + " Binding electoral authority to ballot box.");

		ElectoralAuthority electoralAuthority = null;

		if (boundElectoralAuthorityId != null) {
			electoralAuthority = electoralAuthorityRepository.findById(boundElectoralAuthorityId)
					.orElseThrow(() -> new BallotBoxesElectoralAuthoritiesBindingException("Electoral authority id not found"));
		}

		ballotBox.setElectoralAuthority(electoralAuthority);
		ballotBoxRepository.save(ballotBox);

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotBox.getId() + " Bound electoral authority to ballot box.");
	}

	/**
	 * Builds the electoralAuthority box page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the electoralAuthority box page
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
