/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.io.IOException;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecryptEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxMixDecryptRequest;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxProcessStatus;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxMixDecryptProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.rest.client.MixDecryptBallotBoxesClient;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToMixDecrypt;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import retrofit2.Retrofit;

/**
 * The Class BallotBoxLockProxyImpl.
 */
@Service
public class BallotBoxMixDecryptProxyImpl implements BallotBoxMixDecryptProxy {

	/**
	 * The Constant BALLOT_BOX_RESOURCE_TYPE.
	 */
	private static final String BALLOT_BOX_RESOURCE_TYPE = "BallotBox";

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;

	@Autowired
	private KeyStoreService keyStoreService;

	/**
	 * The mix and decrypt context url builder.
	 */
	@Autowired
	private BallotBoxesContextUrlBuilder ballotBoxesContextUrlBuilder;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Mix and decrypt ballot boxes.
	 *
	 * @param electionEventId      the election event id
	 * @param entitiesToMixDecrypt the entities to mix and decrypt
	 * @return the mix and decrypt entities response
	 */
	@Override
	public MixDecryptEntitiesResponse mixDecryptBallotBoxes(final String electionEventId, final EntitiesToMixDecrypt entitiesToMixDecrypt) {

		LogUtil.debug(ActionOnResource.MIX_DECRYPT, "Mixing and decrypting ballot boxes...");

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		final MixDecryptEntitiesResponse mixDecryptEntitiesResponse = new MixDecryptEntitiesResponse();

		if (!electionEventData.getErrors().isEmpty()) {
			mixDecryptEntitiesResponse.setErrors(electionEventData.getErrors());
			LogUtil.info(ActionOnResource.MIX_DECRYPT, "Error mixing and decrypting ballot boxes. Election event not found: " + electionEventId);
			return mixDecryptEntitiesResponse;
		}

		if (!areBallotBoxesFromCorrectElectionEvent(electionEventId, mixDecryptEntitiesResponse, entitiesToMixDecrypt)) {
			return mixDecryptEntitiesResponse;
		}

		validateMixDecrypt(entitiesToMixDecrypt, mixDecryptEntitiesResponse);

		final List<String> idsToMixDecrypt = new ArrayList<>(entitiesToMixDecrypt.getIdsToMixDecrypt());

		idsToMixDecrypt.removeAll(mixDecryptEntitiesResponse.getIdsNotFound());

		idsToMixDecrypt.removeAll(mixDecryptEntitiesResponse.getIdsNotReady());

		LogUtil.debug("Number of ballot boxes that cannot be found: " + mixDecryptEntitiesResponse.getIdsNotFound().size());
		LogUtil.debug("Number of ballot boxes that are not ready to be mixed and decrypted because they are not ready: " + mixDecryptEntitiesResponse
				.getIdsNotReady().size());

		if (mixDecryptEntitiesResponse.getErrors().isEmpty() && !idsToMixDecrypt.isEmpty()) {
			startMixDecryptOfBallotBoxes(electionEventData, idsToMixDecrypt, mixDecryptEntitiesResponse);
		}

		return mixDecryptEntitiesResponse;
	}

