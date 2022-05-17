/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import java.util.Calendar;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.data.BallotBoxDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.commons.data.BallotDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.commons.data.ElectoralAuthorityDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.commons.data.VotingCardSetDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.election.event.service.DefaultDataService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class DefaultDataServiceImpl.
 */
@Service
public class DefaultDataServiceImpl implements DefaultDataService {

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * The electoral authority default data builder.
	 */
	@Autowired
	private ElectoralAuthorityDefaultDataBuilder electoralAuthorityDefaultDataBuilder;

	/**
	 * The ballot default data builder.
	 */
	@Autowired
	private BallotDefaultDataBuilder ballotDefaultDataBuilder;

	/**
	 * The ballot box default data builder.
	 */
	@Autowired
	private BallotBoxDefaultDataBuilder ballotBoxDefaultDataBuilder;

	/**
	 * The voting card set default data builder.
	 */
	@Autowired
	private VotingCardSetDefaultDataBuilder votingCardSetDefaultDataBuilder;

	/**
	 * The election event counters service.
	 */
	@Autowired
	private ElectionEventCountersService electionEventCountersService;

	@Autowired
	private DefaultDataSaver defaultDataSaver;

	/**
	 * Creates the default data for election event.
	 *
	 * @param electionEventId the election event id
	 */
	@Override
	@Transactional
	public void createDefaultDataForElectionEvent(final String electionEventId) {

		final ElectionEvent electionEvent = electionEventRepository.findById(electionEventId).orElseThrow(() -> new IllegalArgumentException("unknown election event id"));

		final Calendar now = Calendar.getInstance();

		final ElectoralAuthority electoralAuthority = electoralAuthorityDefaultDataBuilder.buildElectoralAuthority(electionEvent, now.getTime());

		final Ballot ballot = ballotDefaultDataBuilder.buildBallot(electionEvent, now.getTime());

		final BallotBox ballotBox = ballotBoxDefaultDataBuilder.buildBallotBox(electionEvent, electoralAuthority, ballot, now.getTime());

		final VotingCardSet votingCardSet = votingCardSetDefaultDataBuilder.buildVotingCardSet(electionEvent, ballotBox, now.getTime());

		defaultDataSaver.saveEntities(electionEvent, electoralAuthority, ballot, ballotBox, votingCardSet);

		updateObjectCounters(electionEvent, electoralAuthority, ballot, ballotBox, votingCardSet);
	}

	/**
	 * Update object counters.
	 *
	 * @param electionEvent      the election event
	 * @param electoralAuthority the electoral authority
	 * @param ballot             the ballot
	 * @param ballotBox          the ballot box
	 * @param votingCardSet      the voting card set
	 */
	private void updateObjectCounters(final ElectionEvent electionEvent, final ElectoralAuthority electoralAuthority, final Ballot ballot,
			final BallotBox ballotBox, final VotingCardSet votingCardSet) {
		electionEventCountersService.updateCount(electionEvent.getElectionEventCounters(), electoralAuthority);
		electionEventCountersService.updateCount(electionEvent.getElectionEventCounters(), ballot);
		electionEventCountersService.updateCount(electionEvent.getElectionEventCounters(), ballotBox);
		electionEventCountersService.updateCount(electionEvent.getElectionEventCounters(), votingCardSet);
	}
}
