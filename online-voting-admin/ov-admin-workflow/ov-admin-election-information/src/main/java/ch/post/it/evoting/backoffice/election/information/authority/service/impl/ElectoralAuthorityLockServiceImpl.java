/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ch.post.it.evoting.backoffice.election.information.JsonUtils;
import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;

/**
 * The Class ElectoralAuthorityLockServiceImpl.
 */
@Service
public class ElectoralAuthorityLockServiceImpl implements ElectoralAuthorityLockService {

	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * Lock electoral authorities and request the Online Mixing Nodes public keys corresponding to the EA being locked
	 *
	 * @param electionEventId       the election event id
	 * @param electoralAuthorityIds the electoral authorities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockElectoralAuthorities(final String electionEventId, final List<String> electoralAuthorityIds) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		int numEntitiesNotReady = 0;
		int numberOfEntitiesLocked = 0;
		final List<String> idsNotReady = new ArrayList<>();
		final List<ResponseError> errors = new ArrayList<>();

		if (hasElectoralAuthorityFromDifferentElectionEvent(electionEventId, electoralAuthorityIds, errors)) {
			lockedEntitiesResponse.setErrors(errors);
			return lockedEntitiesResponse;
		}

		lockedEntitiesResponse.setResourceType("ElectoralAuthority");

		final List<ElectoralAuthority> electoralAuthorities = electoralAuthorityRepository.findAllById(electoralAuthorityIds);

		if (electoralAuthorities.isEmpty()) {
			lockedEntitiesResponse.setNumberOfEntitiesNotFound(electoralAuthorityIds.size());
			return lockedEntitiesResponse;
		}

		final List<ElectoralAuthority> electoralAuthoritiesReady = electoralAuthorities.stream().filter(ea -> ea.getStatus().equals(Status.NEW))
				.collect(Collectors.toList());

		if (!electoralAuthoritiesReady.isEmpty()) {
			for (final ElectoralAuthority electoralAuthority : electoralAuthorities) {
				if (electoralAuthority.getStatus() != null && electoralAuthority.getStatus().equals(Status.LOCKED)) {
					LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + electoralAuthority.getId() + " Electoral authority was already locked.");
				} else {
					electoralAuthority.setStatus(Status.LOCKED);
					electoralAuthorityRepository.save(electoralAuthority);
					numberOfEntitiesLocked++;

					LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + electoralAuthority.getId() + " Electoral authority locked.");
				}
			}
		}

		lockedEntitiesResponse.setNumberOfEntitiesNotReady(numEntitiesNotReady);
		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);

		lockedEntitiesResponse.setIdsNotReady(idsNotReady);

		return lockedEntitiesResponse;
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

				final Optional<ElectoralAuthority> electoralAuthority = electoralAuthorityRepository.findById(electoralAuthorityId);

				if (electoralAuthority.isPresent()) {

					electionEventIdOther = electoralAuthority.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError.createError("ElectoralAuthority", "id", electoralAuthorityId,
								"system.invalid.election.event.id.for.electoralAuthority", "Invalid election event ID"));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}
}
