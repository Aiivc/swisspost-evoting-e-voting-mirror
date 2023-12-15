/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.JsonConstants.EMPTY_OBJECT;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import jakarta.json.JsonObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupMatrix;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.setup.domain.EncryptedNodeLongReturnCodeSharesChunk;
import ch.post.it.evoting.securedatamanager.setup.domain.EncryptedSingleNodeLongReturnCodeSharesChunk;
import ch.post.it.evoting.securedatamanager.setup.domain.ReturnCodesGenerationOutput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.CombineEncLongCodeSharesAlgorithm;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.CombineEncLongCodeSharesContext;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.CombineEncLongCodeSharesInput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.CombineEncLongCodeSharesOutput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenCMTableAlgorithm;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenCMTableContext;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenCMTableInput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenCMTableOutput;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.repository.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.service.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.service.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;

@Service
@ConditionalOnProperty("role.isSetup")
public class VotingCardSetDataGenerationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetDataGenerationService.class);

	private final GenCMTableAlgorithm genCMTableAlgorithm;
	private final ElectionEventService electionEventService;
	private final SetupKeyPairService setupKeyPairService;
	private final VotingCardSetRepository votingCardSetRepository;
	private final PrimesMappingTableService primesMappingTableService;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;
	private final EncryptionParametersConfigService encryptionParametersConfigService;
	private final CombineEncLongCodeSharesAlgorithm combineEncLongCodeSharesAlgorithm;
	private final NodeContributionsResponsesService nodeContributionsResponsesService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService;

	private final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;

	public VotingCardSetDataGenerationService(
			final GenCMTableAlgorithm genCMTableAlgorithm,
			final ElectionEventService electionEventService,
			final SetupKeyPairService setupKeyPairService,
			final VotingCardSetRepository votingCardSetRepository,
			final PrimesMappingTableService primesMappingTableService,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms,
			final EncryptionParametersConfigService encryptionParametersConfigService,
			final CombineEncLongCodeSharesAlgorithm combineEncLongCodeSharesAlgorithm,
			final NodeContributionsResponsesService nodeContributionsResponsesService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository) {
		this.genCMTableAlgorithm = genCMTableAlgorithm;
		this.electionEventService = electionEventService;
		this.setupKeyPairService = setupKeyPairService;
		this.votingCardSetRepository = votingCardSetRepository;
		this.primesMappingTableService = primesMappingTableService;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
		this.encryptionParametersConfigService = encryptionParametersConfigService;
		this.combineEncLongCodeSharesAlgorithm = combineEncLongCodeSharesAlgorithm;
		this.nodeContributionsResponsesService = nodeContributionsResponsesService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.encryptedNodeLongReturnCodeSharesService = encryptedNodeLongReturnCodeSharesService;
		this.setupComponentVerificationDataPayloadFileRepository = setupComponentVerificationDataPayloadFileRepository;
	}

	/**
	 * Calls the CombineEncLongCodeShares and GenCMTable algorithms.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param votingCardSetId the voting card set id. Must be non-null and a valid UUID.
	 * @return a {@link ReturnCodesGenerationOutput} containing outputs of the CombineEncLongCodeShares and GenCMTable algorithms.
	 * @throws NullPointerException      if {@code electionEventId} or {@code votingCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code votingCardSetId} is invalid.
	 */
	public ReturnCodesGenerationOutput generate(final String electionEventId, final String votingCardSetId) {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);
		checkArgument(electionEventService.exists(electionEventId), "The given election event ID does not exist. [electionEventId: %s]",
				electionEventId);
		checkArgument(votingCardSetRepository.exists(electionEventId, votingCardSetId),
				"The given voting card set ID does not belong to the given election event ID. [votingCardSetId: %s, electionEventId: %s]",
				votingCardSetId, electionEventId);

		final GqGroup encryptionGroup = encryptionParametersConfigService.loadEncryptionGroup(electionEventId);
		final String verificationCardSetId = getVerificationCardSetId(electionEventId, votingCardSetId);

		// Load Setup secret key
		final ElGamalMultiRecipientPrivateKey setupSecretKey = setupKeyPairService.load(electionEventId).getPrivateKey();

		// Load node contributions chunk paths
		final List<Path> nodeContributionsChunkPaths = nodeContributionsResponsesService.loadAllChunkPaths(electionEventId, verificationCardSetId);
		verifyChunkPaths(electionEventId, verificationCardSetId, nodeContributionsChunkPaths);

		LOGGER.info("Node contributions chunk paths successfully loaded."
						+ " [electionEventId: {}, votingCardSetId: {}, verificationCardSetId: {}, chunks: {}]", electionEventId, votingCardSetId,
				verificationCardSetId, nodeContributionsChunkPaths.size());

		final List<ReturnCodesGenerationOutputChunk> returnCodesGenerationOutputChunks = nodeContributionsChunkPaths.stream()
				.parallel()
				.map(nodeContributionsPath -> {
					// Load node contributions chunk and convert it
					final NodeContributionsResponsesService.NodeContributionsChunk nodeContributionsChunk = nodeContributionsResponsesService.loadNodeContributionsChunk(
							nodeContributionsPath);
					final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk = encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(
							electionEventId, verificationCardSetId, nodeContributionsChunk);

					final int chunkId = encryptedNodeLongReturnCodeSharesChunk.getChunkId();

					// Prepare and call CombineEncLongCodeShares algorithm
					final PrimesMappingTable primesMappingTable = primesMappingTableService.load(electionEventId, verificationCardSetId);
					final CombineEncLongCodeSharesContext combineEncLongCodeSharesContext = new CombineEncLongCodeSharesContext.Builder()
							.setEncryptionGroup(encryptionGroup)
							.setElectionEventId(electionEventId)
							.setVerificationCardSetId(verificationCardSetId)
							.setSetupSecretKey(setupSecretKey)
							.setNumberOfVotingOptions(primesMappingTable.size())
							.setNumberOfEligibleVoters(encryptedNodeLongReturnCodeSharesChunk.getVerificationCardIds().size())
							.build();
					final CombineEncLongCodeSharesInput combineEncLongCodeSharesInput = prepareCombineEncLongCodeSharesInput(
							encryptedNodeLongReturnCodeSharesChunk);
					final CombineEncLongCodeSharesOutput combineEncLongCodeSharesOutput = combineEncLongCodeSharesAlgorithm.combineEncLongCodeShares(
							combineEncLongCodeSharesContext, combineEncLongCodeSharesInput);
					LOGGER.info(
							"Encrypted long return code shares successfully combined. [electionEventId: {}, votingCardSetId: {}, verificationCardSetId: {}, chunkId: {}]",
							electionEventId, votingCardSetId, verificationCardSetId, chunkId);

					// Prepare and call genCMTable algorithm
					final List<String> correctnessInformation = primesMappingTableAlgorithms.getCorrectnessInformation(primesMappingTable,
							List.of());

					final GenCMTableContext genCMTableContext = new GenCMTableContext.Builder()
							.setEncryptionGroup(encryptionGroup)
							.setElectionEventId(electionEventId)
							.setVerificationCardSetId(verificationCardSetId)
							.setSetupSecretKey(setupSecretKey)
							.setCorrectnessInformation(correctnessInformation)
							.build();
					final GenCMTableInput genCMTableInput = new GenCMTableInput(
							encryptedNodeLongReturnCodeSharesChunk.getVerificationCardIds(),
							combineEncLongCodeSharesOutput.getEncryptedPreChoiceReturnCodesVector(),
							GroupVector.from(combineEncLongCodeSharesOutput.getPreVoteCastReturnCodesVector()));
					final GenCMTableOutput genCMTableOutput = genCMTableAlgorithm.genCMTable(genCMTableContext, genCMTableInput);
					LOGGER.info(
							"Return codes mapping table successfully generated. [electionEventId: {}, votingCardSetId: {}, verificationCardSetId: {}, chunkId: {}]",
							electionEventId, votingCardSetId, verificationCardSetId, chunkId);

					return new ReturnCodesGenerationOutputChunk(encryptedNodeLongReturnCodeSharesChunk.getVerificationCardIds(),
							combineEncLongCodeSharesOutput.getLongVoteCastReturnCodesAllowList(), genCMTableOutput);
				})
				.toList();

		final int numberOfEligibleVoters = electionEventContextPayloadService.load(electionEventId).getElectionEventContext()
				.verificationCardSetContexts()
				.stream()
				.filter(verificationCardSetContext -> verificationCardSetContext.getVerificationCardSetId().equals(verificationCardSetId))
				.map(VerificationCardSetContext::getNumberOfVotingCards)
				.collect(MoreCollectors.onlyElement());
		final Set<String> treatedVerificationCardIds = returnCodesGenerationOutputChunks.stream()
				.flatMap(chunk -> chunk.verificationCardIds().stream())
				.collect(Collectors.toUnmodifiableSet());
		checkState(numberOfEligibleVoters == treatedVerificationCardIds.size());

		LOGGER.info("Return codes generation finished. [electionEventId: {}, votingCardSetId: {}, verificationCardSetId: {}]", electionEventId,
				votingCardSetId, verificationCardSetId);

		final List<String> verificationCardIds = new ArrayList<>();
		final List<String> longVoteCastReturnCodesAllowList = new ArrayList<>();
		final List<String> shortVoteCastReturnCodes = new ArrayList<>();
		final List<List<String>> shortChoiceReturnCodes = new ArrayList<>();
		final SortedMap<String, String> returnCodesMappingTable = new TreeMap<>();
		returnCodesGenerationOutputChunks.forEach(returnCodesGenerationOutputChunk -> {
			verificationCardIds.addAll(returnCodesGenerationOutputChunk.verificationCardIds());
			longVoteCastReturnCodesAllowList.addAll(returnCodesGenerationOutputChunk.longVoteCastReturnCodesAllowList());
			shortChoiceReturnCodes.addAll(returnCodesGenerationOutputChunk.genCMTableOutput().shortChoiceReturnCodes());
			shortVoteCastReturnCodes.addAll(returnCodesGenerationOutputChunk.genCMTableOutput().shortVoteCastReturnCodes());
			returnCodesMappingTable.putAll(returnCodesGenerationOutputChunk.genCMTableOutput().returnCodesMappingTable());
		});

		return new ReturnCodesGenerationOutput.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardIds(verificationCardIds)
				.setShortVoteCastReturnCodes(shortVoteCastReturnCodes)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
				.setReturnCodesMappingTable(returnCodesMappingTable)
				.setShortChoiceReturnCodes(shortChoiceReturnCodes)
				.build();
	}

	/**
	 * Verifies the consistency of the chunks' paths between the SetupComponentVerificationDataPayloads and ControlComponentCodeSharesPayloads.
	 */
	private void verifyChunkPaths(final String electionEventId, final String verificationCardSetId, final List<Path> nodeContributionsChunkPaths) {
		checkState(!nodeContributionsChunkPaths.isEmpty(), "No node contributions responses. [electionEventId: %s, verificationCardSetId: %s]",
				electionEventId, verificationCardSetId);

		final List<Path> verificationDataPayloadChunkPaths = setupComponentVerificationDataPayloadFileRepository.findAllPathsOrderByChunkId(
				electionEventId, verificationCardSetId);
		checkState(nodeContributionsChunkPaths.size() == verificationDataPayloadChunkPaths.size(),
				"The SetupComponentVerificationDataPayloads and ControlComponentCodeSharesPayloads have different chunk counts. "
						+ "[electionEventId: %s, verificationCardSetId: %s, setupComponentChunkCount: %s, , controlComponentChunkCount: %s]",
				electionEventId, verificationCardSetId, verificationDataPayloadChunkPaths.size(), nodeContributionsChunkPaths.size());

		IntStream.range(0, nodeContributionsChunkPaths.size())
				.forEach(i -> {
					final Path nodeContributionChunkPath = nodeContributionsChunkPaths.get(i);
					final Path verificationDataPayloadChunkPath = verificationDataPayloadChunkPaths.get(i);
					final int nodeContributionsChunkId = nodeContributionsResponsesService.getChunkId(nodeContributionChunkPath);
					final int verificationDataPayloadChunkId = setupComponentVerificationDataPayloadFileRepository.getChunkId(
							verificationDataPayloadChunkPath);
					checkState(i == nodeContributionsChunkId && nodeContributionsChunkId == verificationDataPayloadChunkId,
							"The chunk ID sequence is interrupted or incomplete. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
							verificationCardSetId);
				});
	}

	private String getVerificationCardSetId(final String electionEventId, final String votingCardSetId) {
		final String votingCardSetAsJson = votingCardSetRepository.find(votingCardSetId);
		checkState(isNotEmpty(votingCardSetAsJson) && !EMPTY_OBJECT.equals(votingCardSetAsJson),
				"No voting card set found. [electionEventId: %s, votingCardSetId: %s]", electionEventId, votingCardSetId);

		final JsonObject votingCardSet = JsonUtils.getJsonObject(votingCardSetAsJson);
		return votingCardSet.getString(JsonConstants.VERIFICATION_CARD_SET_ID);
	}

	private CombineEncLongCodeSharesInput prepareCombineEncLongCodeSharesInput(
			final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk) {

		// Prepare the input matrix from the node return codes values
		final List<EncryptedSingleNodeLongReturnCodeSharesChunk> nodeReturnCodesValues = encryptedNodeLongReturnCodeSharesChunk.getNodeReturnCodesValues();

		final List<List<ElGamalMultiRecipientCiphertext>> partialChoiceReturnCodesColumns = nodeReturnCodesValues.stream()
				.parallel()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getExponentiatedEncryptedPartialChoiceReturnCodes)
				.toList();
		final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> partialChoiceReturnCodesMatrix = GroupMatrix.fromColumns(
				partialChoiceReturnCodesColumns);

		final List<List<ElGamalMultiRecipientCiphertext>> confirmationKeysColumns = nodeReturnCodesValues.stream()
				.parallel()
				.map(EncryptedSingleNodeLongReturnCodeSharesChunk::getExponentiatedEncryptedConfirmationKeys)
				.toList();
		final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> confirmationKeysMatrix = GroupMatrix.fromColumns(confirmationKeysColumns);

		return new CombineEncLongCodeSharesInput.Builder()
				.setExponentiatedEncryptedChoiceReturnCodesMatrix(partialChoiceReturnCodesMatrix)
				.setExponentiatedEncryptedConfirmationKeysMatrix(confirmationKeysMatrix)
				.setVerificationCardIds(encryptedNodeLongReturnCodeSharesChunk.getVerificationCardIds())
				.build();
	}

	record ReturnCodesGenerationOutputChunk(List<String> verificationCardIds, List<String> longVoteCastReturnCodesAllowList,
											GenCMTableOutput genCMTableOutput) {
	}

}
