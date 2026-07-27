/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.tally.mixdecrypt;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.ControlComponentVotesHashPayloadValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.domain.tally.GetMixnetInitialCiphertextsRequestPayload;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.votingserver.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.messaging.Serializer;
import ch.post.it.evoting.votingserver.process.BallotBoxStateService;

@Service
public class GetMixnetInitialCiphertextsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(GetMixnetInitialCiphertextsService.class);

	private final Serializer serializer;
	private final MessageHandler messageHandler;
	private final MixDecryptOnlinePayloadService mixDecryptOnlinePayloadService;
	private final MixDecryptService mixDecryptService;
	private final BallotBoxStateService ballotBoxStateService;

	public GetMixnetInitialCiphertextsService(
			final Serializer serializer,
			final MessageHandler messageHandler,
			final MixDecryptOnlinePayloadService mixDecryptOnlinePayloadService,
			final MixDecryptService mixDecryptService,
			final BallotBoxStateService ballotBoxStateService) {
		this.serializer = serializer;
		this.messageHandler = messageHandler;
		this.mixDecryptOnlinePayloadService = mixDecryptOnlinePayloadService;
		this.mixDecryptService = mixDecryptService;
		this.ballotBoxStateService = ballotBoxStateService;
	}

	@Transactional // Commits the ballot box status update together with the request dispatch as a single atomic unit.
	public void onRequest(final String electionEventId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		LOGGER.debug("Saving mixing status for the ballot box... [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		ballotBoxStateService.updateStatus(ballotBoxId, BallotBoxStatus.MIXING);

		LOGGER.info("Starting GetMixnetInitialCiphertexts requests. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		messageHandler.sendMessage(new GetMixnetInitialCiphertextsRequestPayload(electionEventId, ballotBoxId));
	}

	@Transactional
	public void onResponse(final String correlationId, final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads) {
		checkNotNull(correlationId);
		checkNotNull(controlComponentVotesHashPayloads);

		checkArgument(controlComponentVotesHashPayloads.size() == ControlComponentNode.numberOfIds(),
				"The Control Component Votes Hash Payloads must have %s elements.",
				ControlComponentNode.numberOfIds());

		final ControlComponentVotesHashPayload controlComponentVotesHashPayload = controlComponentVotesHashPayloads.get(0);
		final String electionEventId = controlComponentVotesHashPayload.getElectionEventId();
		final String ballotBoxId = controlComponentVotesHashPayload.getBallotBoxId();

		if (!controlComponentVotesHashPayloadsAreValid(electionEventId, ballotBoxId, controlComponentVotesHashPayloads)) {
			ballotBoxStateService.updateStatus(ballotBoxId, BallotBoxStatus.MIXING_ERROR);
			return;
		}

		final ImmutableList<ControlComponentVotesHashPayload> savedControlComponentVotesHashPayloads = mixDecryptOnlinePayloadService.getControlComponentVotesHashPayloads(
				electionEventId, ballotBoxId);
		final ImmutableList<ControlComponentVotesHashPayload> unsavedControlComponentVotesHashPayloads = controlComponentVotesHashPayloads.stream()
				.filter(payload -> !savedControlComponentVotesHashPayloads.contains(payload))
				.collect(toImmutableList());

		mixDecryptOnlinePayloadService.saveControlComponentVotesHashPayloads(unsavedControlComponentVotesHashPayloads);

		mixDecryptService.onRequest(electionEventId, ballotBoxId, controlComponentVotesHashPayloads);
	}

	public int extractNodeId(final ControlComponentVotesHashPayload controlComponentVotesHashPayload) {
		checkNotNull(controlComponentVotesHashPayload);
		return controlComponentVotesHashPayload.getNodeId();
	}

	public ControlComponentVotesHashPayload deserialize(final ImmutableByteArray messageBytes) {
		checkNotNull(messageBytes);
		return serializer.deserialize(messageBytes, ControlComponentVotesHashPayload.class);
	}

	/**
	 * Validates that the control components returned consistent votes hash payloads and that they agree on the list of confirmed votes to mix.
	 * <p>
	 * A failed validation is deliberately caught instead of propagated: this response is handled within the transaction that clears the in-progress
	 * messages and acknowledges the response message, so throwing would roll it back and have the message redelivered and replayed indefinitely. The
	 * failure is instead logged.
	 *
	 * @return {@code true} if the payloads are valid, {@code false} otherwise.
	 */
	private boolean controlComponentVotesHashPayloadsAreValid(final String electionEventId, final String ballotBoxId,
			final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads) {
		try {
			validate(electionEventId, ballotBoxId, controlComponentVotesHashPayloads);
			return true;
		} catch (final RuntimeException e) {
			LOGGER.error("The control component votes hash payloads failed validation. [electionEventId: {}, ballotBoxId: {}]",
					electionEventId, ballotBoxId, e);
			return false;
		}
	}

}
