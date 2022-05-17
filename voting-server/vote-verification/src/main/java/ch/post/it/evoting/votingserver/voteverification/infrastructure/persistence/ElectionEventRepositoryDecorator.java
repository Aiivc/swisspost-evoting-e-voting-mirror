/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.infrastructure.persistence;

import javax.decorator.Decorator;
import javax.decorator.Delegate;
import javax.inject.Inject;

import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.EntryPersistenceException;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;

/**
 * Implementation of the repository with JPA
 */
@Decorator
public class ElectionEventRepositoryDecorator extends ElectionEventRepository {

	@Inject
	@Delegate
	private ElectionEventRepository electionEventRepository;

	@Override
	public ElectionEventEntity find(Integer integer) {
		return electionEventRepository.find(integer);
	}

	@Override
	public ElectionEventEntity save(ElectionEventEntity entity) throws DuplicateEntryException {
		return electionEventRepository.save(entity);
	}

	@Override
	public ElectionEventEntity update(ElectionEventEntity entity) throws EntryPersistenceException {
		return electionEventRepository.update(entity);
	}

	@Override
	public ElectionEventEntity findByElectionEventId(String electionEventId) throws ResourceNotFoundException {
		return electionEventRepository.findByElectionEventId(electionEventId);
	}
}
