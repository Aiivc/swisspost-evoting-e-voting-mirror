/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkState;
import static org.msgpack.core.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.tally.FactorizedVotesPayload;

@Service
public class FactorizedVotesService {

	private final FactorizedVotesFileRepository factorizedVotesFileRepository;

	public FactorizedVotesService(final FactorizedVotesFileRepository factorizedVotesFileRepository) {
		this.factorizedVotesFileRepository = factorizedVotesFileRepository;
	}

	public void save(final FactorizedVotesPayload payload) {
		checkNotNull(payload);

		final String electionEventId = payload.getElectionEventId();
		final String ballotId = payload.getBallotId();
		final String ballotBoxId = payload.getBallotBoxId();

		checkState(!factorizedVotesFileRepository.exists(electionEventId, ballotId, ballotBoxId),
				"Requested factorized votes payload already exists. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
				electionEventId, ballotId, ballotBoxId);

		factorizedVotesFileRepository.save(payload);
	}

	public FactorizedVotesPayload load(final String electionEventId, final String ballotId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);

		return factorizedVotesFileRepository.load(electionEventId, ballotId, ballotBoxId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Requested factorized votes payload is not present. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
								electionEventId, ballotId, ballotBoxId)));
	}
}
