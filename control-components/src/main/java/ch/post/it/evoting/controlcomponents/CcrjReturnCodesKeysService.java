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
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;

@Service
public class CcrjReturnCodesKeysService {

	private static final String GROUP = "group";

	private final ObjectMapper objectMapper;
	private final EncryptionParametersService encryptionParametersService;
	private final CcrjReturnCodesKeysEntityRepository ccrjReturnCodesKeysEntityRepository;

	public CcrjReturnCodesKeysService(
			final ObjectMapper objectMapper,
			final EncryptionParametersService encryptionParametersService,
			final CcrjReturnCodesKeysEntityRepository ccrjReturnCodesKeysEntityRepository) {
		this.objectMapper = objectMapper;
		this.encryptionParametersService = encryptionParametersService;
		this.ccrjReturnCodesKeysEntityRepository = ccrjReturnCodesKeysEntityRepository;
	}

	public void save(final int nodeId, final String electionEventId, final CcrjReturnCodesKeys ccrjReturnCodesKeys) {
		checkNotNull(electionEventId);
		checkNotNull(ccrjReturnCodesKeys);

		final ZqElement ccrjReturnCodesGenerationSecretKey = ccrjReturnCodesKeys.getCcrjReturnCodesGenerationSecretKey();
		final ElGamalMultiRecipientKeyPair ccrjChoiceReturnCodesEncryptionKeyPair = ccrjReturnCodesKeys.getCcrjChoiceReturnCodesEncryptionKeyPair();

		final byte[] ccrjReturnCodesGenerationSecretKeyBytes;
		final byte[] ccrjChoiceReturnCodesEncryptionKeyPairBytes;
		try {
			ccrjReturnCodesGenerationSecretKeyBytes = objectMapper.writeValueAsBytes(ccrjReturnCodesGenerationSecretKey);
			ccrjChoiceReturnCodesEncryptionKeyPairBytes = objectMapper.writeValueAsBytes(ccrjChoiceReturnCodesEncryptionKeyPair);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize ccrj Return Codes keys. [nodeId: %s, electionEventId: %s]", nodeId, electionEventId), e);
		}

		final CcrjReturnCodesKeysEntity entityToSave = new CcrjReturnCodesKeysEntity(electionEventId, ccrjReturnCodesGenerationSecretKeyBytes,
				ccrjChoiceReturnCodesEncryptionKeyPairBytes);

		ccrjReturnCodesKeysEntityRepository.save(entityToSave);
	}

	@Cacheable("ccrjReturnCodesKeys")
	public CcrjReturnCodesKeys load(final int nodeId, final String electionEventId) {
		checkNotNull(electionEventId);

		final CcrjReturnCodesKeysEntity ccrjReturnCodesKeysEntity = ccrjReturnCodesKeysEntityRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("The ccrj Return Codes Keys are missing. [nodeId: %s, electionEventId: %s]", nodeId, electionEventId)));

		final GqGroup encryptionGroup = encryptionParametersService.load(electionEventId);

		final ZqElement ccrjReturnCodesGenerationSecretKey;
		final ElGamalMultiRecipientKeyPair ccrjChoiceReturnCodesEncryptionKeyPair;
		try {
			ccrjReturnCodesGenerationSecretKey = objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(ccrjReturnCodesKeysEntity.getCcrjReturnCodesGenerationSecretKey(), ZqElement.class);
			ccrjChoiceReturnCodesEncryptionKeyPair = objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(ccrjReturnCodesKeysEntity.getCcrjChoiceReturnCodesEncryptionKeyPair(), ElGamalMultiRecipientKeyPair.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize ccrj Return Codes keys. [nodeId: %s, electionEventId: %s]", nodeId, electionEventId), e);
		}

		return new CcrjReturnCodesKeys(ccrjReturnCodesGenerationSecretKey, ccrjChoiceReturnCodesEncryptionKeyPair);
	}

}
