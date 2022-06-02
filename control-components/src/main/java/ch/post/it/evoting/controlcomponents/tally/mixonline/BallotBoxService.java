/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.domain.configuration.VerificationCardSetContext;

@Service
public class BallotBoxService {

	private final BallotBoxRepository ballotBoxRepository;
	private final VerificationCardSetService verificationCardSetService;

	public BallotBoxService(final BallotBoxRepository ballotBoxRepository,
			final VerificationCardSetService verificationCardSetService) {
		this.ballotBoxRepository = ballotBoxRepository;
		this.verificationCardSetService = verificationCardSetService;
	}

	@Transactional
	public BallotBoxEntity save(final String ballotBoxId, final String verificationCardSetId, final boolean testBallotBox,
			final int numberOfWriteInsPlusOne) {
		validateUUID(ballotBoxId);
		validateUUID(verificationCardSetId);
		checkArgument(numberOfWriteInsPlusOne > 0);

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(
				verificationCardSetId);
		final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity(ballotBoxId, verificationCardSetEntity, testBallotBox, numberOfWriteInsPlusOne);
		return ballotBoxRepository.save(ballotBoxEntity);
	}

	@Transactional
	public List<BallotBoxEntity> saveFromContexts(final List<VerificationCardSetContext> verificationCardSetContexts) {
		checkNotNull(verificationCardSetContexts);

		final List<BallotBoxEntity> ballotBoxEntities = verificationCardSetContexts.stream()
				.map(verificationCardSetContext -> {
					final String verificationCardSetId = verificationCardSetContext.getVerificationCardSetId();
					final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(
							verificationCardSetId);

					return new BallotBoxEntity(verificationCardSetContext.getBallotBoxId(), verificationCardSetEntity,
							verificationCardSetContext.getTestBallotBox(), verificationCardSetContext.getNumberOfWriteInFields() + 1);
				}).toList();

		return Lists.newArrayList(ballotBoxRepository.saveAll(ballotBoxEntities));
	}

	@Transactional
	public boolean exists(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		return ballotBoxRepository.existsByBallotBoxId(ballotBoxId);
	}

	@Transactional
	public BallotBoxEntity getBallotBox(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		return ballotBoxRepository.findByBallotBoxId(ballotBoxId)
				.orElseThrow(() -> new IllegalStateException(String.format("Ballot box not found. [ballotBoxId: %s]", ballotBoxId)));
	}

	@Transactional
	public BallotBoxEntity getBallotBox(final VerificationCardSetEntity verificationCardSetEntity) {
		checkNotNull(verificationCardSetEntity);
		return ballotBoxRepository.findByVerificationCardSetEntity(verificationCardSetEntity)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Ballot box not found. [verificationCardSetId: %s]", verificationCardSetEntity.getVerificationCardSetId())));
	}

	@Transactional
	public boolean isMixed(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final BallotBoxEntity ballotBoxEntity = getBallotBox(ballotBoxId);
		return ballotBoxEntity.isMixed();
	}

	@Transactional
	public BallotBoxEntity setMixed(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final BallotBoxEntity ballotBoxEntity = getBallotBox(ballotBoxId);
		ballotBoxEntity.setMixed(true);

		return ballotBoxRepository.save(ballotBoxEntity);
	}
}
