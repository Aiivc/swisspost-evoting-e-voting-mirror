/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.securedatamanager.commons.Argon2idConstants.HASH_LENGTH;
import static ch.post.it.evoting.securedatamanager.commons.Argon2idConstants.ITERATIONS;
import static ch.post.it.evoting.securedatamanager.commons.Argon2idConstants.MEMORY;
import static ch.post.it.evoting.securedatamanager.commons.Argon2idConstants.PARALLELISM;
import static ch.post.it.evoting.securedatamanager.commons.Argon2idConstants.SALT_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;
import ch.post.it.evoting.securedatamanager.ElectoralBoardHashesPayloadService;

@Service
@ConditionalOnProperty("role.isTally")
public class ElectoralBoardTallyService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardTallyService.class);

	private final Argon2PasswordEncoder argon2PasswordEncoder;
	private final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally;

	public ElectoralBoardTallyService(final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally) {
		this.argon2PasswordEncoder = new Argon2PasswordEncoder(SALT_LENGTH, HASH_LENGTH, PARALLELISM, MEMORY, ITERATIONS);
		this.electoralBoardHashesPayloadService = electoralBoardHashesPayloadService;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
	}

	/**
	 * Verifies the given electoral board member's password.
	 *
	 * @param electionEventId              the identifier of the election. Must be non-null and a valid UUID.
	 * @param electoralBoardMemberIdx      the index of the electoral board member. Must be positive and strictly smaller than the number of stored
	 *                                     EBHashes.
	 * @param electoralBoardMemberPassword the password of the electoral board member. Must be non-null and a valid EBPassword.
	 * @return true if the given password matches the stored hash of the electoral board member, false otherwise.
	 * @throws NullPointerException             if any input is null.
	 * @throws FailedValidationException        if {@code electionEventId} is not a valid UUID.
	 * @throws IllegalArgumentException         if the {@code electoralBoardMemberIdx} is negative or greater than the number of stored EBHashes.
	 * @throws InvalidPayloadSignatureException if the signature of the electoral board hashes payload is invalid.
	 * @throws IllegalStateException            if the signature verification of the electoral board hashes was not possible.
	 */
	public boolean verifyElectoralBoardMemberPassword(final String electionEventId, final int electoralBoardMemberIdx,
			final char[] electoralBoardMemberPassword) {
		validateUUID(electionEventId);
		checkArgument(electoralBoardMemberIdx >= 0);
		checkNotNull(electoralBoardMemberPassword);

		final ElectoralBoardHashesPayload electoralBoardHashesPayload = electoralBoardHashesPayloadService.load(electionEventId);

		final CryptoPrimitivesPayloadSignature signature = electoralBoardHashesPayload.getSignature();

		checkState(signature != null, "The signature of the electoral board hashes payload is null. [electionEventId: %s]",
				electionEventId);

		final boolean signatureValid;
		try {
			signatureValid = signatureKeystoreServiceSdmTally.verifySignature(Alias.SDM_CONFIG, electoralBoardHashesPayload,
					ChannelSecurityContextData.electoralBoardHashes(electionEventId),
					signature.signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the electoral board hashes payload. [electionEventId: %s]", electionEventId));
		}
		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(
					ElectoralBoardHashesPayload.class, String.format("[electionEventId: %s]", electionEventId));
		}

		final ImmutableList<byte[]> electoralBoardMembersHashes = electoralBoardHashesPayload.getElectoralBoardHashes();
		LOGGER.info("Validated signature of electoral board hashes payload. [electionEventId: {}]", electionEventId);

		checkArgument(electoralBoardMemberIdx < electoralBoardMembersHashes.size());

		final String electoralBoardMemberHash = new String(electoralBoardMembersHashes.get(electoralBoardMemberIdx), StandardCharsets.UTF_8);

		return argon2PasswordEncoder.matches(CharBuffer.wrap(electoralBoardMemberPassword), electoralBoardMemberHash);
	}
}