	/**
	 * Start the mixing and decryption of ballot boxes.
	 *
	 * @param electionEventData          the election event data
	 * @param idsToMixDecrypt            the ids of the entities to mix and decrypt
	 * @param mixDecryptEntitiesResponse the mix and decrypt entities response
	 */
	private void startMixDecryptOfBallotBoxes(final ElectionEventData electionEventData, final List<String> idsToMixDecrypt,
			final MixDecryptEntitiesResponse mixDecryptEntitiesResponse) {

		LogUtil.debug("Requesting the Ballot Boxes mixing and decryption... ");

		try {

			final String pathBallotBoxes = ballotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes();
			final String tenantId = electionEventData.getElectionEvents().get(0).getTenant().getId();
			final String electionEventId = electionEventData.getElectionEvents().get(0).getId();

			final List<BallotBoxMixDecryptRequest> ballotBoxMixDecryptRequests = buildMixDecryptRequestData(idsToMixDecrypt);

			LogUtil.debug("Retrieving PrivateKey for signing the request...");

			final PrivateKey privateKey = keyStoreService.getPrivateKey();

			LogUtil.debug("URL (pathBallotBoxes) to be called: " + pathBallotBoxes);

			final Retrofit client = RestClientConnectionManager.getInstance()
					.getRestClientWithInterceptor(pathBallotBoxes, privateKey, NodeIdentifier.ADMIN_PORTAL);

			final MixDecryptBallotBoxesClient mixDecryptBallotBoxesClient = client.create(MixDecryptBallotBoxesClient.class);

			LogUtil.debug("Calling destination end point for mixing and decrypting Ballot Boxes...");

			final List<BallotBoxProcessStatus> ballotBoxesProcessStatuses = RetrofitConsumer
					.processResponse(mixDecryptBallotBoxesClient.mixDecryptBallotBoxes(tenantId, electionEventId, ballotBoxMixDecryptRequests));

			buildMixDecryptEntitiesResponse(mixDecryptEntitiesResponse, ballotBoxesProcessStatuses);

		} catch (final IllegalArgumentException | IOException | RestClientException | RetrofitException e) {
			handleExceptions(e, mixDecryptEntitiesResponse.getErrors());
		}

		LogUtil.debug("Requested to mix and decrypt ballot boxes.");

	}

	private List<BallotBoxMixDecryptRequest> buildMixDecryptRequestData(final List<String> idsToMixDecrypt) {
		final List<BallotBoxMixDecryptRequest> ballotBoxMixDecryptRequests = new ArrayList<>();

		for (final String ballotBoxId : idsToMixDecrypt) {
			final BallotBoxMixDecryptRequest ballotBoxProcessStatusRequest = new BallotBoxMixDecryptRequest();
			ballotBoxProcessStatusRequest.setId(ballotBoxId);
			ballotBoxMixDecryptRequests.add(ballotBoxProcessStatusRequest);
		}

		return ballotBoxMixDecryptRequests;
	}

	/**
	 * Handle exceptions.
	 *
	 * @param e      the e
	 * @param errors the errors
	 */
	private void handleExceptions(final Exception e, final List<ResponseError> errors) {
		LogUtil.error(e, "Failed to connect to voting portal");
		errors.add(ResponseError.createError(BALLOT_BOX_RESOURCE_TYPE, "N/A", "error.connecting.to.voting.portal"));
	}

	/**
	 * Builds the mix and decrypt start process entities response.
	 *
	 * @param ballotBoxProcessStatusResponse the ballot box process status response
	 * @param mixDecryptEntitiesResponse     the mix and decrypt entities response
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private void buildMixDecryptEntitiesResponse(final MixDecryptEntitiesResponse mixDecryptEntitiesResponse,
			final List<BallotBoxProcessStatus> ballotBoxesProcessStatuses) throws JsonParseException, JsonMappingException, IOException {

		mixDecryptEntitiesResponse.setResourceType(BALLOT_BOX_RESOURCE_TYPE);

		for (final BallotBoxProcessStatus ballotBoxProcessStatus : ballotBoxesProcessStatuses) {
			if ("CLOSED".equals(ballotBoxProcessStatus.getProcessStatus())) {
				mixDecryptEntitiesResponse.getIdsReady().add(ballotBoxProcessStatus.getBallotBoxId());
				LogUtil.info(ActionOnResource.MIX_DECRYPT, "OBJECT_ID=" + ballotBoxProcessStatus.getBallotBoxId() + " Ballot box was ready.");
			} else if ("NOT_CLOSED".equals(ballotBoxProcessStatus.getProcessStatus())) {
				mixDecryptEntitiesResponse.getIdsNotReady().add(ballotBoxProcessStatus.getBallotBoxId());
				LogUtil.info(ActionOnResource.MIX_DECRYPT, "OBJECT_ID=" + ballotBoxProcessStatus.getBallotBoxId() + " Ballot box was NOT ready.");
			} else if ("NOT_FOUND".equals(ballotBoxProcessStatus.getProcessStatus())) {
				mixDecryptEntitiesResponse.getIdsNotFound().add(ballotBoxProcessStatus.getBallotBoxId());
				LogUtil.info(ActionOnResource.MIX_DECRYPT, "OBJECT_ID=" + ballotBoxProcessStatus.getBallotBoxId() + " Ballot box was NOT found.");
			} else {
				LogUtil.warn(ActionOnResource.MIX_DECRYPT,
						"OBJECT_ID=" + ballotBoxProcessStatus.getBallotBoxId() + " Ballot box was in an unknown state.");
			}
		}

	}

	/**
	 * Are ballot boxes from correct election event.
	 *
	 * @param electionEventId            the election event id
	 * @param mixDecryptEntitiesResponse the mix and decrypt entities response
	 * @param entitiesToMixDecrypt       the entities to mix and decrypt
	 * @return true, if successful
	 */
	private boolean areBallotBoxesFromCorrectElectionEvent(final String electionEventId, final MixDecryptEntitiesResponse mixDecryptEntitiesResponse,
			final EntitiesToMixDecrypt entitiesToMixDecrypt) {

		return !hasBallotBoxFromDifferentElectionEvent(electionEventId, entitiesToMixDecrypt.getIdsToMixDecrypt(), mixDecryptEntitiesResponse);
	}

