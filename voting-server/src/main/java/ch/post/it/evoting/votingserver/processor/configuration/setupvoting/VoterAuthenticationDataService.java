/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;
import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationDataPayload;

@Service
public class VoterAuthenticationDataService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VoterAuthenticationDataService.class);

	private final VoterAuthenticationDataRepository voterAuthenticationDataRepository;

	public VoterAuthenticationDataService(final VoterAuthenticationDataRepository voterAuthenticationDataRepository) {
		this.voterAuthenticationDataRepository = voterAuthenticationDataRepository;
	}

	public void saveAllVoterAuthenticationData(final SetupComponentVoterAuthenticationDataPayload setupComponentVoterAuthenticationDataPayload) {
		checkNotNull(setupComponentVoterAuthenticationDataPayload);

		final String electionEventId = setupComponentVoterAuthenticationDataPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentVoterAuthenticationDataPayload.getVerificationCardSetId();

		setupComponentVoterAuthenticationDataPayload.getSetupComponentVoterAuthenticationData()
				.forEach(setupComponentVoterAuthenticationData -> {
					final String votingCardSetId = setupComponentVoterAuthenticationData.votingCardSetId();
					final String ballotBoxId = setupComponentVoterAuthenticationData.ballotBoxId();
					final String ballotId = setupComponentVoterAuthenticationData.ballotId();
					final String verificationCardId = setupComponentVoterAuthenticationData.verificationCardId();
					final String votingCardId = setupComponentVoterAuthenticationData.votingCardId();
					final String credentialId = setupComponentVoterAuthenticationData.credentialId();
					final VoterAuthenticationDataEntity voterAuthenticationDataEntity = new VoterAuthenticationDataEntity(electionEventId,
							verificationCardSetId, votingCardSetId, ballotBoxId, ballotId, verificationCardId, votingCardId, credentialId);

					voterAuthenticationDataRepository.save(voterAuthenticationDataEntity);
				});

		LOGGER.info("Successfully saved all voter authentication data. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);
	}

	public SetupComponentVoterAuthenticationData getVoterAuthenticationData(final String electionEventId, final String credentialId) {
		validateUUID(electionEventId);
		validateUUID(credentialId);

		final VoterAuthenticationDataEntity voterAuthenticationDataEntity =
				voterAuthenticationDataRepository.findByElectionEventIdAndCredentialId(electionEventId, credentialId)
						.orElseThrow(() -> new IllegalStateException(
								String.format("No voter authentication data entity found. [electionEventId: %s, credentialId: %s]", electionEventId,
										credentialId)));
		LOGGER.info("Retrieved voter authentication data.[electionEventId: {}, credentialId: {}]", electionEventId, credentialId);

		return new SetupComponentVoterAuthenticationData(
				electionEventId,
				voterAuthenticationDataEntity.getVerificationCardSetId(),
				voterAuthenticationDataEntity.getVotingCardSetId(),
				voterAuthenticationDataEntity.getBallotBoxId(),
				voterAuthenticationDataEntity.getBallotId(),
				voterAuthenticationDataEntity.getVerificationCardId(),
				voterAuthenticationDataEntity.getVotingCardId(),
				credentialId
		);
	}

}
