/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.cryptoprimitives.domain.election.ElectionEventContext;
import ch.post.it.evoting.cryptoprimitives.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.cryptoprimitives.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;
import ch.post.it.evoting.evotinglibraries.domain.ChannelSecurityContextData;
import ch.post.it.evoting.securedatamanager.ElectoralBoardHashesPayloadService;
import ch.post.it.evoting.securedatamanager.services.application.service.ElectionEventService;

@Service
@ConditionalOnProperty("role.isSetup")
public class ElectoralBoardPersistenceService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardPersistenceService.class);

	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final SetupComponentPublicKeysPayloadService setupComponentPublicKeysPayloadService;
	private final ElectionEventService electionEventService;
	private final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig;
	private final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService;

	public ElectoralBoardPersistenceService(
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final SetupComponentPublicKeysPayloadService setupComponentPublicKeysPayloadService,
			final ElectionEventService electionEventService,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig,
			final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService) {
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.setupComponentPublicKeysPayloadService = setupComponentPublicKeysPayloadService;
		this.electionEventService = electionEventService;
		this.signatureKeystoreServiceSdmConfig = signatureKeystoreServiceSdmConfig;
		this.electoralBoardHashesPayloadService = electoralBoardHashesPayloadService;
	}

	/**
	 * Persists the given inputs in the electoral board and election event context json files.
	 *
	 * @param electionEventId                      the election event id. Must be non-null and a valid UUID.
	 * @param controlComponentPublicKeys           the control component public keys. Must be non-null.
	 * @param choiceReturnCodesEncryptionPublicKey the choice return codes encryption public key. Must be non-null.
	 * @param electionPublicKey                    the election public key. Must be non-null.
	 * @param electoralBoardPublicKey              the electoral board public key. Must be non-null.
	 * @param electoralBoardSchnorrProofs          the electoral board schnorr proofs. Must be non-null.
	 * @param electoralBoardMembersHashes          the hashes of the electoral board members' passwords. Must be non-null.
	 * @throws FailedValidationException if the election event id is invalid.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws IllegalStateException     if any hash is empty.
	 */
	public void persist(final String electionEventId, final List<ControlComponentPublicKeys> controlComponentPublicKeys,
			final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey, final ElGamalMultiRecipientPublicKey electionPublicKey,
			final ElGamalMultiRecipientPublicKey electoralBoardPublicKey, final GroupVector<SchnorrProof, ZqGroup> electoralBoardSchnorrProofs,
			final List<byte[]> electoralBoardMembersHashes, final List<VerificationCardSetContext> verificationCardSetContexts) {

		validateUUID(electionEventId);
		checkNotNull(controlComponentPublicKeys);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
		checkNotNull(electionPublicKey);
		checkNotNull(electoralBoardPublicKey);
		checkNotNull(electoralBoardSchnorrProofs);
		final List<byte[]> immutableHashes = List.copyOf(checkNotNull(electoralBoardMembersHashes).stream().map(byte[]::clone).toList());
		immutableHashes.forEach(Preconditions::checkNotNull);
		immutableHashes.forEach(hash -> checkArgument(hash.length > 0));

		final ElectoralBoardHashesPayload electoralBoardHashesPayload = createElectoralBoardHashesPayload(electionEventId, immutableHashes);
		electoralBoardHashesPayloadService.save(electoralBoardHashesPayload);

		LOGGER.info("Electoral board hashes payload successfully persisted. [electionEventId: {}]", electionEventId);

		final LocalDateTime startTime = electionEventService.getDateFrom(electionEventId);
		final LocalDateTime finishTime = electionEventService.getDateTo(electionEventId);

		final ElectionEventContext electionEventContext = new ElectionEventContext(electionEventId, verificationCardSetContexts, startTime,
				finishTime);
		final ElectionEventContextPayload electionEventContextPayload = createElectionEventContextPayload(electionPublicKey.getGroup(),
				electionEventContext);
		electionEventContextPayloadService.save(electionEventContextPayload);

		final SetupComponentPublicKeys setupComponentPublicKeys = new SetupComponentPublicKeys(controlComponentPublicKeys, electoralBoardPublicKey,
				electoralBoardSchnorrProofs, electionPublicKey, choiceReturnCodesEncryptionPublicKey);
		final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload = createSetupComponentPublicKeysPayload(electionPublicKey.getGroup(),
				electionEventId, setupComponentPublicKeys);
		setupComponentPublicKeysPayloadService.save(setupComponentPublicKeysPayload);

		LOGGER.info("Election event context payload successfully persisted. [electionEventId: {}]", electionEventId);
	}

	private ElectoralBoardHashesPayload createElectoralBoardHashesPayload(final String electionEventId, final List<byte[]> immutableHashes) {
		final ElectoralBoardHashesPayload electoralBoardHashesPayload = new ElectoralBoardHashesPayload(electionEventId, immutableHashes);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentElectoralBoardHashes(electionEventId);

		final CryptoPrimitivesSignature electoralBoardHashesPayloadSignature = getPayloadSignature(electoralBoardHashesPayload,
				additionalContextData);
		electoralBoardHashesPayload.setSignature(electoralBoardHashesPayloadSignature);
		return electoralBoardHashesPayload;
	}

	private ElectionEventContextPayload createElectionEventContextPayload(final GqGroup group, final ElectionEventContext electionEventContext) {
		final String electionEventId = electionEventContext.electionEventId();
		final ElectionEventContextPayload electionEventContextPayload = new ElectionEventContextPayload(group, electionEventContext);

		final Hashable additionalContextData = ChannelSecurityContextData.electionEventContext(electionEventId);

		final CryptoPrimitivesSignature electionEventContextPayloadSignature = getPayloadSignature(electionEventContextPayload,
				additionalContextData);
		electionEventContextPayload.setSignature(electionEventContextPayloadSignature);

		return electionEventContextPayload;
	}

	private SetupComponentPublicKeysPayload createSetupComponentPublicKeysPayload(final GqGroup group, final String electionEventId,
			final SetupComponentPublicKeys setupComponentPublicKeys) {
		final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload = new SetupComponentPublicKeysPayload(group, electionEventId,
				setupComponentPublicKeys);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentPublicKeys(electionEventId);

		final CryptoPrimitivesSignature electionEventContextPayloadSignature = getPayloadSignature(setupComponentPublicKeysPayload,
				additionalContextData);
		setupComponentPublicKeysPayload.setSignature(electionEventContextPayloadSignature);

		return setupComponentPublicKeysPayload;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final SignedPayload payload, final Hashable additionalContextData) {
		try {
			final byte[] signature = signatureKeystoreServiceSdmConfig.generateSignature(payload, additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Failed to generate payload signature. [%s, %s]", payload.getClass().getName(), additionalContextData));
		}

	}

}
