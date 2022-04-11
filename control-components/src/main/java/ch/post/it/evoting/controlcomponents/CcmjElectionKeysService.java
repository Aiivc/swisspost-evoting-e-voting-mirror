/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@Service
public class CcmjElectionKeysService {

	private final ObjectMapper objectMapper;
	private final EncryptionParametersService encryptionParametersService;
	private final CcmjElectionKeysEntityRepository ccmjElectionKeysEntityRepository;

	public CcmjElectionKeysService(
			final ObjectMapper objectMapper, final EncryptionParametersService encryptionParametersService,
			final CcmjElectionKeysEntityRepository ccmjElectionKeysEntityRepository) {
		this.objectMapper = objectMapper;
		this.encryptionParametersService = encryptionParametersService;
		this.ccmjElectionKeysEntityRepository = ccmjElectionKeysEntityRepository;
	}

	public void save(final int nodeId, final String electionEventId, final ElGamalMultiRecipientKeyPair ccmjElectionKeyPair) {
		checkNotNull(electionEventId);
		checkNotNull(ccmjElectionKeyPair);

		final byte[] ccmjElectionKeyPairBytes;
		try {
			ccmjElectionKeyPairBytes = objectMapper.writeValueAsBytes(ccmjElectionKeyPair);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize ccmj election keys. [nodeId: %s, electionEventId: %s]", nodeId, electionEventId), e);
		}

		final CcmjElectionKeysEntity entityToSave = new CcmjElectionKeysEntity(electionEventId, ccmjElectionKeyPairBytes);
		ccmjElectionKeysEntityRepository.save(entityToSave);
	}

	@Cacheable("ccmjElectionKeyPair")
	public ElGamalMultiRecipientKeyPair load(final int nodeId, final String electionEventId) {
		checkNotNull(electionEventId);

		final CcmjElectionKeysEntity ccmjElectionKeysEntity = ccmjElectionKeysEntityRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("The ccmj election keys are missing. [nodeId: %s, electionEventId: %s]", nodeId, electionEventId)));

		final GqGroup encryptionGroup = encryptionParametersService.load(electionEventId);

		final ElGamalMultiRecipientKeyPair ccmjElectionKeyPair;
		try {
			ccmjElectionKeyPair = objectMapper.reader()
					.withAttribute("group", encryptionGroup)
					.readValue(ccmjElectionKeysEntity.getCcmjElectionKeyPair(), ElGamalMultiRecipientKeyPair.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize ccmj election keys. [nodeId: %s, electionEventId: %s]", nodeId, electionEventId), e);
		}

		return ccmjElectionKeyPair;
	}

}
