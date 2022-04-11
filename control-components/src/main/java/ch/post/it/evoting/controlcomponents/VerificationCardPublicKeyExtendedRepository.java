/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.domain.exception.VerificationCardPublicKeyExtendedRepositoryException;
import ch.post.it.evoting.controlcomponents.domain.primarykey.VerificationCardPublicKeyExtendedRawPrimaryKey;
import ch.post.it.evoting.controlcomponents.service.exception.VerificationCardPublicKeyRepositoryException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@Repository
public class VerificationCardPublicKeyExtendedRepository {

	private final VerificationCardPublicKeyExtendedRawRepository verificationCardPublicKeyExtendedRawRepository;
	private final ObjectMapper objectMapper;
	private final EncryptionParametersService encryptionParametersService;

	public VerificationCardPublicKeyExtendedRepository(
			final VerificationCardPublicKeyExtendedRawRepository verificationCardPublicKeyExtendedRawRepository, final ObjectMapper objectMapper,
			final EncryptionParametersService encryptionParametersService) {
		this.verificationCardPublicKeyExtendedRawRepository = verificationCardPublicKeyExtendedRawRepository;
		this.objectMapper = objectMapper;
		this.encryptionParametersService = encryptionParametersService;
	}

	public VerificationCardPublicKeyExtended save(final VerificationCardPublicKeyExtended verificationCardPublicKeyExtended) {
		return toVerificationCardPublicKeyExtended(
				verificationCardPublicKeyExtendedRawRepository.save(toVerificationCardPublicKeyExtendedRaw(verificationCardPublicKeyExtended)));
	}

	public List<VerificationCardPublicKeyExtended> saveAll(final List<VerificationCardPublicKeyExtended> items) {

		final List<VerificationCardPublicKeyExtended> result = new ArrayList<>();

		verificationCardPublicKeyExtendedRawRepository
				.saveAll(items.stream().map(this::toVerificationCardPublicKeyExtendedRaw).collect(Collectors.toList()))
				.forEach(item -> result.add(toVerificationCardPublicKeyExtended(item)));

		return result;
	}

	public Optional<VerificationCardPublicKeyExtended> findById(final String electionEventId, final String verificationCardId,
			final String verificationCardSetId) {
		return verificationCardPublicKeyExtendedRawRepository.findById(
						new VerificationCardPublicKeyExtendedRawPrimaryKey(electionEventId, verificationCardSetId, verificationCardId))
				.map(this::toVerificationCardPublicKeyExtended);
	}

	public boolean existsByIds(final List<VerificationCardPublicKeyExtended> ids) {
		return ids.stream()
				.map(this::toVerificationCardPublicKeyExtendedRawPrimaryKey)
				.map(verificationCardPublicKeyExtendedRawRepository::existsById)
				.reduce(false, (result, value) -> result || value);
	}

	private VerificationCardPublicKeyExtendedRawPrimaryKey toVerificationCardPublicKeyExtendedRawPrimaryKey(
			final VerificationCardPublicKeyExtended verificationCardPublicKeyExtended) {

		final String electionEventId = verificationCardPublicKeyExtended.getElectionEventId();
		final String verificationCardId = verificationCardPublicKeyExtended.getVerificationCardId();
		final String verificationCardSetId = verificationCardPublicKeyExtended.getVerificationCardSetId();

		return new VerificationCardPublicKeyExtendedRawPrimaryKey(electionEventId, verificationCardSetId, verificationCardId);
	}

	private VerificationCardPublicKeyExtendedRaw toVerificationCardPublicKeyExtendedRaw(
			final VerificationCardPublicKeyExtended verificationCardPublicKeyExtended) {

		final String electionEventId = verificationCardPublicKeyExtended.getElectionEventId();
		final String verificationCardId = verificationCardPublicKeyExtended.getVerificationCardId();
		final String verificationCardSetId = verificationCardPublicKeyExtended.getVerificationCardSetId();
		final ElGamalMultiRecipientPublicKey verificationCardPublicKey = verificationCardPublicKeyExtended.getVerificationCardPublicKey();

		final byte[] verificationCardPublicKeyBytes;
		try {
			verificationCardPublicKeyBytes = objectMapper.writeValueAsString(verificationCardPublicKey).getBytes(StandardCharsets.UTF_8);
		} catch (final JsonProcessingException e) {
			throw new VerificationCardPublicKeyRepositoryException(
					String.format("An error occurred while saving the provided verification card public key entry with verification card id %s.",
							verificationCardId), e);
		}

		return new VerificationCardPublicKeyExtendedRaw(electionEventId, verificationCardId, verificationCardSetId, verificationCardPublicKeyBytes);
	}

	private VerificationCardPublicKeyExtended toVerificationCardPublicKeyExtended(
			final VerificationCardPublicKeyExtendedRaw verificationCardPublicKeyExtendedRaw) {

		final String electionEventId = verificationCardPublicKeyExtendedRaw.getElectionEventId();
		final String verificationCardId = verificationCardPublicKeyExtendedRaw.getVerificationCardId();
		final String verificationCardSetId = verificationCardPublicKeyExtendedRaw.getVerificationCardSetId();
		final byte[] verificationCardPublicKeyRaw = verificationCardPublicKeyExtendedRaw.getVerificationCardPublicKey();

		final ElGamalMultiRecipientPublicKey verificationCardPublicKey = getVerificationCardPublicKey(electionEventId, verificationCardId,
				verificationCardPublicKeyRaw);

		return new VerificationCardPublicKeyExtended(electionEventId, verificationCardId, verificationCardSetId, verificationCardPublicKey);
	}

	private ElGamalMultiRecipientPublicKey getVerificationCardPublicKey(final String electionEventId, final String verificationCardId,
			final byte[] elGamalMultiRecipientPublicKeyByteArray) {

		final ElGamalMultiRecipientPublicKey verificationCardPublicKey;
		try {
			final GqGroup encryptionGroup = encryptionParametersService.load(electionEventId);
			verificationCardPublicKey = objectMapper.reader()
					.withAttribute("group", encryptionGroup)
					.readValue(elGamalMultiRecipientPublicKeyByteArray, ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new VerificationCardPublicKeyExtendedRepositoryException(
					String.format("An error occurred while retrieving the verification card public key extended entry for verification card id %s.",
							verificationCardId), e);
		}
		return verificationCardPublicKey;
	}

}
