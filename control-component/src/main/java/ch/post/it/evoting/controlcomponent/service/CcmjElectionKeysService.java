/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponent.domain.CcmjElectionKeysEntity;
import ch.post.it.evoting.controlcomponent.domain.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.repository.CcmjElectionKeysRepository;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@Service
public class CcmjElectionKeysService {

	private final ObjectMapper objectMapper;
	private final ElectionEventService electionEventService;
	private final CcmjElectionKeysRepository ccmjElectionKeysRepository;

	public CcmjElectionKeysService(
			final ObjectMapper objectMapper,
			final ElectionEventService electionEventService,
			final CcmjElectionKeysRepository ccmjElectionKeysRepository) {
		this.objectMapper = objectMapper;
		this.electionEventService = electionEventService;
		this.ccmjElectionKeysRepository = ccmjElectionKeysRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public CcmjElectionKeysEntity save(final String electionEventId, final ElGamalMultiRecipientKeyPair ccmjElectionKeyPair) {
		validateUUID(electionEventId);
		checkNotNull(ccmjElectionKeyPair);

		final ImmutableByteArray ccmjElectionKeyPairBytes;
		try {
			ccmjElectionKeyPairBytes = new ImmutableByteArray(objectMapper.writeValueAsBytes(ccmjElectionKeyPair));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(String.format("Failed to serialize ccmj election key pair. [electionEventId: %s]", electionEventId), e);
		}

		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventId);
		final CcmjElectionKeysEntity entityToSave = new CcmjElectionKeysEntity(ccmjElectionKeyPairBytes, electionEventEntity);

		return ccmjElectionKeysRepository.save(entityToSave);
	}

	@Cacheable("ccmjElectionKeyPairs")
	public ElGamalMultiRecipientKeyPair getCcmjElectionKeyPair(final String electionEventId) {
		validateUUID(electionEventId);

		final CcmjElectionKeysEntity ccmjElectionKeysEntity = ccmjElectionKeysRepository.findByElectionEventId(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("The ccmj election key pair are missing. [electionEventId: %s]", electionEventId)));

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		final ElGamalMultiRecipientKeyPair ccmjElectionKeyPair;
		try {
			ccmjElectionKeyPair = objectMapper.reader()
					.withAttribute("group", encryptionGroup)
					.readValue(ccmjElectionKeysEntity.getCcmjElectionKeyPair().elements(), ElGamalMultiRecipientKeyPair.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize ccmj election key pair. [electionEventId: %s]", electionEventId), e);
		}

		return ccmjElectionKeyPair;
	}

}
