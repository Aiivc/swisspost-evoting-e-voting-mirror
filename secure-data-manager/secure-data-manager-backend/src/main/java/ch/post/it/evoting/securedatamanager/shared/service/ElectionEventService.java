/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.securedatamanager.shared.domain.CCKeysAlreadyExistException;
import ch.post.it.evoting.securedatamanager.shared.repository.ElectionEventRepository;

import reactor.core.publisher.Mono;

/**
 * This is a service for handling election event entities.
 */
@Service
public class ElectionEventService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventService.class);
	private final ElectionEventRepository electionEventRepository;
	private final ControlComponentPublicKeysService controlComponentPublicKeysService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final boolean isVotingPortalEnabled;
	private final WebClientFactory webClientFactory;

	public ElectionEventService(
			final ElectionEventRepository electionEventRepository,
			final WebClientFactory webClientFactory,
			final ControlComponentPublicKeysService controlComponentPublicKeysService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {
		this.electionEventRepository = electionEventRepository;
		this.webClientFactory = webClientFactory;
		this.controlComponentPublicKeysService = controlComponentPublicKeysService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Uploads the election event context and requests the Control Components keys for an election event based on the given id.
	 *
	 * @param electionEventId identifies the election event for which Control Components keys are requested.
	 * @throws CCKeysAlreadyExistException if Control Components keys already exist.
	 */
	@Transactional
	public void requestCCKeys(final String electionEventId) throws CCKeysAlreadyExistException {
		checkState(isVotingPortalEnabled, "The voting-portal connection is not enabled.");
		validateUUID(electionEventId);

		if (controlComponentPublicKeysService.exist(electionEventId)) {
			throw new CCKeysAlreadyExistException(
					String.format("The Control Components keys already exist for this election event. [electionEventId: %s]", electionEventId));
		}

		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);

		final List<ControlComponentPublicKeysPayload> controlComponentPublicKeysPayloads = webClientFactory.getWebClient(
						String.format("Upload Election Event Context and request for the Control Components keys failed. [electionEventId: %s]",
								electionEventId))
				.post()
				.uri(uriBuilder -> uriBuilder.path("api/v1/configuration/setupvoting/keygeneration/electionevent/{electionEventId}")
						.build(electionEventId))
				.accept(MediaType.APPLICATION_JSON)
				.body(Mono.just(electionEventContextPayload), ElectionEventContextPayload.class)
				.retrieve()
				.bodyToFlux(ControlComponentPublicKeysPayload.class)
				.collectList()
				.block();

		checkState(controlComponentPublicKeysPayloads != null,
				"Response of the request for the Control Components keys body is null. [electionEventId: %s]",
				electionEventId);

		LOGGER.info(
				"Successfully uploaded the election event context payload and retrieved control component public keys payloads. [electionEventId: {}]",
				electionEventId);

		checkState(controlComponentPublicKeysPayloads.size() == ControlComponentConstants.NODE_IDS.size(),
				"There number of control component public keys payloads expected is incorrect. [received: %s, expected: %s, electionEventId: %s]",
				controlComponentPublicKeysPayloads.size(), ControlComponentConstants.NODE_IDS.size(), electionEventId);

		final Set<Integer> payloadNodeIds = controlComponentPublicKeysPayloads.stream()
				.map(ControlComponentPublicKeysPayload::getControlComponentPublicKeys)
				.map(ControlComponentPublicKeys::nodeId)
				.collect(Collectors.toSet());

		checkState(payloadNodeIds.equals(ControlComponentConstants.NODE_IDS),
				"The control component public keys payloads node ids do not match the expected node ids. [received: %s, expected: %s, electionEventId: %s]",
				payloadNodeIds, ControlComponentConstants.NODE_IDS, electionEventId);

		controlComponentPublicKeysPayloads.forEach(payload -> checkState(payload.getElectionEventId().equals(electionEventId),
				"The controlComponentPublicKeysPayload's election event id must correspond to the election event id of the request"));
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		controlComponentPublicKeysPayloads.forEach(payload -> checkState(payload.getEncryptionGroup().equals(encryptionGroup),
				"The controlComponentPublicKeysPayload's group must correspond to the group stored by the secure-data-manager."));

		controlComponentPublicKeysPayloads.forEach(controlComponentPublicKeysService::save);
		LOGGER.info("Successfully saved control component public keys payloads. [electionEventId: {}]", electionEventId);
	}

	/**
	 * @return the election event alias based on the given id.
	 */
	public String getElectionEventAlias(final String electionEventId) {
		validateUUID(electionEventId);

		return electionEventRepository.getElectionEventAlias(electionEventId);
	}

	/**
	 * @return the election event description based on the given id.
	 */
	public String getElectionEventDescription(final String electionEventId) {
		validateUUID(electionEventId);

		return electionEventRepository.getElectionEventDescription(electionEventId);
	}

	public LocalDateTime getDateFrom(final String electionEventId) {
		validateUUID(electionEventId);

		return LocalDateTime.parse(electionEventRepository.getDateFrom(electionEventId), DateTimeFormatter.ISO_DATE_TIME);
	}

	public LocalDateTime getDateTo(final String electionEventId) {
		validateUUID(electionEventId);

		return LocalDateTime.parse(electionEventRepository.getDateTo(electionEventId), DateTimeFormatter.ISO_DATE_TIME);
	}

	public boolean exists(final String electionEventId) {
		validateUUID(electionEventId);

		return electionEventRepository.exists(electionEventId);
	}

}
