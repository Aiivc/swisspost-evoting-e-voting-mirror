/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;

/**
 * The Class ElectoralAuthorityRemoveServiceImpl.
 */
@Service
public class ElectoralAuthorityRemoveServiceImpl implements ElectoralAuthorityRemoveService {

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * The election event counters service.
	 */
	@Autowired
	private ElectionEventCountersService electionEventCountersService;

	/**
	 * The election event counters repository.
	 */
	@Autowired
	private ElectionEventCountersRepository electionEventCountersRepository;

	/**
	 * The electoral authority and ballot boxes binding service.
	 */
	@Autowired
	private ElectoralAuthorityAndBallotBoxesBindingService electoralAuthorityAndBallotBoxesBindingService;

	/**
	 * The bindings resolver service.
	 */
	@Autowired
	private BindingsResolverService bindingsResolverService;

	/**
	 * Delete electoral authorities.
	 *
	 * @param electionEventId              the election event id
	 * @param electoralAuthoritiesToDelete the electoral authorities to delete
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse deleteElectoralAuthorities(final String electionEventId, final List<String> electoralAuthoritiesToDelete) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		if (electoralAuthoritiesToDelete == null) {
			return removeElectoralAuthoritiesResponse;
		}

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(electionEventId);

		if (hasElectoralAuthorityFromDifferentElectionEvent(electionEventId, electoralAuthoritiesToDelete, errors)) {
			removeElectoralAuthoritiesResponse.setErrors(errors);
			return removeElectoralAuthoritiesResponse;
		}

		for (final String electoralAuthorityId : electoralAuthoritiesToDelete) {

			if (electoralAuthorityId != null) {

				final Optional<ElectoralAuthority> electoralAuthorityToDelete = electoralAuthorityRepository.findById(electoralAuthorityId);

				if (!electoralAuthorityToDelete.isPresent()) {
					LogUtil.error("OBJECT_ID=" + electoralAuthorityId + " Electoral authority for election event with id " + electionEventId
							+ " not found");
				} else {

					if (!electoralAuthorityToDelete.get().getStatus().equals(Status.LOCKED)) {

						electoralAuthorityAndBallotBoxesBindingService.unbindBallotBoxesFromElectoralAuthority(electoralAuthorityId);

						electoralAuthorityRepository.deleteById(electoralAuthorityId);

						LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + electoralAuthorityId + " Electoral authority deleted.");

						electionEventCountersService.updateCount(electionEventCounters, electoralAuthorityToDelete.get());
					}
				}
			}
		}

		return removeElectoralAuthoritiesResponse;
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId       the election event id
	 * @param electoralAuthorityIds the electoral authority ids
	 * @return the checks for bindings data
	 */
	@Override
	public HasBindingsData hasBindings(final String electionEventId, final List<String> electoralAuthorityIds) {

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.setHasBindings(false);

		for (final String electoralAuthorityId : electoralAuthorityIds) {

			if (electoralAuthorityId != null) {

				final Optional<ElectoralAuthority> electoralAuthority = electoralAuthorityRepository.findById(electoralAuthorityId);

				if (!electoralAuthority.isPresent()) {
					LogUtil.error("OBJECT_ID=" + electoralAuthorityId + " Electoral authority for election event with id " + electionEventId
							+ " not found");
				} else if (electoralAuthority.get().getElectionEvent().getId().equals(electionEventId)) {

					if (bindingsResolverService.hasTheElectoralAuthorityBindings(electoralAuthorityId)) {
						LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electoralAuthorityId + " The electoral authority has bindings.");
						hasBindingsData.setHasBindings(true);
					}
				} else {
					hasBindingsData.getErrors().add(ResponseError
							.createError("ElectoralAuthority", "id", electoralAuthorityId, "system.invalid.election.event.id.for.electoralAuthority",
									"Electoral authority is from different election event."));
				}
			}
		}

		return hasBindingsData;
	}

	/**
	 * Checks for electoral authority from different election event.
	 *
	 * @param electionEventId       the election event id
	 * @param electoralAuthorityIds the electoral authority ids
	 * @param errors                the errors
	 * @return true, if successful
	 */
	private boolean hasElectoralAuthorityFromDifferentElectionEvent(final String electionEventId, final List<String> electoralAuthorityIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String electoralAuthorityId : electoralAuthorityIds) {
			if (electoralAuthorityId != null) {

				final Optional<ElectoralAuthority> electoralAuthorityToDelete = electoralAuthorityRepository.findById(electoralAuthorityId);

				if (electoralAuthorityToDelete.isPresent()) {
					electionEventIdOther = electoralAuthorityToDelete.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError.createError("ElectoralAuthority", "id", electoralAuthorityId,
								"system.invalid.election.event.id.for.electoralAuthority",
								"Electoral authority is from election event with id: " + electionEventIdOther));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}

}
