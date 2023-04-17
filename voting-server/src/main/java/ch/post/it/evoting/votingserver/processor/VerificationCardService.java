/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerificationCardService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerificationCardService.class);
	private final VerificationCardRepository verificationCardRepository;
	private final VerificationCardStateService verificationCardStateService;
	private final VerificationCardStateRepository verificationCardStateRepository;
	private final int votingCardLimitNumber;
	private final int usedVotingCardLimitNumber;

	public VerificationCardService(final VerificationCardRepository verificationCardRepository,
			final VerificationCardStateService verificationCardStateService,
			final VerificationCardStateRepository verificationCardStateRepository,
			@Value("${voting-card.limit.number}")
			final int votingCardLimitNumber,
			@Value("${used-voting-card.limit.number}")
			final int usedVotingCardLimitNumber) {
		this.verificationCardRepository = verificationCardRepository;
		this.verificationCardStateService = verificationCardStateService;
		this.verificationCardStateRepository = verificationCardStateRepository;
		this.votingCardLimitNumber = votingCardLimitNumber;
		this.usedVotingCardLimitNumber = usedVotingCardLimitNumber;
	}

	@Transactional
	public void saveVerificationCards(final List<VerificationCardEntity> verificationCardEntities) {
		checkNotNull(verificationCardEntities);

		// Save cards.
		verificationCardRepository.saveAll(verificationCardEntities);

		// Save associated states.
		final List<VerificationCardStateEntity> verificationCardStateEntities = verificationCardEntities.stream()
				.map(VerificationCardEntity::getVerificationCardStateEntity)
				.toList();
		verificationCardStateService.saveVerificationCardStates(verificationCardStateEntities);

		LOGGER.info("Saved verification cards and states. [amount: {}]", verificationCardEntities.size());
	}

	@Transactional
	public VerificationCardEntity getVerificationCardEntity(final String verificationCardId) {
		validateUUID(verificationCardId);

		return verificationCardRepository.findById(verificationCardId)
				.orElseThrow(
						() -> new IllegalStateException(String.format("Verification card not found. [verificationCardId: %s]", verificationCardId)));
	}

	@Transactional
	public VerificationCardEntity getVerificationCardEntityByCredentialId(final String credentialId) {
		validateUUID(credentialId);

		return verificationCardRepository.findByCredentialId(credentialId)
				.orElseThrow(
						() -> new IllegalStateException(String.format("Verification card not found. [credentialId: %s]", credentialId)));
	}

	@Transactional
	public List<String> getShortChoiceReturnCodes(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		return verificationCardStateService.getVerificationCardStateEntity(verificationCardId).getShortChoiceReturnCodes();
	}

	@Transactional
	public String getShortVoteCastReturnCode(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		return verificationCardStateService.getVerificationCardStateEntity(verificationCardId).getShortVoteCastReturnCode();
	}

	@Transactional
	public VerificationCardState getVerificationCardState(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		return verificationCardStateService.getVerificationCardStateEntity(verificationCardId).getState();
	}

	@Transactional
	public int getAuthenticationAttempts(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		return verificationCardStateService.getVerificationCardStateEntity(verificationCardId).getAuthenticationAttempts();
	}

	@Transactional
	public void incrementAuthenticationAttempts(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		final int authenticationAttempts = verificationCardStateService.incrementAuthenticationAttempts(verificationCardId);

		// Check if the attempts have been exceeded.
		if (authenticationAttempts >= 5) {
			final VerificationCardEntity verificationCardEntity = getVerificationCardEntityByCredentialId(credentialId);
			final VerificationCardStateEntity verificationCardStateEntity = verificationCardEntity.getVerificationCardStateEntity();
			final VerificationCardState verificationCardState = verificationCardStateEntity.getState();

			// In case the card is already confirmed, don't update its state further.
			if (!VerificationCardState.CONFIRMED.equals(verificationCardState)) {
				verificationCardStateEntity.setState(VerificationCardState.AUTHENTICATION_ATTEMPTS_EXCEEDED);
				verificationCardStateService.saveVerificationCardState(verificationCardStateEntity);
			}
		}
	}

	@Transactional
	public long getLastTimeStep(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		return verificationCardStateService.getVerificationCardStateEntity(verificationCardId).getLastTimeStep();
	}

	@Transactional
	public String getLastSuccessfulAuthenticationChallenge(final String credentialId) {
		validateUUID(credentialId);

		final String verificationCardId = getVerificationCardIdByCredentialId(credentialId);
		return verificationCardStateService.getVerificationCardStateEntity(verificationCardId).getLastSuccessfulAuthenticationAttempt();
	}

	@Transactional
	public void setLastTimeStepAndSuccessfulAuthenticationChallenge(final String credentialId, final long timestamp,
			final String authenticationChallenge) {
		validateUUID(credentialId);
		checkNotNull(authenticationChallenge);

		final String verificationCard = getVerificationCardIdByCredentialId(credentialId);
		verificationCardStateService.setLastTimeStepAndSuccessfulAuthenticationChallenge(verificationCard, timestamp, authenticationChallenge);
	}

	@Transactional
	public void saveShortChoiceReturnCodes(final String verificationCardId, final List<String> shortChoiceReturnCodes) {
		validateUUID(verificationCardId);
		checkNotNull(shortChoiceReturnCodes);

		final List<String> shortChoiceReturnCodesCopy = List.copyOf(shortChoiceReturnCodes);
		checkArgument(!shortChoiceReturnCodesCopy.isEmpty(), "The list of short Choice Return Codes must not be empty. [verificationCardId: %s]",
				verificationCardId);

		final VerificationCardEntity verificationCardEntity = getVerificationCardEntity(verificationCardId);

		final VerificationCardStateEntity verificationCardStateEntity = verificationCardEntity.getVerificationCardStateEntity();
		verificationCardStateEntity.setShortChoiceReturnCodes(shortChoiceReturnCodesCopy);
		verificationCardStateEntity.setState(VerificationCardState.SENT);

		verificationCardStateService.saveVerificationCardState(verificationCardStateEntity);
		LOGGER.info("Updated short Choice Return Codes. [verificationCardId: {}]", verificationCardId);
	}

	@Transactional
	public void saveShortVoteCastReturnCode(final String verificationCardId, final String shortVoteCastReturnCode) {
		validateUUID(verificationCardId);
		checkNotNull(shortVoteCastReturnCode);

		final VerificationCardEntity verificationCardEntity = getVerificationCardEntity(verificationCardId);

		final VerificationCardStateEntity verificationCardStateEntity = verificationCardEntity.getVerificationCardStateEntity();
		verificationCardStateEntity.setShortVoteCastReturnCode(shortVoteCastReturnCode);
		verificationCardStateEntity.setState(VerificationCardState.CONFIRMED);

		verificationCardStateService.saveVerificationCardState(verificationCardStateEntity);
		LOGGER.info("Updated short Vote Cast Return Code. [verificationCardId: {}]", verificationCardId);
	}

	private String getVerificationCardIdByCredentialId(final String credentialId) {
		validateUUID(credentialId);

		return verificationCardRepository.findByCredentialId(credentialId)
				.orElseThrow(() -> new IllegalStateException(String.format("Verification card not found. [credentialId: %s]", credentialId)))
				.getVerificationCardId();
	}

	@Transactional
	public List<VotingCardDto> searchVerificationCards(final String partialVotingCardId) throws TooManyVerificationCardsException {

		final long matchingVerificationCards = verificationCardRepository.countAllByPartialVotingCardId(
				partialVotingCardId);

		if (matchingVerificationCards > votingCardLimitNumber) {
			throw new TooManyVerificationCardsException(
					String.format("Too many voting cards match the partialId. [limit: %s, found: %s, partialId: %s]", votingCardLimitNumber,
							matchingVerificationCards, partialVotingCardId));
		}

		final List<VerificationCardEntity> searchedVerificationCardsEntity = verificationCardRepository.findAllByContainingPartialId(
				partialVotingCardId);

		final List<String> searchedVotingsIds = searchedVerificationCardsEntity.stream()
				.map(VerificationCardEntity::getVotingCardId).toList();

		final Iterable<VerificationCardStateEntity> searchedState = verificationCardStateRepository.findAllById(searchedVotingsIds);

		return StreamSupport.stream(searchedState.spliterator(), false)
				.map(vcs -> new VotingCardDto(vcs.getVerificationCardId(), vcs.getState(), vcs.getStateDate()))
				.toList();
	}

	@Transactional
	public VotingCardDto blockVerificationCard(final String votingCardId) throws VerificationCardNotFoundException {
		validateUUID(votingCardId);

		final VerificationCardEntity verificationCardEntity = verificationCardRepository.findByVotingCardId(votingCardId).orElseThrow(
				() -> new VerificationCardNotFoundException(String.format("Verification card not found. [votingCardIdSearched: %s]", votingCardId)));

		final VerificationCardStateEntity verificationCardStateEntity = verificationCardStateRepository.findById(
						verificationCardEntity.getVerificationCardId())
				.orElseThrow(
						() -> new VerificationCardNotFoundException(
								String.format("Verification card not found. [votingCardIdSearched: %s]", votingCardId)));

		final VerificationCardState state = verificationCardStateEntity.getState();

		if (state.equals(VerificationCardState.BLOCKED) || state.equals(VerificationCardState.CONFIRMED) || state.equals(
				VerificationCardState.CONFIRMATION_ATTEMPTS_EXCEEDED)) {
			throw new IllegalStateException(String.format(
					"Verification card not blocked. The current state does not allow to block it. [verificationCardId: %s, verificationCardState: %s]",
					votingCardId, state));
		}

		verificationCardStateEntity.setState(VerificationCardState.BLOCKED);
		verificationCardStateEntity.setStateDate(LocalDateTime.now());

		verificationCardStateRepository.save(verificationCardStateEntity);

		return new VotingCardDto(verificationCardEntity.getVotingCardId(),
				verificationCardStateEntity.getState(), verificationCardStateEntity.getStateDate());
	}

	@Transactional
	public List<UsedVotingCardDTO> getUsedVotingCardsByElectionEventId(final String electionEventId) throws TooManyVerificationCardsException {

		validateUUID(electionEventId);

		final long count = verificationCardRepository.countAllUsedByElectionEventId(electionEventId);

		if (count > usedVotingCardLimitNumber) {
			throw new TooManyVerificationCardsException(
					String.format("Too many voting cards match the partialId. [limit: %s, found: %s]", votingCardLimitNumber, count));
		}

		return verificationCardRepository.findAllUsedByElectionEventId(electionEventId);
	}

}
