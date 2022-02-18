/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.authority.service.rest.client.ChoiceCodesKeysClient;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ChoiceCodesKeysResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.KeyGenerationRequestParameters;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.commons.util.KeyGenerationRequestCreationUtils;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.ChoiceCodesKeyGenerationService;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import retrofit2.Retrofit;

@Service
public class ChoiceCodesKeyGenerationServiceImpl implements ChoiceCodesKeyGenerationService {

	@Autowired
	private ChoiceCodesKeyGenerationContextUrlBuilder choiceCodesKeyGenerationContextUrlBuilder;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private KeyStoreService keyStoreService;

	@Autowired
	private KeyGenerationRequestCreationUtils keyGenerationRequestCreationUtils;

	@Override
	public ChoiceCodesKeysResponse requestChoiceCodesKeyGeneration(final String electionEventId, final List<String> votingCardSets) {

		LogUtil.debug("Requesting the Choice codes keys to the channel... ");

		try {

			final String choiceCodesKeysRequestPath = choiceCodesKeyGenerationContextUrlBuilder.getPathChoiceCodesKeysRequest();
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

			final String tenantId = electionEvent.getTenant().getId();

			final KeyGenerationRequestParameters keyGenerationRequestParameters = new KeyGenerationRequestParameters();

			keyGenerationRequestParameters.setResourceIds(votingCardSets);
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

			LogUtil.debug("Retrieving PrivateKey for signing the request...");

			final PrivateKey privateKey = keyStoreService.getPrivateKey();

			LogUtil.debug("URL (choiceCodesKeysRequestPath) to be called: " + choiceCodesKeysRequestPath);

			final Retrofit client = RestClientConnectionManager.getInstance()
					.getRestClientWithInterceptor(choiceCodesKeysRequestPath, privateKey, NodeIdentifier.ADMIN_PORTAL);

			final ChoiceCodesKeysClient choiceCodesKeysClient = client.create(ChoiceCodesKeysClient.class);

			LogUtil.debug("Calling destination end point for requesting choice codes public keys...");

			final ChoiceCodesKeysResponse choiceCodesKeysResponse = RetrofitConsumer
					.processResponse(choiceCodesKeysClient.requestChoiceCodesKeys(tenantId, electionEventId, keyGenerationRequestParameters));

			LogUtil.debug("Requested choice codes public keys.");

			return choiceCodesKeysResponse;

		} catch (final RetrofitException e) {
			LogUtil.error("Error requesting choice codes public key. Cause: " + e.getMessage());
			throw new IllegalStateException("Error requesting choice codes public key", e);
		}
	}
}
