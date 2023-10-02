/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;

@Service
public class BallotBoxService {

	private final ObjectMapper objectMapper;
	private final BallotBoxRepository ballotBoxRepository;
	private final VerificationCardSetService verificationCardSetService;

	public BallotBoxService(final ObjectMapper objectMapper, final BallotBoxRepository ballotBoxRepository,
			final VerificationCardSetService verificationCardSetService) {
		this.objectMapper = objectMapper;
		this.ballotBoxRepository = ballotBoxRepository;
		this.verificationCardSetService = verificationCardSetService;
	}

	@Transactional
	public BallotBoxEntity save(final String ballotBoxId, final String verificationCardSetId, final boolean testBallotBox,
			final int numberOfWriteInsPlusOne, final int numberOfVotingCards, final int gracePeriod, final PrimesMappingTable primesMappingTable,
			final List<String> ciSelections, final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions) {
		validateUUID(ballotBoxId);
		validateUUID(verificationCardSetId);
		checkArgument(numberOfWriteInsPlusOne > 0);
		checkArgument(numberOfVotingCards > 0);
		checkArgument(gracePeriod > 0);
		checkNotNull(primesMappingTable);
		checkNotNull(ciSelections);
		checkNotNull(listOfWriteInOptions);
		checkArgument(!ciSelections.isEmpty(), "The ci selections must not be empty.");
		final List<String> ciVotingOptions = primesMappingTable.getCiVotingOptions();
		checkArgument(ciSelections.size() < ciVotingOptions.size(),
				"The size of ci selections must be strictly smaller than the size of the primes mapping table. [ciSelections: %s, primesMappingTable: %s]",
				ciSelections.size(), ciVotingOptions.size());
		checkArgument(ciSelections.stream().parallel().allMatch(ciVotingOptions::contains),
				"Each ci selection must be part of the primes mapping table.");

		final byte[] listOfWriteInOptionsBytes = serialize(verificationCardSetId, listOfWriteInOptions, "list of write in options");

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity.Builder()
				.setBallotBoxId(ballotBoxId)
				.setVerificationCardSetEntity(verificationCardSetEntity)
				.setTestBallotBox(testBallotBox)
				.setNumberOfWriteInsPlusOne(numberOfWriteInsPlusOne)
				.setNumberOfVotingCards(numberOfVotingCards)
				.setGracePeriod(gracePeriod)
				.setPrimesMappingTable(primesMappingTable)
				.setCiSelections(List.copyOf(ciSelections))
				.setListOfWriteInOptions(listOfWriteInOptionsBytes).build();

		return ballotBoxRepository.save(ballotBoxEntity);
	}

	@Transactional
	public List<BallotBoxEntity> saveFromContexts(final List<VerificationCardSetContext> verificationCardSetContexts) {
		checkNotNull(verificationCardSetContexts);

		final List<BallotBoxEntity> ballotBoxEntities = verificationCardSetContexts.stream()
				.map(verificationCardSetContext -> {
					final String verificationCardSetId = verificationCardSetContext.verificationCardSetId();
					final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(
							verificationCardSetId);

					final byte[] listOfWriteInOptionsBytes = serialize(verificationCardSetId, verificationCardSetContext.listOfWriteInOptions(),
							"list of write in options");

					return new BallotBoxEntity.Builder()
							.setBallotBoxId(verificationCardSetContext.ballotBoxId())
							.setVerificationCardSetEntity(verificationCardSetEntity)
							.setTestBallotBox(verificationCardSetContext.testBallotBox())
							.setNumberOfWriteInsPlusOne(verificationCardSetContext.getNumberOfWriteIns() + 1)
							.setNumberOfVotingCards(verificationCardSetContext.numberOfVotingCards())
							.setGracePeriod(verificationCardSetContext.gracePeriod())
							.setPrimesMappingTable(verificationCardSetContext.primesMappingTable())
							.setCiSelections(verificationCardSetContext.ciSelections())
							.setListOfWriteInOptions(listOfWriteInOptionsBytes)
							.build();
				}).toList();

		return Lists.newArrayList(ballotBoxRepository.saveAll(ballotBoxEntities));
	}

	@Transactional
	public boolean existsForElectionEventId(final String ballotBoxId, final String electionEventId) {
		validateUUID(ballotBoxId);
		validateUUID(electionEventId);

		if (!ballotBoxRepository.existsByBallotBoxId(ballotBoxId)) {
			return false;
		}
		final String ballotBoxElectionEventId = getBallotBox(ballotBoxId).getVerificationCardSetEntity().getElectionEventEntity()
				.getElectionEventId();
		return electionEventId.equals(ballotBoxElectionEventId);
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

	@Transactional
	public PrimesMappingTable getBallotBoxPrimesMappingTable(final VerificationCardSetEntity verificationCardSetEntity) {
		checkNotNull(verificationCardSetEntity);
		final BallotBoxEntity ballotBoxEntity = getBallotBox(verificationCardSetEntity);
		return ballotBoxEntity.getPrimesMappingTable();
	}

	private <T> byte[] serialize(final String verificationCardSetId, final T object, final String objectDescription) {
		try {
			return objectMapper.writeValueAsBytes(object);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize %s. [verificationCardSetId: %s]", objectDescription, verificationCardSetId), e);
		}
	}

}
