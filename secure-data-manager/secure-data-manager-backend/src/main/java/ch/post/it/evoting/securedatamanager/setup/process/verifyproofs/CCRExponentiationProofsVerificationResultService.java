/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService.ControlComponentCodeSharesPayloadsChunk;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;

/**
 * Service for persisting and verifying CCR exponentiation proofs verification results.
 * <p>
 * On save, the verification result is hashed together with the control component code shares payloads and stored in the database.
 * <p>
 * On verify, all stored results for an election event are loaded, the control component code shares payloads are reloaded from disk (which
 * re-verifies the control component signatures), the hash is recomputed and compared to the stored hash, and the result is confirmed to be
 * {@code true}.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class CCRExponentiationProofsVerificationResultService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CCRExponentiationProofsVerificationResultService.class);

	private final Hash hash;
	private final Base64 base64;
	private final ControlComponentCodeSharesPayloadService controlComponentCodeSharesPayloadService;
	private final CCRExponentiationProofsVerificationResultRepository repository;
	private final VerificationCardSetService verificationCardSetService;

	public CCRExponentiationProofsVerificationResultService(
			final Hash hash,
			final Base64 base64,
			final ControlComponentCodeSharesPayloadService controlComponentCodeSharesPayloadService,
			final CCRExponentiationProofsVerificationResultRepository repository,
			final VerificationCardSetService verificationCardSetService) {
		this.hash = hash;
		this.base64 = base64;
		this.controlComponentCodeSharesPayloadService = controlComponentCodeSharesPayloadService;
		this.repository = repository;
		this.verificationCardSetService = verificationCardSetService;
	}

	/**
	 * Persists the verification result with a hash computed over the result and the control component code shares payloads.
	 *
	 * @param result                              the verification result.
	 * @param controlComponentCodeSharesPayloads the control component code shares payloads for the chunk. Must be non-null.
	 * @param electionEventId                     the election event id.
	 * @param verificationCardSetId               the verification card set id.
	 * @param chunkId                             the chunk id.
	 */
	public void saveResult(final boolean result, final ImmutableList<ControlComponentCodeSharesPayload> controlComponentCodeSharesPayloads,
			final String electionEventId, final String verificationCardSetId, final int chunkId) {
		checkNotNull(controlComponentCodeSharesPayloads);
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);

		final CCRExponentiationProofsVerificationResultPayload payload =
				new CCRExponentiationProofsVerificationResultPayload(result, controlComponentCodeSharesPayloads);

		// Compute a hash over the result and payloads so that tampering with the
		// stored boolean in the database requires recalculating the hash.
		final ImmutableByteArray payloadHash = hash.recursiveHash(payload);

		// Persist the entity.
		final CCRExponentiationProofsVerificationResultEntity entity = new CCRExponentiationProofsVerificationResultEntity(
				electionEventId,
				verificationCardSetId,
				chunkId,
				result,
				base64.base64Encode(payloadHash));

		repository.save(entity);

		LOGGER.info(
				"Persisted CCR exponentiation proofs verification result. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}, result: {}]",
				electionEventId, verificationCardSetId, chunkId, result);
	}

	/**
	 * Verifies all stored CCR exponentiation proofs verification results for the given election event.
	 * <p>
	 * The verification is not a protocol-level cryptographic verification (the zero-knowledge proofs are not re-verified) but rather a
	 * software-level integrity check to prevent tampering with the internal workflow state.
	 * For each stored result:
	 * <ol>
	 *     <li>The control component code shares payloads are reloaded from disk, which re-verifies the control component signatures.</li>
	 *     <li>The hash is recomputed from the stored result and the reloaded payloads, and compared to the stored hash.</li>
	 *     <li>The result is confirmed to be {@code true}.</li>
	 * </ol>
	 * <p>
	 * The stored results are verified in parallel and the verification fails fast. When more than one stored result is invalid, which
	 * one is reported is unspecified, because it depends on the order in which the results happen to be verified.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws IllegalStateException if
	 *                               <ul>
	 *                                   <li>no results are found, or their number does not match the expected chunk count,</li>
	 *                                   <li>a stored result references a verification card set for which no control component code
	 *                                   shares payloads can be found,</li>
	 *                                   <li>a recomputed hash does not match its stored hash,</li>
	 *                                   <li>a stored result is {@code false}.</li>
	 *                               </ul>
	 */
	public void verifyAllResults(final String electionEventId) {
		validateUUID(electionEventId);

		final List<CCRExponentiationProofsVerificationResultEntity> entities = repository.findByElectionEventId(electionEventId);

		final ImmutableMap<String, ImmutableList<Path>> chunkPathsByVerificationCardSetId = verificationCardSetService
				.getVerificationCardSetIds(electionEventId).stream()
				.collect(ImmutableMap.toImmutableMap(verificationCardSetId -> verificationCardSetId,
						verificationCardSetId -> controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId,
								verificationCardSetId)));

		final int expectedChunkCount = chunkPathsByVerificationCardSetId.values().stream()
				.mapToInt(ImmutableList::size)
				.sum();
		checkState(entities.size() == expectedChunkCount,
				"Incomplete verification results. [expected: %s, actual: %s, electionEventId: %s]",
				expectedChunkCount, entities.size(), electionEventId);

		LOGGER.debug("Verifying CCR exponentiation proofs verification results... [electionEventId: {}, size: {}]",
				electionEventId, entities.size());

		entities.stream()
				.parallel()
				.forEach(entity -> verifyEntity(entity, chunkPathsByVerificationCardSetId.get(entity.getVerificationCardSetId())));

		LOGGER.info("All CCR exponentiation proofs verification results successfully verified. [electionEventId: {}, size: {}]", electionEventId,
				entities.size());
	}

	private void verifyEntity(final CCRExponentiationProofsVerificationResultEntity entity,
			final ImmutableList<Path> chunkPaths) {
		final String electionEventId = entity.getElectionEventId();
		final String verificationCardSetId = entity.getVerificationCardSetId();
		final int chunkId = entity.getChunkId();

		checkState(chunkPaths != null,
				"No control component code shares payloads found. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
				electionEventId, verificationCardSetId, chunkId);

		// Reload the control component code shares payloads from disk (CC signatures are verified on load).
		final ImmutableList<ControlComponentCodeSharesPayload> payloads = loadPayloadsForChunk(chunkPaths, chunkId);

		// Recompute the hash from the stored result and the reloaded payloads.
		final CCRExponentiationProofsVerificationResultPayload payload =
				new CCRExponentiationProofsVerificationResultPayload(entity.isResult(), payloads);
		final ImmutableByteArray recomputedHash = hash.recursiveHash(payload);
		final ImmutableByteArray storedHash = base64.base64Decode(entity.getHash());

		checkState(recomputedHash.equals(storedHash),
				"The recomputed hash does not match the stored hash. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
				electionEventId, verificationCardSetId, chunkId);

		// Confirm the result is true.
		checkState(entity.isResult(),
				"The CCR exponentiation proofs verification result is false. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
				electionEventId, verificationCardSetId, chunkId);

		LOGGER.debug("CCR exponentiation proofs verification result verified. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
				electionEventId, verificationCardSetId, chunkId);
	}

	private ImmutableList<ControlComponentCodeSharesPayload> loadPayloadsForChunk(final ImmutableList<Path> chunkPaths, final int chunkId) {
		final Path chunkPath = chunkPaths.stream()
				.filter(path -> controlComponentCodeSharesPayloadService.getChunkId(path) == chunkId)
				.collect(MoreCollectors.onlyElement());

		final ControlComponentCodeSharesPayloadsChunk chunk = controlComponentCodeSharesPayloadService.load(chunkPath);
		return chunk.payloads();
	}

}
