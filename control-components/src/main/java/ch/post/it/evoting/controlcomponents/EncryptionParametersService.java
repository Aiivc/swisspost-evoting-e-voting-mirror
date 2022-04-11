/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@Service
@Transactional
public class EncryptionParametersService {

	private final EncryptionParametersRepository encryptionParametersRepository;

	public EncryptionParametersService(
			final EncryptionParametersRepository encryptionParametersRepository) {
		this.encryptionParametersRepository = encryptionParametersRepository;
	}

	public void save(final String electionEventId, final GqGroup encryptionGroup) {
		checkNotNull(electionEventId);
		checkNotNull(encryptionGroup);

		final EncryptionParametersEntity entityToSave = new EncryptionParametersEntity(electionEventId, encryptionGroup);
		encryptionParametersRepository.save(entityToSave);
	}

	@Cacheable("gqGroups")
	public GqGroup load(final String electionEventId) {
		checkNotNull(electionEventId);

		final Optional<EncryptionParametersEntity> encryptionParametersEntity = encryptionParametersRepository.findById(electionEventId);

		return encryptionParametersEntity
				.orElseThrow(() -> new IllegalStateException(String.format("Encryption group not found. [electionEventId: %s]", electionEventId)))
				.getEncryptionGroup();
	}

}
