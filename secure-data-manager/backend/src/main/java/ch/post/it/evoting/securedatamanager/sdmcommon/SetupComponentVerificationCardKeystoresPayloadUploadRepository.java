/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.securedatamanager.sdmcommon.infrastructure.WebClientFactory;

import reactor.core.publisher.Mono;

@Repository
public class SetupComponentVerificationCardKeystoresPayloadUploadRepository {

	private final boolean isVotingPortalEnabled;
	private WebClientFactory webClientFactory;

	public SetupComponentVerificationCardKeystoresPayloadUploadRepository(
			final WebClientFactory webClientFactory,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {
		this.webClientFactory = webClientFactory;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Uploads the setup component verification card keystores payload to the vote verification.
	 *
	 * @param setupComponentVerificationCardKeystoresPayload the {@link SetupComponentVerificationCardKeystoresPayload} to upload. Must be non-null.
	 * @throws NullPointerException if the input is null.
	 */
	public void upload(final SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload) {

		checkNotNull(setupComponentVerificationCardKeystoresPayload);

		checkState(isVotingPortalEnabled, "The voting-portal connection is not enabled.");

		final String electionEventId = setupComponentVerificationCardKeystoresPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentVerificationCardKeystoresPayload.getVerificationCardSetId();

		final ResponseEntity<Void> response = webClientFactory.getWebClient(
						String.format("Request for uploading setup component verification card keystores payload failed. "
								+ "[electionEventId: %s, verificationCardSetId: %s]", electionEventId, verificationCardSetId))
				.post()
				.uri(uriBuilder -> uriBuilder.path(
								"api/v1/processor/configuration/setupcomponentverificationcardkeystores/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}")
						.build(electionEventId, verificationCardSetId))
				.accept(MediaType.APPLICATION_JSON)
				.body(Mono.just(setupComponentVerificationCardKeystoresPayload), SetupComponentVerificationCardKeystoresPayload.class)
				.retrieve()
				.toBodilessEntity()
				.block();

		checkState(checkNotNull(response).getStatusCode().is2xxSuccessful());
	}

}
