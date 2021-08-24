/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;

/**
 * The Class DefaultDataSaver.
 */
@Component
class DefaultDataSaver {

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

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
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * Save entities.
	 *
	 * @param electionEvent      the election event
	 * @param electoralAuthority the electoral authority
	 * @param ballot             the ballot
	 * @param ballotBox          the ballot box
	 * @param votingCardSet      the voting card set
	 */
	@Transactional
	public void saveEntities(final ElectionEvent electionEvent, final ElectoralAuthority electoralAuthority, final Ballot ballot,
			final BallotBox ballotBox, final VotingCardSet votingCardSet) {

		electoralAuthorityRepository.save(electoralAuthority);
		ballotRepository.save(ballot);
		ballotBoxRepository.save(ballotBox);
		votingCardSetRepository.save(votingCardSet);
		electionEventRepository.save(electionEvent);
	}

}
