/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectoralBoardKeyPairPayload;

/**
 * Allows saving, retrieving and finding existing electoral board key pair payloads.
 */
@Service
public class ElectoralBoardKeyPairPayloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardKeyPairPayloadService.class);

	private final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmConfig;
	private final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally;

	public ElectoralBoardKeyPairPayloadService(
			final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmConfig,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTally) {
		this.electoralBoardKeyPairPayloadFileRepository = electoralBoardKeyPairPayloadFileRepository;
		this.signatureKeystoreServiceSdmConfig = signatureKeystoreServiceSdmConfig;
		this.signatureKeystoreServiceSdmTally = signatureKeystoreServiceSdmTally;
	}

	/**
	 * Saves an electoral board key pair payload in the corresponding election event folder. Should be done only from the SDM Config.
	 *
	 * @param electionEventId       the election event id of the electoral board key pair payload to save. Must be non-null and a valid UUID.
	 * @param electoralBoardKeyPair the electoral board key pair to save.  Must be non-null.
	 * @throws NullPointerException if {@code electionEventId} is an invalid UUID or {@code electoralBoardKeyPair} is null.
	 * @throws IllegalStateException if could not sign the electoral board key pair payload.
	 */
	public void save(final String electionEventId, final ElGamalMultiRecipientKeyPair electoralBoardKeyPair) {
		validateUUID(electionEventId);
		checkNotNull(electoralBoardKeyPair);

		final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload = new ElectoralBoardKeyPairPayload(electoralBoardKeyPair.getGroup(),
				electionEventId, electoralBoardKeyPair);

		final byte[] signature;
		try {
			signature = signatureKeystoreServiceSdmConfig.generateSignature(electoralBoardKeyPairPayload,
					ChannelSecurityContextData.ebKeypair(electionEventId));
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Could not sign electoral board key pair payload. [electionEventId: %s]", electionEventId));
		}

		final CryptoPrimitivesPayloadSignature electoralBoardKeyPairPayloadSignature = new CryptoPrimitivesPayloadSignature(signature, null);
		electoralBoardKeyPairPayload.setSignature(electoralBoardKeyPairPayloadSignature);

		electoralBoardKeyPairPayloadFileRepository.save(electoralBoardKeyPairPayload);
		LOGGER.info("Signed and saved electoral board key pair payload. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Checks if the electoral board key pair payload is present for the given election event id.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the electoral board key pair payload is present, {@code false} otherwise.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 */
	public boolean exist(final String electionEventId) {
		validateUUID(electionEventId);

		return electoralBoardKeyPairPayloadFileRepository.existsById(electionEventId);
	}

	/**
	 * Loads the electoral board key pair for the given {@code electionEventId}. Should be done only from the SDM Tally. The result of this method is
	 * cached.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the electoral board key pair for this {@code electionEventId}.
	 * @throws FailedValidationException        if {@code electionEventId} is invalid.
	 * @throws InvalidPayloadSignatureException if the signature of the electoral board key pair payload is invalid.
	 * @throws IllegalStateException            if
	 *                                          <ul>
	 *                                              <li> The requested electoral board key pair payload is not present. </li>
	 *                                              <li> The signature verification of the electoral board key pair was not possible. </li>
	 *                                          </ul>
	 */
	@Cacheable("electoralBoardKeyPairPayloads")
	public ElGamalMultiRecipientKeyPair load(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload = electoralBoardKeyPairPayloadFileRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Requested electoral board key pair payload is not present. [electionEventId: %s]", electionEventId)));

		LOGGER.info("Loaded electoral board key pair payload. [electionEventId: {}]", electionEventId);

		final boolean signatureValid;
		try {
			signatureValid = signatureKeystoreServiceSdmTally.verifySignature(Alias.SDM_TALLY, electoralBoardKeyPairPayload,
					ChannelSecurityContextData.ebKeypair(electionEventId), electoralBoardKeyPairPayload.getSignature().getSignatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the electoral board key pair payload. [electionEventId: %s]", electionEventId));
		}
		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(ElectoralBoardKeyPairPayload.class, String.format("[electionEventId: %s]", electionEventId));
		}

		LOGGER.info("Validated signature of electoral board key pair payload. [electionEventId: {}]", electionEventId);

		return electoralBoardKeyPairPayload.getElectoralBoardKeyPair();
	}

}
