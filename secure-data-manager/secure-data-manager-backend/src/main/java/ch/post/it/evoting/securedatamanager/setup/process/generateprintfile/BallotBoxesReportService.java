/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoterTypeType;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;

@Service
@ConditionalOnProperty("role.isSetup")
public class BallotBoxesReportService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotBoxesReportService.class);

	private final EvotingConfigService evotingConfigService;
	private final BallotBoxesReportFileRepository ballotBoxesReportFileRepository;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;

	public BallotBoxesReportService(
			final EvotingConfigService evotingConfigService,
			final BallotBoxesReportFileRepository ballotBoxesReportFileRepository,
			final ElectionEventContextPayloadService electionEventContextPayloadService) {
		this.evotingConfigService = evotingConfigService;
		this.ballotBoxesReportFileRepository = ballotBoxesReportFileRepository;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
	}

	/**
	 * Generates the Ballot Boxes report for the given election event.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public void generate(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Generating ballot boxes report... [electionEventId: {}]", electionEventId);

		// Retrieve authorization ids and verification card set ids from the election event context payload.
		final ImmutableMap<String, String> authorizationIdToVcsId = electionEventContextPayloadService.load(electionEventId)
				.getElectionEventContext().verificationCardSetContexts().stream()
				.collect(toImmutableMap(
						VerificationCardSetContext::getAuthorizationIdentification,
						VerificationCardSetContext::getVerificationCardSetId
				));
		LOGGER.debug("Loaded election event context payload. [electionEventId: {}]", electionEventId);

		// Retrieve voter counts by authorization.
		final Configuration configuration = evotingConfigService.load();
		final ImmutableMap<AuthorizationType, Map<VoterTypeType, Long>> countsByAuthorization = configuration.getAuthorizations().getAuthorization()
				.stream()
				.map(authorization ->
						ImmutableMap.entry(
								authorization,
								configuration.getRegister().getVoter().stream()
										.filter(voter -> voter.getAuthorization().equals(authorization.getAuthorizationIdentification()))
										.collect(Collectors.groupingBy(VoterType::getVoterType, Collectors.counting())))
				)
				.collect(toImmutableMap(LinkedHashMap::new));
		LOGGER.debug("Calculated voter counts by authorization. [electionEventId: {}]", electionEventId);

		// Create the ballot boxes report.
		final ImmutableList<BallotBoxInformation> ballotBoxesInformation = countsByAuthorization.entrySet().stream()
				.map(entry -> {
					final AuthorizationType authorizationType = entry.key();
					final String verificationCardSetId = authorizationIdToVcsId.get(authorizationType.getAuthorizationIdentification());
					final int countICH = Math.toIntExact(entry.value().getOrDefault(VoterTypeType.SWISSRESIDENT, 0L));
					final int countACH = Math.toIntExact(entry.value().getOrDefault(VoterTypeType.SWISSABROAD, 0L));
					final int countForeigner = Math.toIntExact(entry.value().getOrDefault(VoterTypeType.FOREIGNER, 0L));

					return new BallotBoxInformation(authorizationType.getAuthorizationName(), verificationCardSetId,
							authorizationType.isAuthorizationTest(), countICH, countACH, countForeigner);
				})
				.collect(toImmutableList());

		final BallotBoxesReport ballotBoxesReport = new BallotBoxesReport(electionEventId, ballotBoxesInformation);
		LOGGER.debug("Created ballot boxes report. [electionEventId: {}]", electionEventId);

		// Write the ballot boxes report to file.
		ballotBoxesReportFileRepository.save(electionEventId, ballotBoxesReport);
		LOGGER.debug("Saved boxes report. [electionEventId: {}]", electionEventId);
	}

}
