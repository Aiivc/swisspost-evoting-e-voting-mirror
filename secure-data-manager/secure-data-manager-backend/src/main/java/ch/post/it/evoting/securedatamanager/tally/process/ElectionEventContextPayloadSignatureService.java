/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
@ConditionalOnProperty("role.isTally")
public class ElectionEventContextPayloadSignatureService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventContextPayloadSignatureService.class);

	private final SignatureKeystore<Alias> signatureKeystoreService;

	public ElectionEventContextPayloadSignatureService(final SignatureKeystore<Alias> signatureKeystoreService) {
		this.signatureKeystoreService = signatureKeystoreService;
	}

	/**
	 * Verifies that the election event context payload belongs to the given election event and that its signature is valid.
	 *
	 * @param electionEventId             the expected election event id. Must be non-null and a valid UUID.
	 * @param electionEventContextPayload the election event context payload to verify. Must be non-null.
	 * @throws NullPointerException             if any parameter is null.
	 * @throws FailedValidationException        if the election event id is not a valid UUID.
	 * @throws IllegalArgumentException         if the election event id of the payload does not match the given election event id.
	 * @throws IllegalStateException            if the election event context payload is not signed or if its signature could not be verified.
	 * @throws InvalidPayloadSignatureException if the signature of the election event context payload is invalid.
	 */
	public void verify(final String electionEventId, final ElectionEventContextPayload electionEventContextPayload) {
		validateUUID(electionEventId);
		checkNotNull(electionEventContextPayload);

		checkArgument(electionEventId.equals(electionEventContextPayload.getElectionEventContext().electionEventId()),
				"The election event id of the election event context payload does not match the given election event id. [electionEventId: %s, electionEventContextPayloadElectionEventId: %s]",
				electionEventId, electionEventContextPayload.getElectionEventContext().electionEventId());

		LOGGER.debug("Verifying the signature of the election event context payload... [electionEventId: {}]", electionEventId);

		final CryptoPrimitivesSignature signature = electionEventContextPayload.getSignature();

		checkState(signature != null, "The signature of the election event context payload is null. [electionEventId: %s]", electionEventId);

		final Hashable additionalContextData = ChannelSecurityContextData.electionEventContext(electionEventId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload,
					additionalContextData, signature.signatureContents());
		} catch (final SignatureException _) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the election event context. [electionEventId: %s]", electionEventId));
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(ElectionEventContextPayload.class,
					String.format("[electionEventId: %s]", electionEventId));
		}

		LOGGER.info("The signature of the election event context payload is valid. [electionEventId: {}]", electionEventId);
	}

}
