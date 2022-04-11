/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class VerificationCardStateService {

	private final VerificationCardStateEntityRepository verificationCardStateEntityRepository;

	public void save(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		VerificationCardStateEntity verificationCardStateEntity = new VerificationCardStateEntity(electionEventId, verificationCardSetId,
				verificationCardId);
		verificationCardStateEntityRepository.save(verificationCardStateEntity);
	}

	public void saveAll(final List<VerificationCardStateEntity> items) {
		verificationCardStateEntityRepository.saveAll(items);
	}

	public VerificationCardStateService(final VerificationCardStateEntityRepository verificationCardStateEntityRepository) {
		this.verificationCardStateEntityRepository = verificationCardStateEntityRepository;
	}

	private VerificationCardStateEntity find(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		final VerificationCardStatePrimaryKey id = new VerificationCardStatePrimaryKey(electionEventId, verificationCardSetId, verificationCardId);
		return verificationCardStateEntityRepository.findById(id)
				.orElseThrow(() -> new IllegalStateException(String.format("No corresponding verificationCard found. [id: %s] ", id)));
	}

	public boolean isNotPartiallyDecrypted(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		return !isPartiallyDecrypted(electionEventId, verificationCardSetId, verificationCardId);
	}

	private boolean isPartiallyDecrypted(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);

		return verificationCardState.isPartiallyDecrypted();
	}

	public void setPartiallyDecrypted(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);
		verificationCardState.setPartiallyDecrypted(true);
		verificationCardStateEntityRepository.save(verificationCardState);
	}

	public boolean isLCCShareCreated(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		return !isLCCShareNotCreated(electionEventId, verificationCardSetId, verificationCardId);
	}

	public boolean isLCCShareNotCreated(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);
		return !verificationCardState.isLccShareCreated();
	}

	public void setLCCShareCreated(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);
		verificationCardState.setLccShareCreated(true);
		verificationCardStateEntityRepository.save(verificationCardState);
	}

	public int getConfirmationAttempts(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);

		return verificationCardState.getConfirmationAttempts();
	}

	public void incrementConfirmationAttempts(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);

		int confirmationAttempts = verificationCardState.getConfirmationAttempts();
		verificationCardState.setConfirmationAttempts(++confirmationAttempts);
		verificationCardStateEntityRepository.save(verificationCardState);
	}

	public boolean isNotConfirmed(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);

		final VerificationCardStateEntity verificationCardState = find(electionEventId, verificationCardSetId, verificationCardId);

		return !verificationCardState.isConfirmed();
	}
}
