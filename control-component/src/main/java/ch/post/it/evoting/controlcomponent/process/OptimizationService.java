/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;

import java.time.Duration;
import java.time.Instant;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.common.collect.Streams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.toolbox.BigIntegerExponentiationOptimizer;

@Service
public class OptimizationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(OptimizationService.class);

	private final int nodeId;
	private final ElGamal elGamal;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;
	private final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer;
	private final BigIntegersOptimizations.BlockWidth electionPublicKeyZeroBlockWidth;
	private final BigIntegersOptimizations.BlockWidth ccrPublicKeyTildeBlockWidth;
	private final BigIntegersOptimizations.BlockWidth electionPublicKeyBarBlockWidth;

	public OptimizationService(
			@Value("${nodeID}")
			final int nodeId,
			final ElGamal elGamal,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms,
			final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer,
			@Value("${control-component.big-integer-exponentiation-optimizer.block-width.indefinite.election-public-key-zero}")
			final BigIntegersOptimizations.BlockWidth electionPublicKeyZeroBlockWidth,
			@Value("${control-component.big-integer-exponentiation-optimizer.block-width.indefinite.ccr-public-key-tilde}")
			final BigIntegersOptimizations.BlockWidth ccrPublicKeyTildeBlockWidth,
			@Value("${control-component.big-integer-exponentiation-optimizer.block-width.indefinite.election-public-key-bar}")
			final BigIntegersOptimizations.BlockWidth electionPublicKeyBarBlockWidth) {
		this.nodeId = nodeId;
		this.elGamal = elGamal;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
		this.bigIntegerExponentiationOptimizer = bigIntegerExponentiationOptimizer;
		this.electionPublicKeyZeroBlockWidth = electionPublicKeyZeroBlockWidth;
		this.ccrPublicKeyTildeBlockWidth = ccrPublicKeyTildeBlockWidth;
		this.electionPublicKeyBarBlockWidth = electionPublicKeyBarBlockWidth;
	}

	/**
	 * Adds indefinite optimizations for the send vote step.
	 * <p>
	 * These optimizations will be added for the first send vote and stay until the end of the election event. If the optimizations already exist then
	 * nothing will be done.
	 *
	 * @param encryptionGroup                      the encryption group. Must be non-null.
	 * @param primesMappingTable                   the primes mapping table. Must be non-null.
	 * @param electionPublicKey                    the election public key. Must be non-null.
	 * @param choiceReturnCodesEncryptionPublicKey the Choice Return Codes encryption public key. Must be non-null.
	 * @throws NullPointerException     if any parameter is {@code null}.
	 * @throws IllegalArgumentException if any parameter is from a different group.
	 */
	public void addSendVoteOptimizations(final GqGroup encryptionGroup, final PrimesMappingTable primesMappingTable,
			final ElGamalMultiRecipientPublicKey electionPublicKey, final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {

		checkNotNull(encryptionGroup);
		checkNotNull(primesMappingTable);
		checkNotNull(electionPublicKey);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);

		// Cross-checks.
		checkArgument(allEqual(Stream.of(encryptionGroup, primesMappingTable.getEncryptionGroup(), electionPublicKey.getGroup(),
				choiceReturnCodesEncryptionPublicKey.getGroup()), Function.identity()), "All parameters must have the same group.");

		final int numberOfSelections = primesMappingTableAlgorithms.getPsi(primesMappingTable);
		final GqElement choiceReturnCodesEncryptionPublicKeyTilde = choiceReturnCodesEncryptionPublicKey.stream()
				.limit(numberOfSelections)
				.reduce(encryptionGroup.getIdentity(), GqElement::multiply);

		LOGGER.debug("Preparing send vote fixed-base optimizations if supported...");

		final Instant startTime = Instant.now();
		bigIntegerExponentiationOptimizer.addOptimization(electionPublicKey.get(0), encryptionGroup, electionPublicKeyZeroBlockWidth);
		bigIntegerExponentiationOptimizer.addOptimization(choiceReturnCodesEncryptionPublicKeyTilde, encryptionGroup, ccrPublicKeyTildeBlockWidth);
		final Instant endTime = Instant.now();

		LOGGER.info("Prepared send vote fixed-base optimizations if supported. [durationInMilliseconds: {}]",
				Duration.between(startTime, endTime).toMillis());
	}

	/**
	 * Adds indefinite optimizations for the mix & decrypt step.
	 * <p>
	 * These optimizations will be added for the first mixed & decrypted ballot box and stay until the end of the election event. If the optimizations
	 * already exist then nothing will be done.
	 *
	 * @param encryptionGroup         the encryption group. Must be non-null.
	 * @param ccmElectionPublicKeys   the CCM election public keys. Must be non-null.
	 * @param electoralBoardPublicKey the electoral board public key. Must be non-null.
	 * @param numberOfWriteInsPlusOne the number of write-ins + 1. Must be greater than 0 and smaller or equal to
	 *                                {@value Constants#MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS}.
	 * @throws NullPointerException     if any parameter is {@code null}.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the number of write-ins + 1 is negative.</li>
	 *                                      <li>the number of write-ins + 1 is strictly greater than the maximum supported number of write-ins + 1.</li>
	 *                                      <li>any parameter is from a different group.</li>
	 *                                      <li>the size of the electoral board public key is not equal to the size of each CCM election public key.</li>
	 *                                      <li>the number of write-ins + 1 is greater than the maximum number of write-ins + 1.</li>
	 *                                  </ul>
	 */
	public void addMixDecryptOptimizations(final GqGroup encryptionGroup,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys,
			final ElGamalMultiRecipientPublicKey electoralBoardPublicKey, final int numberOfWriteInsPlusOne) {

		checkNotNull(encryptionGroup);
		checkNotNull(ccmElectionPublicKeys);
		checkNotNull(electoralBoardPublicKey);
		checkArgument(numberOfWriteInsPlusOne > 0, "The number of write-ins + 1 must be greater than 0.");
		checkArgument(numberOfWriteInsPlusOne <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1.");

		// Cross-checks.
		checkArgument(allEqual(Stream.of(encryptionGroup, ccmElectionPublicKeys.getGroup(), electoralBoardPublicKey.getGroup()), Function.identity()),
				"All parameters must have the same group.");
		checkArgument(ccmElectionPublicKeys.getElementSize() == electoralBoardPublicKey.size(),
				"The size of the electoral board public key must be equal to the size of each CCM election public key.");
		final int maximumNumberOfWriteInsPlusOne = ccmElectionPublicKeys.getElementSize();
		checkArgument(numberOfWriteInsPlusOne <= maximumNumberOfWriteInsPlusOne,
				"The number of write-ins + 1 must be smaller or equal to the maximum number of write-ins + 1.");

		final ElGamalMultiRecipientPublicKey electionPublicKeyBar = elGamal.combinePublicKeys(
				Streams.concat(ccmElectionPublicKeys.subList(nodeId - 1, ccmElectionPublicKeys.size()).stream(), Stream.of(electoralBoardPublicKey))
						.collect(GroupVector.toGroupVector()));

		LOGGER.debug("Preparing mix & decrypt fixed-base optimizations if supported...");

		final Instant startTime = Instant.now();
		electionPublicKeyBar.stream()
				.limit(numberOfWriteInsPlusOne)
				.forEach(element -> bigIntegerExponentiationOptimizer.addOptimization(element, encryptionGroup, electionPublicKeyBarBlockWidth));
		final Instant endTime = Instant.now();

		LOGGER.info("Prepared mix & decrypt fixed-base optimizations if supported. [durationInMilliseconds: {}]",
				Duration.between(startTime, endTime).toMillis());
	}
}
