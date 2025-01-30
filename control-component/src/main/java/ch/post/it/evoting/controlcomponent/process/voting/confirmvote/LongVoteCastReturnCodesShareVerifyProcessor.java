/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.ControlComponentPayloadListValidation.validate;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponent.domain.ElectionEventState;
import ch.post.it.evoting.controlcomponent.protocol.voting.confirmvote.VerifyLVCCHashService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventStateService;
import ch.post.it.evoting.controlcomponent.service.HashedLVCCSharesService;
import ch.post.it.evoting.controlcomponent.service.IdentifierValidationService;
import ch.post.it.evoting.controlcomponent.service.VerificationCardStateService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCRequestPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodeShare;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

@Service
public class LongVoteCastReturnCodesShareVerifyProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareVerifyProcessor.class);

	private final ObjectMapper objectMapper;
	private final ElectionEventService electionEventService;
	private final VerifyLVCCHashService verifyLVCCHashService;
	private final HashedLVCCSharesService hashedLVCCSharesService;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ElectionEventStateService electionEventStateService;
	private final IdentifierValidationService identifierValidationService;
	private final VerificationCardStateService verificationCardStateService;
	private final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService;

	@Value("${nodeID}")
	private int nodeId;

	LongVoteCastReturnCodesShareVerifyProcessor(
			final ObjectMapper objectMapper,
			final ElectionEventService electionEventService,
			final VerifyLVCCHashService verifyLVCCHashService,
			final HashedLVCCSharesService hashedLVCCSharesService,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ElectionEventStateService electionEventStateService,
			final IdentifierValidationService identifierValidationService,
			final VerificationCardStateService verificationCardStateService,
			final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService) {
		this.objectMapper = objectMapper;
		this.electionEventService = electionEventService;
		this.verifyLVCCHashService = verifyLVCCHashService;
		this.hashedLVCCSharesService = hashedLVCCSharesService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.electionEventStateService = electionEventStateService;
		this.identifierValidationService = identifierValidationService;
		this.verificationCardStateService = verificationCardStateService;
		this.longVoteCastReturnCodesShareService = longVoteCastReturnCodesShareService;
	}

	@Transactional
	public ControlComponentlVCCSharePayload onRequest(final ControlComponenthlVCCRequestPayload controlComponenthlVCCRequestPayload) {
		checkNotNull(controlComponenthlVCCRequestPayload);

		final ImmutableList<ControlComponenthlVCCSharePayload> controlComponenthlVCCPayloads = controlComponenthlVCCRequestPayload.controlComponenthlVCCPayloads();

		verifyPayloadsConsistency(controlComponenthlVCCPayloads);

		final ContextIds contextIds = controlComponenthlVCCPayloads.get(0).getConfirmationKey().contextIds();

		identifierValidationService.validateContextIds(contextIds);
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardId = contextIds.verificationCardId();
		final String verificationCardSetId = contextIds.verificationCardSetId();

		longVoteCastReturnCodesShareService.validateConfirmationIsAllowed(electionEventId, verificationCardId, LocalDateTime::now);

		final int confirmationAttemptId = verificationCardStateService.getNextConfirmationAttemptId(verificationCardId);
		final String contextId = String.join("-", electionEventId, verificationCardSetId, verificationCardId, String.valueOf(confirmationAttemptId));
		LOGGER.info("Received Long Vote Cast Return Codes Share verify request. [contextId: {}]", contextId);

		return generateControlComponentlVCCSharePayload(controlComponenthlVCCPayloads);
	}

	public boolean verifyPayloadSignature(final ControlComponenthlVCCRequestPayload controlComponenthlVCCRequestPayload) {
		checkNotNull(controlComponenthlVCCRequestPayload);

		for (final ControlComponenthlVCCSharePayload controlComponenthlVCCSharePayload : controlComponenthlVCCRequestPayload.controlComponenthlVCCPayloads()) {

			final CryptoPrimitivesSignature signature = controlComponenthlVCCSharePayload.getSignature();
			final ContextIds contextIds = controlComponenthlVCCRequestPayload.controlComponenthlVCCPayloads().get(0).getConfirmationKey()
					.contextIds();
			final int payloadNodeId = controlComponenthlVCCSharePayload.getNodeId();

			checkState(signature != null, "The signature of Control Component hlVCC Payload is null. [contextIds: %s]",
					contextIds);

			final Hashable additionalContextData = ChannelSecurityContextData.controlComponenthlVCCShare(payloadNodeId, contextIds.electionEventId(),
					contextIds.verificationCardSetId(), contextIds.verificationCardId());
			final boolean isSignatureValid;
			try {
				isSignatureValid = signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(payloadNodeId),
						controlComponenthlVCCSharePayload, additionalContextData, signature.signatureContents());
			} catch (final SignatureException e) {
				throw new IllegalStateException(String.format(
						"Cannot verify the signature of Control Component hlVCC Payload. [contextIds: %s, payloadNodeId: %s]",
						contextIds, payloadNodeId), e);
			}

			if (!isSignatureValid) {
				return false;
			}
		}
		return true;
	}

	private void verifyPayloadsConsistency(final ImmutableList<ControlComponenthlVCCSharePayload> controlComponenthlVCCPayloads) {
		validate(controlComponenthlVCCPayloads);

		final ConfirmationKey confirmationKey = controlComponenthlVCCPayloads.get(0).getConfirmationKey();
		final ContextIds contextIds = confirmationKey.contextIds();

		checkArgument(allEqual(controlComponenthlVCCPayloads.stream(), ControlComponenthlVCCSharePayload::getConfirmationKey),
				"The Long Vote Cast Return Codes Share hash payloads do not contain all the same confirmation key. [contextIds: %s]", contextIds);

		checkArgument(allEqual(controlComponenthlVCCPayloads.stream(), payload -> payload.getConfirmationKey().contextIds()),
				"The Control Component hlVCC Payloads do not contain all the same context ids. [contextIds: %s]", contextIds);

		// Verify that the confirmation key exists in the internal view.
		checkArgument(longVoteCastReturnCodesShareService.exists(contextIds.verificationCardId(), confirmationKey),
				"The received confirmation key must exist. [contextIds: %s]", contextIds);
	}

	private ControlComponentlVCCSharePayload generateControlComponentlVCCSharePayload(
			final ImmutableList<ControlComponenthlVCCSharePayload> controlComponenthlVCCPayloads) {

		final ControlComponenthlVCCSharePayload controlComponenthlVCCSharePayload = controlComponenthlVCCPayloads.get(0);
		final ContextIds contextIds = controlComponenthlVCCSharePayload.getConfirmationKey().contextIds();
		final String electionEventId = contextIds.electionEventId();

		// Validate election event state.
		final ElectionEventState expectedState = ElectionEventState.CONFIGURED;
		final ElectionEventState electionEventState = electionEventStateService.getElectionEventState(electionEventId);
		checkState(expectedState.equals(electionEventState),
				"The election event is not in the expected state. [electionEventId: %s, nodeId: %s, expected: %s, actual: %s]", electionEventId,
				nodeId, expectedState, electionEventState);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final boolean isVerified = verifyLVCCHashService.verifyLVCCHash(encryptionGroup, controlComponenthlVCCPayloads);
		LOGGER.info("VerifyLVCCHash algorithm successfully performed. [electionEventId: {}]", electionEventId);

		final String verificationCardId = contextIds.verificationCardId();
		hashedLVCCSharesService.save(verificationCardId, controlComponenthlVCCPayloads);
		LOGGER.debug("Saved hashed Long Vote Cast Return Codes Shares. [contextIds: {}]", contextIds);

		final String verificationCardSetId = contextIds.verificationCardSetId();
		final ConfirmationKey confirmationKey = controlComponenthlVCCSharePayload.getConfirmationKey();
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload;

		if (isVerified) {
			final LongVoteCastReturnCodeShare longVoteCastReturnCodeShare = longVoteCastReturnCodesShareService.load(confirmationKey, nodeId);
			controlComponentlVCCSharePayload = new ControlComponentlVCCSharePayload(electionEventId, verificationCardSetId, verificationCardId,
					nodeId, encryptionGroup, longVoteCastReturnCodeShare, confirmationKey, true);
		} else {
			controlComponentlVCCSharePayload = new ControlComponentlVCCSharePayload(electionEventId, verificationCardSetId, verificationCardId,
					nodeId, encryptionGroup, confirmationKey, false);
		}

		controlComponentlVCCSharePayload.setSignature(getPayloadSignature(controlComponentlVCCSharePayload));
		LOGGER.info("Successfully signed Control Component lVCC Share payload. [contextIds: {}]", contextIds);

		return controlComponentlVCCSharePayload;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload) {
		final String electionEventId = controlComponentlVCCSharePayload.getElectionEventId();
		final String verificationCardId = controlComponentlVCCSharePayload.getVerificationCardId();
		final String verificationCardSetId = controlComponentlVCCSharePayload.getVerificationCardSetId();
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		final Hashable additionalContextData = ChannelSecurityContextData.controlComponentlVCCShare(nodeId, electionEventId, verificationCardSetId,
				verificationCardId);
		try {
			final ImmutableByteArray signature = signatureKeystoreService.generateSignature(controlComponentlVCCSharePayload, additionalContextData);

			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not generate Control Component lVCC Share payload signature. [contextIds: %s]", contextIds));
		}

	}

	public ControlComponenthlVCCRequestPayload deserializeRequest(final ImmutableByteArray bytes) {
		checkNotNull(bytes);
		try {
			return objectMapper.readValue(bytes.elements(), ControlComponenthlVCCRequestPayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public ImmutableByteArray serializeResponse(final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload) {
		checkNotNull(controlComponentlVCCSharePayload);
		try {
			return new ImmutableByteArray(objectMapper.writeValueAsBytes(controlComponentlVCCSharePayload));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(e);
		}
	}
}
