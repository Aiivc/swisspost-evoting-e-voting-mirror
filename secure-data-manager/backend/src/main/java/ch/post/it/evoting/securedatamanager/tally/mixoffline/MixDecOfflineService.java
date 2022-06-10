/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.security.SignatureException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.TallyComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;

/**
 * Handles the mixing and decryption step of the offline mixing.
 */
@Service
@ConditionalOnProperty("role.isTally")
public class MixDecOfflineService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecOfflineService.class);

	private final TallyComponentShufflePayloadFileRepository tallyComponentShufflePayloadFileRepository;
	private final MixDecOfflineAlgorithm mixDecOfflineAlgorithm;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally;

	public MixDecOfflineService(final TallyComponentShufflePayloadFileRepository tallyComponentShufflePayloadFileRepository,
			final MixDecOfflineAlgorithm mixDecOfflineAlgorithm,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally) {
		this.tallyComponentShufflePayloadFileRepository = tallyComponentShufflePayloadFileRepository;
		this.mixDecOfflineAlgorithm = mixDecOfflineAlgorithm;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
	}

	/**
	 * Mixes and decrypts the votes in the specified ballot box and saves the {@code TallyComponentShufflePayload} file.
	 *
	 * @param electionEventId                the identifier of the election. Must be non-null and a valid UUID.
	 * @param ballotId                       the identifier of the ballot. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    the identifier of the ballot box. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne the number of write-ins + 1. Must be greater or equal to 1.
	 * @param lastNodePayload                the control component shuffle payload of the last node. Must be non-null.
	 * @return the tally component shuffle payload containing the output of the algorithm MixDecOffline.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 * @throws IllegalArgumentException  if number of write-ins + 1 is strictly smaller than 1.
	 */
	public TallyComponentShufflePayload mixDecrypt(final String electionEventId, final String ballotId, final String ballotBoxId,
			final int numberOfAllowedWriteInsPlusOne, final ControlComponentShufflePayload lastNodePayload, final List<char[]> electoralBoardMembersPasswords) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);
		checkNotNull(lastNodePayload);
		checkArgument(numberOfAllowedWriteInsPlusOne >= 1, "The number of allowed write-ins + 1 must be at least 1.");

		checkNotNull(electoralBoardMembersPasswords);
		electoralBoardMembersPasswords.forEach(Preconditions::checkNotNull);
		final List<char[]> passwords = electoralBoardMembersPasswords.stream().map(char[]::clone).toList();
		checkArgument(passwords.size() >= 2);
		// Wipe the passwords after usage
		electoralBoardMembersPasswords.forEach(pw -> Arrays.fill(pw, '0'));

		LOGGER.info("Mixing and decrypting. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);
		final GqGroup encryptionGroup = lastNodePayload.getEncryptionGroup();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = GroupVector.from(lastNodePayload.getEncryptedVotes());
		final ElGamalMultiRecipientPublicKey remainingElectionPublicKey = lastNodePayload.getRemainingElectionPublicKey();

		final Instant start = Instant.now();

		final MixDecOfflineOutput mixDecOfflineOutput = mixDecOfflineAlgorithm
				.mixDecOffline(electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, ciphertexts, passwords);
		LOGGER.info("Mixing duration was {}. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", Duration.between(start, Instant.now()),
				electionEventId,
				ballotId, ballotBoxId);

		final TallyComponentShufflePayload finalPayload = new TallyComponentShufflePayload(encryptionGroup,
				mixDecOfflineOutput.getVerifiableShuffle(),
				mixDecOfflineOutput.getVerifiablePlaintextDecryption(), remainingElectionPublicKey);
		finalPayload.setSignature(signature(finalPayload, electionEventId, ballotBoxId));

		tallyComponentShufflePayloadFileRepository.savePayload(electionEventId, ballotId, ballotBoxId, finalPayload);
		LOGGER.info("Final payload persisted. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);

		return finalPayload;
	}

	private CryptoPrimitivesPayloadSignature signature(final Hashable payload, final String electionEventId, final String ballotBoxId) {
		final Hashable additionalContextData = ChannelSecurityContextData.tallyComponentShuffle(electionEventId, ballotBoxId);

		try {

			final byte[] signature = signatureKeystoreServiceSdmTally.generateSignature(payload, additionalContextData);

			return new CryptoPrimitivesPayloadSignature(signature, null);

		} catch (final SignatureException se) {
			throw new IllegalStateException(
					String.format("Failed to sign payload [%s, %s]", payload.getClass().getSimpleName(), additionalContextData), se);
		}
	}
}
