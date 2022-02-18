/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.authority.service.MixDecryptKeysService;
import ch.post.it.evoting.backoffice.election.information.authority.service.rest.client.MixDecryptKeysClient;
import ch.post.it.evoting.backoffice.election.information.commons.bean.KeyGenerationRequestParameters;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecKeysResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.commons.util.KeyGenerationRequestCreationUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import retrofit2.Retrofit;

@Service
public class MixDecryptKeysServiceImpl implements MixDecryptKeysService {

	@Autowired
	private MixDecryptKeysContextUrlBuilder mixDecryptKeysContextUrlBuilder;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private KeyStoreService keyStoreService;

	@Autowired
	private KeyGenerationRequestCreationUtils keyGenerationRequestCreationUtils;

	@Override
	public MixDecKeysResponse requestMixDecryptKeys(final String electionEventId, final List<String> electoralAuthorities) {

		LogUtil.debug("Requesting the MixDecrypt keys to the channel... ");

		final String mixDecryptKeysRequestPath = mixDecryptKeysContextUrlBuilder.getPathMixDecryptKeysRequest();
		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			throw new IllegalStateException(
					"No election event data found for the given election event id: " + electionEventData.getErrors().toString());
		}

		final List<ElectionEvent> electionEvents = electionEventData.getElectionEvents();
		if (electionEvents.size() > 1) {
			throw new IllegalStateException("More than 1 election event linked to the ID: " + electionEventId);
		}
		final ElectionEvent electionEvent = electionEvents.get(0);

		final KeyGenerationRequestParameters keyGenerationRequestParameters = new KeyGenerationRequestParameters();

		keyGenerationRequestParameters.setResourceIds(electoralAuthorities);
		keyGenerationRequestParameters.setKeysDateFrom(keyGenerationRequestCreationUtils.getDateFrom(electionEvent.getDateFrom()));
		keyGenerationRequestParameters.setKeysDateTo(keyGenerationRequestCreationUtils.getDateTo(electionEvent.getDateTo()));

		final ElGamalEncryptionParameters elGamalEncryptionParameters = keyGenerationRequestCreationUtils
				.getElGamalEncryptionParameters(electionEvent.getEncryptionParameters());
		try {
			keyGenerationRequestParameters.setElGamalEncryptionParameters(
					Base64.getEncoder().encodeToString(elGamalEncryptionParameters.toJson().getBytes(StandardCharsets.UTF_8)));
		} catch (final GeneralCryptoLibException e) {
			throw new IllegalStateException("Failed to obtain encryption parameters to make keys request", e);
		}

		final String tenantId = electionEvent.getTenant().getId();

		try {

			LogUtil.debug("Retrieving PrivateKey for signing the request...");

			final PrivateKey privateKey = keyStoreService.getPrivateKey();

			LogUtil.debug("URL (mixDecryptKeysRequestPath) to be called: " + mixDecryptKeysRequestPath);

			final Retrofit client = RestClientConnectionManager.getInstance()
					.getRestClientWithInterceptor(mixDecryptKeysRequestPath, privateKey, NodeIdentifier.ADMIN_PORTAL);

			final MixDecryptKeysClient mixDecryptKeysClient = client.create(MixDecryptKeysClient.class);

			LogUtil.debug("Calling destination end point for requesting mixing and decrypting public keys...");

			final MixDecKeysResponse mixDecKeysResponse = RetrofitConsumer
					.processResponse(mixDecryptKeysClient.requestMixDecryptKeys(tenantId, electionEventId, keyGenerationRequestParameters));

			LogUtil.debug("Requested mixDecrypt public keys.");

			return mixDecKeysResponse;

		} catch (final RetrofitException e) {
			LogUtil.error("Error calling destination end point for requesting mixing and decrypting public keys");
			LogUtil.error("Path used for key generation: " + mixDecryptKeysRequestPath);
			throw new IllegalStateException("Error calling destination end point for requesting mixing and decrypting public keys", e);
		}
	}
}
