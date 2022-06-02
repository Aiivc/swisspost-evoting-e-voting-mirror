/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.security.SignatureException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;

/**
 * Allows saving, retrieving and finding existing electoral board hashes payloads.
 */
@Service
public class ElectoralBoardHashesPayloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardHashesPayloadService.class);

	private final ElectoralBoardHashesPayloadFileRepository electoralBoardHashesPayloadFileRepository;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmConfig;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally;

	public ElectoralBoardHashesPayloadService(
			final ElectoralBoardHashesPayloadFileRepository electoralBoardHashesPayloadFileRepository,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmConfig,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally) {
		this.electoralBoardHashesPayloadFileRepository = electoralBoardHashesPayloadFileRepository;
		this.signatureKeystoreServiceSdmConfig = signatureKeystoreServiceSdmConfig;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
	}

	/**
	 * Saves an electoral board hashes payload in the corresponding election event folder. Should be done only from the SDM Config.
	 *
	 * @param electionEventId             the election event id of the electoral board hashes payload to save. Must be non-null and a valid UUID.
	 * @param electoralBoardMembersHashes the electoral board hashes to save. Must be non-null.
	 * @throws NullPointerException  if {@code electionEventId} is an invalid UUID or {@code electoralBoardMembersHashes} is null.
	 * @throws IllegalStateException if any hash is empty or could not sign the electoral board hashes payload.
	 */
	public void save(final String electionEventId, final List<byte[]> electoralBoardMembersHashes) {
		validateUUID(electionEventId);
		final ImmutableList<byte[]> immutableHashes = ImmutableList.copyOf(checkNotNull(electoralBoardMembersHashes).stream().map(byte[]::clone).toList());
		immutableHashes.forEach(Preconditions::checkNotNull);
		immutableHashes.forEach(hash -> checkArgument(hash.length > 0));

		final ElectoralBoardHashesPayload electoralBoardHashesPayload = new ElectoralBoardHashesPayload(electionEventId, immutableHashes);

		final byte[] signature;
		try {
			signature = signatureKeystoreServiceSdmConfig.generateSignature(electoralBoardHashesPayload,
					ChannelSecurityContextData.electoralBoardHashes(electionEventId));
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Could not sign electoral board hashes payload. [electionEventId: %s]", electionEventId));
		}

		final CryptoPrimitivesPayloadSignature electoralBoardHashesPayloadSignature = new CryptoPrimitivesPayloadSignature(signature, null);
		electoralBoardHashesPayload.setSignature(electoralBoardHashesPayloadSignature);

		electoralBoardHashesPayloadFileRepository.save(electoralBoardHashesPayload);
		LOGGER.info("Signed and saved electoral board hashes payload. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Checks if the electoral board hashes payload is present for the given election event id.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the electoral board hashes payload is present, {@code false} otherwise.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 */
	public boolean exist(final String electionEventId) {
		validateUUID(electionEventId);

		return electoralBoardHashesPayloadFileRepository.existsById(electionEventId);
	}

	/**
	 * Loads the electoral board hashes for the given {@code electionEventId}. Should be done only from the SDM Tally. The result of this method is
	 * cached.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the electoral board key hashes for this {@code electionEventId}.
	 * @throws FailedValidationException        if {@code electionEventId} is invalid.
	 * @throws InvalidPayloadSignatureException if the signature of the electoral board hashes payload is invalid.
	 * @throws IllegalStateException            if
	 *                                          <ul>
	 *                                              <li> The requested electoral board hashes payload is not present. </li>
	 *                                              <li> The signature verification of the electoral board hashes was not possible. </li>
	 *                                          </ul>
	 */
	@Cacheable("electoralBoardHashesPayloads")
	public ImmutableList<byte[]> load(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectoralBoardHashesPayload electoralBoardHashesPayload = electoralBoardHashesPayloadFileRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Requested electoral board hashes payload is not present. [electionEventId: %s]", electionEventId)));

		LOGGER.info("Loaded electoral board hashes payload. [electionEventId: {}]", electionEventId);

		final boolean signatureValid;
		try {
			signatureValid = signatureKeystoreServiceSdmTally.verifySignature(Alias.SDM_CONFIG, electoralBoardHashesPayload,
					ChannelSecurityContextData.electoralBoardHashes(electionEventId),
					electoralBoardHashesPayload.getSignature().getSignatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the electoral board hashes payload. [electionEventId: %s]", electionEventId));
		}
		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(
					ElectoralBoardHashesPayload.class, String.format("[electionEventId: %s]", electionEventId));
		}

		LOGGER.info("Validated signature of electoral board hashes payload. [electionEventId: {}]", electionEventId);

		return electoralBoardHashesPayload.getElectoralBoardHashes();
	}

}
