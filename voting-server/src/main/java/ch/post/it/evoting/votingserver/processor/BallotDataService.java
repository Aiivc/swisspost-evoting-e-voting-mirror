/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.domain.configuration.BallotDataPayload;

/**
 * Saves and retrieves the ballot data.
 */
@Service
public class BallotDataService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotDataService.class);

	private final ObjectMapper objectMapper;
	private final BallotDataRepository ballotDataRepository;

	public BallotDataService(
			final ObjectMapper objectMapper,
			final BallotDataRepository ballotDataRepository) {
		this.objectMapper = objectMapper;
		this.ballotDataRepository = ballotDataRepository;
	}

	/**
	 * Saves the ballot data.
	 *
	 * @param ballotDataPayload the ballot data payload. Must be non-null.
	 * @throws UncheckedIOException if an error occurs while serializing the ballot.
	 */
	public void saveBallotData(final BallotDataPayload ballotDataPayload) throws UncheckedIOException {
		checkNotNull(ballotDataPayload);

		final byte[] serializedBallot;
		try {
			serializedBallot = objectMapper.writeValueAsBytes(ballotDataPayload.ballot());
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize ballot.", e);
		}

		final BallotDataEntity ballotDataEntity = new BallotDataEntity.Builder()
				.setBallotId(ballotDataPayload.ballotId())
				.setElectionEventId(ballotDataPayload.electionEventId())
				.setBallotJson(serializedBallot)
				.setBallotTextsJson(ballotDataPayload.ballotTextsJson().getBytes(StandardCharsets.UTF_8))
				.build();

		ballotDataRepository.save(ballotDataEntity);
		LOGGER.info("Ballot and ballotTexts successfully saved. [electionEventId: {}, ballotId: {}]",
				ballotDataEntity.getElectionEventId(), ballotDataEntity.getBallotId());
	}

	public Ballot findBallotByElectionEventIdAndBallotId(final String electionEventId, final String ballotId) {
		final BallotDataEntity ballotDataEntity = findBallotDataEntity(electionEventId, ballotId);

		try {
			return objectMapper.readValue(ballotDataEntity.getBallotJson(), Ballot.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Cannot deserialize the ballot from ballot data. [electionEventId: %s, ballotId: %s]",
							ballotDataEntity.getElectionEventId(), ballotDataEntity.getBallotId()), e);
		}
	}

	public String findBallotTextByElectionEventIdAndBallotId(final String electionEventId, final String ballotId) {
		final BallotDataEntity ballotDataEntity = findBallotDataEntity(electionEventId, ballotId);

		return new String(ballotDataEntity.getBallotTextsJson(), StandardCharsets.UTF_8);
	}

	private BallotDataEntity findBallotDataEntity(final String electionEventId, final String ballotId) {
		validateUUID(electionEventId);
		validateUUID(ballotId);

		return ballotDataRepository.findByElectionEventIdAndBallotId(electionEventId, ballotId)
				.orElseThrow(
						() -> new IllegalStateException(String.format("Ballot data not found. [electionEventId: %s, ballotId: %s]", electionEventId,
								ballotId)));
	}
}