	/**
	 * Checks for ballot boxes from different election event.
	 *
	 * @param electionEventId            the election event id
	 * @param ballotBoxIds               the ballot boxes ids
	 * @param mixDecryptEntitiesResponse the mix and decrypt entities response
	 * @return true, if successful
	 */
	private boolean hasBallotBoxFromDifferentElectionEvent(final String electionEventId, final List<String> ballotBoxIds,
			final MixDecryptEntitiesResponse mixDecryptEntitiesResponse) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotBoxId : ballotBoxIds) {
			if (ballotBoxId == null) {
				continue;
			}

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(ballotBoxId);

			if (!ballotBoxData.getErrors().isEmpty()) {
				continue;
			}

			electionEventIdOther = ballotBoxData.getBallotBoxes().get(0).getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				mixDecryptEntitiesResponse.getErrors().add(ResponseError
						.createError("BallotBox", "id", ballotBoxId, "system.invalid.election.event.id.for.ballotBox", "Invalid election event ID"));
				has = true;
			}
		}

		return has;
	}

	private void validateMixDecrypt(final EntitiesToMixDecrypt entitiesToMixDecrypt, final MixDecryptEntitiesResponse mixDecryptEntitiesResponse) {

		for (final String idToMixDecrypt : entitiesToMixDecrypt.getIdsToMixDecrypt()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToMixDecrypt)) {
				LogUtil.error("Field contains illegal character.");
				mixDecryptEntitiesResponse.getErrors().add(ResponseError.createError("BallotBox", "id", "ballotBox.id.contains.illegal.character"));
				return;
			}

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(idToMixDecrypt);

			if (ballotBoxData.getErrors().isEmpty()) {
				validateBallotBoxStatusClosed(ballotBoxData.getBallotBoxes().get(0), entitiesToMixDecrypt.isIgnoreNotReady(),
						mixDecryptEntitiesResponse);
			} else {
				mixDecryptEntitiesResponse.getIdsNotFound().add(idToMixDecrypt);

				if (!entitiesToMixDecrypt.isIgnoreNotFound()) {
					LogUtil.error("Invalid ballot box to mix and decrypt with ID: " + idToMixDecrypt);
					mixDecryptEntitiesResponse.getErrors().add(ResponseError
							.createError("BallotBox", "id", idToMixDecrypt, "ballotBox.cannot.lock.invalid.id",
									"The id is invalid or the corresponding ballot box has been deleted."));
				}
			}
		}
	}

	private void validateBallotBoxStatusClosed(final BallotBox ballotBox, final boolean isIgnoreNotReadyEntities,
			final MixDecryptEntitiesResponse mixDecryptEntitiesResponse) {

		if (!ballotBox.getStatus().equals(Status.CLOSED) && !(ballotBox.isTest() && ballotBox.getStatus().equals(Status.LOCKED))) {

			mixDecryptEntitiesResponse.getIdsNotReady().add(ballotBox.getId());

			if (!isIgnoreNotReadyEntities) {
				LogUtil.error("You cannot mix and decrypt a ballot box that is not closed.");
				mixDecryptEntitiesResponse.getErrors().add(ResponseError
						.createError("BallotBox", "status", "cannot.mixdec.ballotBox.without.closed.status",
								"Ballot box of id " + ballotBox.getId() + " must be closed to mix and decrypt it."));
			}
		}

	}

}
