/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenVerDatAlgorithm;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenVerDatOutput;
import ch.post.it.evoting.securedatamanager.shared.domain.VerificationCardSet;
import ch.post.it.evoting.securedatamanager.shared.service.BaseVotingCardSetService;
import ch.post.it.evoting.securedatamanager.shared.service.ElectionEventService;

/**
 * Service that invokes the GenVerDat algorithm described in the cryptographic protocol.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class GenVerDatService extends BaseVotingCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(GenVerDatService.class);

	private final GenVerDatAlgorithm genVerDatAlgorithm;
	private final ElectionEventService electionEventService;
	private final SetupKeyPairService setupKeyPairService;
	private final PrimesMappingTableService primesMappingTableService;
	private final EncryptionParametersConfigService encryptionParametersConfigService;

	@Value("${choiceCodeGenerationChunkSize:100}")
	private int chunkSize;

	@Autowired
	public GenVerDatService(
			final GenVerDatAlgorithm genVerDatAlgorithm,
			final ElectionEventService electionEventService,
			final SetupKeyPairService setupKeyPairService,
			final PrimesMappingTableService primesMappingTableService,
			final EncryptionParametersConfigService encryptionParametersConfigService) {
		this.genVerDatAlgorithm = genVerDatAlgorithm;
		this.electionEventService = electionEventService;
		this.setupKeyPairService = setupKeyPairService;
		this.primesMappingTableService = primesMappingTableService;
		this.encryptionParametersConfigService = encryptionParametersConfigService;
	}

	/**
	 * Invoke the GenVerDat algorithm.
	 */
	public List<GenVerDatOutput> genVerDat(final VerificationCardSet precomputeContext, final int numberOfVotingCardsToGenerate) {
		checkNotNull(precomputeContext);
		checkArgument(numberOfVotingCardsToGenerate >= 0, "The number of voting cards to generate must be positive.");
		checkArgument(chunkSize >= 0, "The chunk size must be positive.");

		final String electionEventId = precomputeContext.electionEventId();
		final String verificationCardSetId = precomputeContext.verificationCardSetId();

		checkArgument(electionEventService.exists(electionEventId), "The election event id does not exist.");

		// Get the setup public key.
		final GqGroup encryptionGroup = encryptionParametersConfigService.loadEncryptionGroup(electionEventId);
		final ElGamalMultiRecipientPublicKey setupPublicKey = setupKeyPairService.load(electionEventId).getPublicKey();
		checkState(encryptionGroup.equals(setupPublicKey.getGroup()), "The group of the setup public key must be equal to the encryption group.");

		// Retrieve the primes mapping table.
		final PrimesMappingTable primesMappingTable = primesMappingTableService.load(electionEventId, verificationCardSetId);

		// Build full-sized chunks (i.e. with `chunkSize` elements)
		final int fullChunkCount = numberOfVotingCardsToGenerate / chunkSize;
		final List<GenVerDatOutput> genVerDatOutputs = IntStream.range(0, fullChunkCount)
				.mapToObj(chunkId -> {

					LOGGER.debug("Generating verification data... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
							verificationCardSetId, chunkId);

					// Generate verification data. Since we chunk the payloads, we are not directly working with the number of eligible voters (N_E),
					// but rather with the chunk size as input of the algorithm.
					final GenVerDatOutput genVerDatOutput = genVerDatAlgorithm.genVerDat(electionEventId, setupPublicKey, chunkSize,
							primesMappingTable);

					LOGGER.info(
							"Successfully generated the verification data. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
							electionEventId, verificationCardSetId, chunkId);

					return genVerDatOutput;
				})
				.collect(Collectors.toCollection(ArrayList::new));

		// Build an eventual last chunk with the remaining elements.
		final int lastChunkSize = numberOfVotingCardsToGenerate % chunkSize;
		if (lastChunkSize > 0) {
			LOGGER.debug("Generating verification data... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
					verificationCardSetId, fullChunkCount);
			genVerDatOutputs.add(genVerDatAlgorithm.genVerDat(electionEventId, setupPublicKey, lastChunkSize, primesMappingTable));
			LOGGER.info(
					"Successfully generated the verification data. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
					verificationCardSetId, fullChunkCount);
		}

		LOGGER.info(
				"Successfully executed the GenVerDat algorithm. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		return genVerDatOutputs;
	}

}

