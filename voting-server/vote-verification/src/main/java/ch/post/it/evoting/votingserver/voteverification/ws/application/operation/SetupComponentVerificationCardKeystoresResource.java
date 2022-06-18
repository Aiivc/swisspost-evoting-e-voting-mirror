/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.ws.application.operation;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ApplicationException;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ApplicationExceptionMessages;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.commons.ui.ws.rs.persistence.ErrorCodes;
import ch.post.it.evoting.votingserver.voteverification.service.SetupComponentVerificationCardKeystoresService;

/**
 * Web service for saving setup component verification card keystores.
 */
@Path("api/v1/configuration/setupcomponentverificationcardkeystores")
@Stateless
public class SetupComponentVerificationCardKeystoresResource {

	@VisibleForTesting
	static final String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	@VisibleForTesting
	static final String PARAMETER_VALUE_VERIFICATION_CARD_SET_ID = "verificationCardSetId";

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentVerificationCardKeystoresResource.class);
	private static final String RESOURCE_NAME = "setupcomponentverificationcardkeystores";

	private final SetupComponentVerificationCardKeystoresService setupComponentVerificationCardKeystoresService;
	private final SignatureKeystore<Alias> signatureKeystoreService;

	@Inject
	public SetupComponentVerificationCardKeystoresResource(
			final SetupComponentVerificationCardKeystoresService setupComponentVerificationCardKeystoresService,
			final SignatureKeystore<Alias> signatureKeystoreService) {
		this.setupComponentVerificationCardKeystoresService = setupComponentVerificationCardKeystoresService;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	@POST
	@Path("/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response saveSetupComponentVerificationCardKeystores(
			@PathParam(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@PathParam(PARAMETER_VALUE_VERIFICATION_CARD_SET_ID)
			final String verificationCardSetId,
			@NotNull
			final SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload,
			@Context
			final HttpServletRequest request) throws ApplicationException {

		validateInput(PARAMETER_VALUE_ELECTION_EVENT_ID, electionEventId, setupComponentVerificationCardKeystoresPayload.getElectionEventId());
		validateInput(PARAMETER_VALUE_VERIFICATION_CARD_SET_ID, verificationCardSetId,
				setupComponentVerificationCardKeystoresPayload.getVerificationCardSetId());

		checkArgument(electionEventId.equals(setupComponentVerificationCardKeystoresPayload.getElectionEventId()),
				"The election event id does not correspond to the id in the uploaded payload.");
		checkArgument(verificationCardSetId.equals(setupComponentVerificationCardKeystoresPayload.getVerificationCardSetId()),
				"The verification card set id does not correspond to the id in the uploaded payload.");

		verifySignature(setupComponentVerificationCardKeystoresPayload);

		try {
			setupComponentVerificationCardKeystoresService.save(setupComponentVerificationCardKeystoresPayload);
		} catch (final DuplicateEntryException e) {
			LOGGER.warn(
					"Duplicate entry tried to be inserted for setup component verification card keystores table. [electionEventId: {}, verificationCardSetId: {}]",
					electionEventId, verificationCardSetId);
			return Response.noContent().build();
		}

		LOGGER.info("Successfully saved the setup component verification card keystores. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);

		return Response.ok().build();
	}

	@VisibleForTesting
	void validateInput(final String field, final String pathId, final String payloadId) throws ApplicationException {
		// Path id is invalid
		try {
			validateUUID(pathId);
		} catch (final FailedValidationException | NullPointerException e) {
			throw new ApplicationException(ApplicationExceptionMessages.EXCEPTION_MESSAGE_QUERY_PARAMETER_IS_NULL_OR_INVALID, RESOURCE_NAME,
					ErrorCodes.VALIDATION_EXCEPTION, field);
		}
		// Path id does not match payload
		if (!pathId.equals(payloadId)) {
			throw new ApplicationException(ApplicationExceptionMessages.EXCEPTION_MESSAGE_QUERY_PARAMETER_NOT_MATCH_PAYLOAD, RESOURCE_NAME,
					ErrorCodes.VALIDATION_EXCEPTION, field);
		}
	}

	private void verifySignature(final SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload) {

		final String electionEventId = setupComponentVerificationCardKeystoresPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentVerificationCardKeystoresPayload.getVerificationCardSetId();

		final CryptoPrimitivesSignature signature = setupComponentVerificationCardKeystoresPayload.getSignature();

		checkState(signature != null,
				"The signature of the setup component verification card keystores payload is null. [electionEventId: %s, verificationCardSetId: %s]",
				electionEventId, verificationCardSetId);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentVerificationCardKeyStores(electionEventId,
				verificationCardSetId);
		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, setupComponentVerificationCardKeystoresPayload,
					additionalContextData, signature.signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format(
					"Unable to verify the setup component verification card keystores payload. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(SetupComponentVerificationCardKeystoresPayload.class,
					String.format("[electionEventId: %s, verificationCardSetId: %s]", electionEventId, verificationCardSetId));
		}

	}
}
