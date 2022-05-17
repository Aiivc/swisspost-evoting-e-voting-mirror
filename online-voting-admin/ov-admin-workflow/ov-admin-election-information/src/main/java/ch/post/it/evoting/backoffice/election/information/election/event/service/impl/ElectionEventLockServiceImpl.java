/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventLockService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class ElectionEventLockServiceImpl.
 */
@Service
public class ElectionEventLockServiceImpl implements ElectionEventLockService {

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * Lock election events.
	 *
	 * @param electionEventsToLock the election events to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockElectionEvents(final List<String> electionEventsToLock) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		lockedEntitiesResponse.setResourceType("ElectionEvent");

		final List<ElectionEvent> electionEvents = electionEventRepository.findAllById(electionEventsToLock);

		int numberOfEntitiesLocked = 0;
		for (final ElectionEvent electionEvent : electionEvents) {
			if (electionEvent.getStatus() != null && electionEvent.getStatus().equals(Status.LOCKED)) {
				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + electionEvent.getId() + " Election event was already locked.");

			} else {

				electionEvent.setStatus(Status.LOCKED);
				electionEventRepository.save(electionEvent);
				numberOfEntitiesLocked++;

				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + electionEvent.getId() + " Election event locked.");
			}
		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}
}
