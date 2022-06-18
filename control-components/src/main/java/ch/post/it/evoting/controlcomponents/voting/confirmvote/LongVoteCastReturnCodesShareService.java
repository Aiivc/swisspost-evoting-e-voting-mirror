/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.controlcomponents.CcrjReturnCodesKeysService;
import ch.post.it.evoting.controlcomponents.ElectionContextEntity;
import ch.post.it.evoting.controlcomponents.ElectionContextService;
import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.VerificationCardEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardService;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxEntity;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;

@Service
public class LongVoteCastReturnCodesShareService {
	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareService.class);

	private static final String GROUP = "group";

	private final CreateLVCCShareAlgorithm createLVCCShareAlgorithm;
	private final CcrjReturnCodesKeysService ccrjReturnCodesKeysService;
	private final LongVoteCastReturnCodesShareRepository longVoteCastReturnCodesShareRepository;
	private final VerificationCardService verificationCardService;
	private final ElectionEventService electionEventService;
	private final ObjectMapper objectMapper;
	private final BallotBoxService ballotBoxService;
	private final ElectionContextService electionContextService;

	@Value("${nodeID}")
	private int nodeId;

	public LongVoteCastReturnCodesShareService(
			final CreateLVCCShareAlgorithm createLVCCShareAlgorithm,
			final CcrjReturnCodesKeysService ccrjReturnCodesKeysService,
			final LongVoteCastReturnCodesShareRepository longVoteCastReturnCodesShareRepository,
			final VerificationCardService verificationCardService,
			final ElectionEventService electionEventService,
			final ObjectMapper objectMapper,
			final BallotBoxService ballotBoxService,
			final ElectionContextService electionContextService) {
		this.createLVCCShareAlgorithm = createLVCCShareAlgorithm;
		this.ccrjReturnCodesKeysService = ccrjReturnCodesKeysService;
		this.longVoteCastReturnCodesShareRepository = longVoteCastReturnCodesShareRepository;
		this.verificationCardService = verificationCardService;
		this.electionEventService = electionEventService;
		this.objectMapper = objectMapper;
		this.ballotBoxService = ballotBoxService;
		this.electionContextService = electionContextService;
	}

	LongVoteCastReturnCodesShare computeLVCCShare(final ConfirmationKey confirmationKey) {

		checkNotNull(confirmationKey);

		final ContextIds contextIds = confirmationKey.contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		validateConfirmationIsAllowed(electionEventId, verificationCardId, LocalDateTime::now);

		final ZqElement secretKey = ccrjReturnCodesKeysService.getCcrjReturnCodesKeys(electionEventId).ccrjReturnCodesGenerationSecretKey();

		// Long Vote Cast Return Code share computation.
		final ReturnCodesNodeContext context = new ReturnCodesNodeContext(nodeId, electionEventId, verificationCardSetId, confirmationKey.element()
				.getGroup());
		final CreateLVCCShareAlgorithmOutput createLVCCShareAlgorithmOutput = createLVCCShareAlgorithm.createLVCCShare(confirmationKey.element(),
				secretKey, verificationCardId, context);

		return new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId, verificationCardId, nodeId,
				createLVCCShareAlgorithmOutput.getLongVoteCastReturnCodeShare(),
				createLVCCShareAlgorithmOutput.getVoterVoteCastReturnCodeGenerationPublicKey(),
				createLVCCShareAlgorithmOutput.getExponentiationProof());
	}

	@Transactional
	public void saveLVCCShare(ConfirmationKey confirmationKey, CreateLVCCShareAlgorithmOutput createLVCCShareAlgorithmOutput) {
		checkNotNull(confirmationKey);
		checkNotNull(createLVCCShareAlgorithmOutput);

		final ContextIds contextIds = confirmationKey.contextIds();
		final VerificationCardEntity verificationCardEntity = verificationCardService.getVerificationCardEntity(contextIds.verificationCardId());

		final byte[] longVoteCastReturnCodeShareSerialised;
		final byte[] voterVoteCastReturnCodeGenerationPublicKeySerialised;
		final byte[] exponentiationProofSerialised;
		try {
			longVoteCastReturnCodeShareSerialised = objectMapper.writeValueAsBytes(createLVCCShareAlgorithmOutput.getLongVoteCastReturnCodeShare());
			voterVoteCastReturnCodeGenerationPublicKeySerialised = objectMapper.writeValueAsBytes(
					createLVCCShareAlgorithmOutput.getVoterVoteCastReturnCodeGenerationPublicKey());
			exponentiationProofSerialised = objectMapper.writeValueAsBytes(createLVCCShareAlgorithmOutput.getExponentiationProof());
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize long Vote Cast Return Code Share.", e);
		}

		final BigInteger confirmationKeySerialised = confirmationKey.element().getValue();

		final LongVoteCastReturnCodesShareEntity longVoteCastReturnCodesShareEntity = new LongVoteCastReturnCodesShareEntity(verificationCardEntity,
				longVoteCastReturnCodeShareSerialised, voterVoteCastReturnCodeGenerationPublicKeySerialised, exponentiationProofSerialised,
				confirmationKeySerialised.toString());
		longVoteCastReturnCodesShareRepository.save(longVoteCastReturnCodesShareEntity);
		LOGGER.info("Saved the Long Vote Cast Return Codes Share. [contextIds: {}]", contextIds);
	}

	@Transactional
	public LongVoteCastReturnCodesShare load(final ConfirmationKey confirmationKey, final int nodeId) {
		checkNotNull(confirmationKey);
		checkArgument(NODE_IDS.contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);

		final ContextIds contextIds = confirmationKey.contextIds();
		final String electionEventId = confirmationKey.contextIds().electionEventId();
		final String verificationCardId = confirmationKey.contextIds().verificationCardId();
		final String verificationCardSetId = confirmationKey.contextIds().verificationCardSetId();

		final LongVoteCastReturnCodesShareEntity longVoteCastReturnCodesShareEntity =
				longVoteCastReturnCodesShareRepository.findByVerificationCardIdAndConfirmationKey(verificationCardId, confirmationKey.element()
								.getValue().toString())
						.orElseThrow(() -> new IllegalStateException(
								String.format("Long Vote Cast Return Codes Share not found. [verificationCardId: %s]", verificationCardId)));

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		final GqElement longVoteCastReturnCodeShare = deserializeLongVoteCastReturnCodeShare(
				longVoteCastReturnCodesShareEntity.getLongVoteCastReturnCodeShare(), contextIds, encryptionGroup);

		final GqElement voterVoteCastReturnCodeGenerationPublicKey = deserializeVoterCastReturnCodeGenerationPublicKey(
				longVoteCastReturnCodesShareEntity.getVoterVoteCastReturnCodeGenerationPublicKey(), contextIds, encryptionGroup);

		final ExponentiationProof exponentiationProof = deserializeExponentiationProof(longVoteCastReturnCodesShareEntity.getExponentiationProof(),
				contextIds, encryptionGroup);

		return new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId, verificationCardId, nodeId, longVoteCastReturnCodeShare,
				voterVoteCastReturnCodeGenerationPublicKey, exponentiationProof);
	}

	private GqElement deserializeLongVoteCastReturnCodeShare(final byte[] longVoteCastReturnCodeShareBytes, final ContextIds contextIds,
			final GqGroup encryptionGroup) {
		GqElement longVoteCastReturnCodeShare;
		try {
			longVoteCastReturnCodeShare = objectMapper.reader().withAttribute(GROUP, encryptionGroup)
					.readValue(longVoteCastReturnCodeShareBytes, GqElement.class);
		} catch (IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize long vote cast return code share. [contextIds: %s]", contextIds), e);
		}
		return longVoteCastReturnCodeShare;
	}

	private GqElement deserializeVoterCastReturnCodeGenerationPublicKey(final byte[] voterVoteCastReturnCodeGenerationPublicKeyBytes,
			final ContextIds contextIds, final GqGroup encryptionGroup) {
		GqElement voterVoteCastReturnCodeGenerationPublicKey;
		try {
			voterVoteCastReturnCodeGenerationPublicKey = objectMapper.reader().withAttribute(GROUP, encryptionGroup)
					.readValue(voterVoteCastReturnCodeGenerationPublicKeyBytes, GqElement.class);
		} catch (IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize voter vote cast return code generation public key. [contextIds: %s]", contextIds), e);
		}
		return voterVoteCastReturnCodeGenerationPublicKey;
	}

	private ExponentiationProof deserializeExponentiationProof(final byte[] exponentiationProofBytes, final ContextIds contextIds,
			final GqGroup encryptionGroup) {
		ExponentiationProof exponentiationProof;
		try {
			exponentiationProof = objectMapper.reader().withAttribute(GROUP, encryptionGroup)
					.readValue(exponentiationProofBytes, ExponentiationProof.class);
		} catch (IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize exponentiation proof. [contextIds: %s]", contextIds), e);
		}
		return exponentiationProof;
	}

	@VisibleForTesting
	void validateConfirmationIsAllowed(final String electionEventId, final String verificationCardId, final Supplier<LocalDateTime> now) {
		final ElectionContextEntity electionContextEntity = electionContextService.getElectionContextEntity(electionEventId);
		final BallotBoxEntity ballotBox = ballotBoxService.getBallotBox(
				verificationCardService.getVerificationCardEntity(verificationCardId).getVerificationCardSetEntity());

		final LocalDateTime electionStartTime = electionContextEntity.getStartTime();
		final LocalDateTime electionEndTime = electionContextEntity.getFinishTime();
		final LocalDateTime currentTime = now.get();

		final boolean afterStartTime = currentTime.isAfter(electionStartTime) || currentTime.isEqual(electionStartTime);
		final boolean beforeEndTime = currentTime.isBefore(electionEndTime.plusSeconds(ballotBox.getGracePeriod())) || currentTime
				.isEqual(electionEndTime.plusSeconds(ballotBox.getGracePeriod()));

		checkState(afterStartTime && beforeEndTime,
				"Impossible to confirm vote before or after the dedicated time. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s, "
						+ "startTime: %s, finishTime: %s, gracePeriod: %s]",
				electionEventId, ballotBox.getBallotBoxId(), verificationCardId, electionStartTime, electionEndTime, ballotBox.getGracePeriod());
		checkState(!ballotBox.isMixed(),
				"Impossible to confirm vote in an already mixed ballot box. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s]",
				electionEventId, ballotBox.getBallotBoxId(), verificationCardId);
	}
}
