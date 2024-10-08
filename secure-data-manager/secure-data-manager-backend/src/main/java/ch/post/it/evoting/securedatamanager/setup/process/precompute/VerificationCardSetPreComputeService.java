/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.precompute;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.securedatamanager.setup.process.SetupKeyPairService;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenVerDatOutput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenVerDatService;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

/**
 * Service that deals with the pre-computation of verification card sets.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class VerificationCardSetPreComputeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerificationCardSetPreComputeService.class);

	private final BallotBoxService ballotBoxService;
	private final GenVerDatService genVerDatService;
	private final SetupKeyPairService setupKeyPairService;
	private final ElectionEventService electionEventService;
	private final VerificationCardSetRepository verificationCardSetRepository;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final VerificationCardSetPreComputationPersistenceService verificationCardSetPrecomputationPersistenceService;
	private final int chunkSize;

	public VerificationCardSetPreComputeService(
			final BallotBoxService ballotBoxService,
			final GenVerDatService genVerDatService,
			final SetupKeyPairService setupKeyPairService,
			final ElectionEventService electionEventService,
			final VerificationCardSetRepository verificationCardSetRepository,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final VerificationCardSetPreComputationPersistenceService verificationCardSetPrecomputationPersistenceService,
			@Value("${choiceCodeGenerationChunkSize:100}")
			final int chunkSize) {
		this.ballotBoxService = ballotBoxService;
		this.genVerDatService = genVerDatService;
		this.setupKeyPairService = setupKeyPairService;
		this.electionEventService = electionEventService;
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.verificationCardSetPrecomputationPersistenceService = verificationCardSetPrecomputationPersistenceService;
		this.chunkSize = chunkSize;
	}

	public void preComputeVerificationCardSet(final VerificationCardSet precomputeContext)
			throws ResourceNotFoundException {
		final String electionEventId = precomputeContext.electionEventId();
		final String verificationCardSetId = precomputeContext.verificationCardSetId();

		checkArgument(electionEventService.exists(electionEventId), "The election event id of the given context does not exist.");

		LOGGER.debug("Starting pre-computation of verification card set... [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		final int numberOfVotingCardsToGenerate = verificationCardSetRepository.getNumberOfVotingCards(electionEventId, verificationCardSetId);
		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);
		final ElGamalMultiRecipientPublicKey setupPublicKey = setupKeyPairService.load(electionEventId).getPublicKey();
		final PrimesMappingTable primesMappingTable = electionEventContextPayloadService.loadPrimesMappingTable(electionEventId,
				verificationCardSetId);

		LOGGER.debug(
				"Generating voting cards... [numberOfVotingCardsToGenerate: {}, electionEventId: {}, verificationCardSetId: {}]",
				numberOfVotingCardsToGenerate, electionEventId, verificationCardSetId);

		final ImmutableList<GenVerDatOutput> genVerDatOutputs = genVerDatService.genVerDat(precomputeContext, numberOfVotingCardsToGenerate,
				chunkSize,
				electionEventContextPayload, setupPublicKey, primesMappingTable);

		final GqGroup encryptionGroup = electionEventContextPayloadService.loadEncryptionGroup(precomputeContext.electionEventId());
		checkState(genVerDatOutputs.stream().parallel().map(GenVerDatOutput::getGroup).allMatch(group -> group.equals(encryptionGroup)),
				"The group from the GenVerDat outputs does not correspond to the encryption group.");

		final String ballotBoxesByElectionEvent = ballotBoxService.listByElectionEvent(electionEventId);

		// Build and persist payloads to request the return code generation (choice return codes and vote cast return code) from the control components.
		verificationCardSetPrecomputationPersistenceService.persistPreComputationPayloads(precomputeContext, genVerDatOutputs,
				ballotBoxesByElectionEvent);

		LOGGER.info("Successfully generated voting cards. [numberGenerated: {}, electionEventId: {}, verificationCardSetId: {}]",
				numberOfVotingCardsToGenerate, electionEventId, verificationCardSetId);

		// Update the verification card set status to 'pre-computed'.
		configurationEntityStatusService.update(Status.PRECOMPUTED.name(), verificationCardSetId, verificationCardSetRepository);
		LOGGER.info("Updated verification card set status to pre-computed. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);
	}

}

