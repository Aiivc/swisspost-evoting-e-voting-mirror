/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.process.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.process.ElectionEventService;
import ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.MixDecOnlineOutput;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;

import tools.jackson.databind.json.JsonMapper;

@Service
public class MixDecryptResultService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptResultService.class);

	private final JsonMapper jsonMapper;
	private final ElectionEventService electionEventService;
	private final MixDecryptResultRepository mixDecryptResultRepository;

	public MixDecryptResultService(
			final JsonMapper jsonMapper,
			final ElectionEventService electionEventService,
			final MixDecryptResultRepository mixDecryptResultRepository) {
		this.jsonMapper = jsonMapper;
		this.electionEventService = electionEventService;
		this.mixDecryptResultRepository = mixDecryptResultRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void save(final String electionEventId, final String ballotBoxId, final MixDecOnlineOutput mixDecOnlineOutput) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(mixDecOnlineOutput);

		final ImmutableByteArray serializedVerifiableShuffle = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(mixDecOnlineOutput.verifiableShuffle()));
		final ImmutableByteArray serializedVerifiableDecryptions = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(mixDecOnlineOutput.verifiableDecryptions()));

		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventId);

		final MixDecryptResultEntity mixDecryptResultEntity = new MixDecryptResultEntity(ballotBoxId, electionEventEntity,
				serializedVerifiableShuffle, serializedVerifiableDecryptions);

		mixDecryptResultRepository.save(mixDecryptResultEntity);

		LOGGER.debug("Mix/decrypt result entity saved. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);
	}

	public VerifiableShuffle getVerifiableShuffle(final String electionEventId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		final MixDecryptResultEntity mixDecryptResultEntity = getMixDecryptResultEntity(electionEventId, ballotBoxId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return jsonMapper.readerFor(VerifiableShuffle.class)
				.withAttribute("group", encryptionGroup)
				.readValue(mixDecryptResultEntity.getVerifiableShuffle().elements());
	}

	public VerifiableDecryptions getVerifiableDecryptions(final String electionEventId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		final MixDecryptResultEntity mixDecryptResultEntity = getMixDecryptResultEntity(electionEventId, ballotBoxId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return jsonMapper.readerFor(VerifiableDecryptions.class)
				.withAttribute("group", encryptionGroup)
				.readValue(mixDecryptResultEntity.getVerifiableDecryptions().elements());
	}

	private MixDecryptResultEntity getMixDecryptResultEntity(final String electionEventId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		final MixDecryptResultEntity mixDecryptResultEntity = mixDecryptResultRepository.findByElectionEventIdAndBallotBoxId(
						electionEventId, ballotBoxId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Mix net initial ciphertexts entity not found. [electionEventId: %s, ballotBoxId: %s]", electionEventId,
								ballotBoxId)));

		LOGGER.debug("Mix/decrypt result entity retrieved. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		return mixDecryptResultEntity;
	}

}
