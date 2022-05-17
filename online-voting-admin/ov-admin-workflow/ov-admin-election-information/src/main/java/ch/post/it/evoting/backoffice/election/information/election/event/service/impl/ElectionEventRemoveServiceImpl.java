/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventRemoveService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class ElectionEventRemoveServiceImpl.
 */
@Service
public class ElectionEventRemoveServiceImpl implements ElectionEventRemoveService {

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * The bindings resolver service.
	 */
	@Autowired
	private BindingsResolverService bindingsResolverService;

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventIds the election event ids
	 * @return the checks for bindings data
	 */
	@Override
	public HasBindingsData hasBindings(final List<String> electionEventIds) {

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.setHasBindings(false);

		for (final String electionEventId : electionEventIds) {

			if (electionEventId != null) {

				if (bindingsResolverService.hasTheElectionEventBindings(electionEventId)) {
					LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Election event has bindings.");
					hasBindingsData.setHasBindings(true);
					break;
				}
			}
		}

		return hasBindingsData;
	}

	/**
	 * Delete election events.
	 *
	 * @param electionEventsToDelete the election events to delete
	 * @return the list of not deleted
	 */
	@Override
	public List<String> deleteElectionEvents(final List<String> electionEventsToDelete) {

		final List<String> notDeleted = new ArrayList<String>();

		if (electionEventsToDelete == null) {
			LogUtil.error("Null election events to delete list");
			return notDeleted;
		}

		loopIdsAndDeleteThem(electionEventsToDelete, notDeleted);

		return notDeleted;
	}

	/**
	 * Loop ids and delete them.
	 *
	 * @param electionEventsToDelete the election events to delete
	 * @param notDeleted             the not deleted
	 */
	private void loopIdsAndDeleteThem(final List<String> electionEventsToDelete, final List<String> notDeleted) {

		for (final String electionEventId : electionEventsToDelete) {

			if (electionEventId == null) {
				continue;
			}

			if (bindingsResolverService.hasTheElectionEventBindings(electionEventId)) {

				LogUtil.warn(ActionOnResource.DELETE, "OBJECT_ID=" + electionEventId + " Could not delete election event due to dependencies");
				notDeleted.add(electionEventId);

			} else {

				final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);

				if (!electionEvent.isPresent()) {
					LogUtil.warn("OBJECT_ID=" + electionEventId + " Election event not found");
				} else {

					if (electionEvent.get().getStatus().equals(Status.LOCKED)) {
						notDeleted.add(electionEventId);
					} else {
						electionEventRepository.deleteById(electionEventId);
						LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + electionEventId + " Election event deleted.");
					}
				}
			}
		}
	}

}
