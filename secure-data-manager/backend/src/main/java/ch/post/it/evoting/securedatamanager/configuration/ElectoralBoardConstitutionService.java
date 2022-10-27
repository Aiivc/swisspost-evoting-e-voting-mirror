/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.securedatamanager.configuration.setuptally.SetupTallyEBAlgorithm;
import ch.post.it.evoting.securedatamanager.configuration.setuptally.SetupTallyEBInput;
import ch.post.it.evoting.securedatamanager.configuration.setuptally.SetupTallyEBOutput;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.BallotConfigService;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.GenVerCardSetKeysAlgorithm;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.SetupComponentVerificationCardKeystoresPayloadGenerationService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

@Service
@ConditionalOnProperty("role.isConfig")
public class ElectoralBoardConstitutionService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardConstitutionService.class);
	private final ControlComponentPublicKeysConfigService controlComponentPublicKeysConfigService;
	private final GenVerCardSetKeysAlgorithm genVerCardSetKeysAlgorithm;
	private final SetupTallyEBAlgorithm setupTallyEBAlgorithm;
	private final ElectoralBoardPersistenceService electoralBoardPersistenceService;
	private final SetupComponentVerificationCardKeystoresPayloadGenerationService setupComponentVerificationCardKeystoresPayloadGenerationService;
	private final VotingCardSetRepository votingCardSetRepository;
	private final BallotBoxRepository ballotBoxRepository;
	private final BallotConfigService ballotConfigService;

	public ElectoralBoardConstitutionService(
			final ControlComponentPublicKeysConfigService controlComponentPublicKeysConfigService,
			final GenVerCardSetKeysAlgorithm genVerCardSetKeysAlgorithm,
			final SetupTallyEBAlgorithm setupTallyEBAlgorithm,
			final ElectoralBoardPersistenceService electoralBoardPersistenceService,
			final SetupComponentVerificationCardKeystoresPayloadGenerationService setupComponentVerificationCardKeystoresPayloadGenerationService,
			final VotingCardSetRepository votingCardSetRepository,
			final BallotBoxRepository ballotBoxRepository,
			final BallotConfigService ballotConfigService) {
		this.controlComponentPublicKeysConfigService = controlComponentPublicKeysConfigService;
		this.genVerCardSetKeysAlgorithm = genVerCardSetKeysAlgorithm;
		this.setupTallyEBAlgorithm = setupTallyEBAlgorithm;
		this.electoralBoardPersistenceService = electoralBoardPersistenceService;
		this.setupComponentVerificationCardKeystoresPayloadGenerationService = setupComponentVerificationCardKeystoresPayloadGenerationService;
		this.votingCardSetRepository = votingCardSetRepository;
		this.ballotBoxRepository = ballotBoxRepository;
		this.ballotConfigService = ballotConfigService;
	}

	/**
	 * Constitutes the electoral board.
	 *
	 * @param electionEventId                the election event id. Must be non-null and a valid UUID.
	 * @param electoralBoardMembersPasswords the passwords of the electoral board members. Must be non-null and a valid EBPassword.
	 * @param electoralBoardMembersHashes    the hashes of the electoral board members' passwords. Must be non-null.
	 * @throws FailedValidationException if the election event id is invalid.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws IllegalStateException     if any hash is empty.
	 */
	public void constitute(final String electionEventId, final List<char[]> electoralBoardMembersPasswords,
			final List<byte[]> electoralBoardMembersHashes) {
		validateUUID(electionEventId);
		checkNotNull(electoralBoardMembersPasswords);
		electoralBoardMembersPasswords.forEach(Preconditions::checkNotNull);
		final List<char[]> passwords = electoralBoardMembersPasswords.stream().map(char[]::clone).toList();
		passwords.forEach(Preconditions::checkNotNull);
		checkArgument(passwords.size() >= 2);
		// Wipe the passwords after usage
		electoralBoardMembersPasswords.forEach(pw -> Arrays.fill(pw, '0'));

		checkNotNull(electoralBoardMembersHashes);
		electoralBoardMembersHashes.forEach(Preconditions::checkNotNull);
		final List<byte[]> passwordHashes = checkNotNull(electoralBoardMembersHashes).stream().map(byte[]::clone).toList();
		passwordHashes.forEach(Preconditions::checkNotNull);
		passwordHashes.forEach(hash -> checkArgument(hash.length > 0));

		checkArgument(passwords.size() == passwordHashes.size());

		final List<ControlComponentPublicKeys> controlComponentPublicKeys = controlComponentPublicKeysConfigService.load(electionEventId);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrjChoiceReturnCodesEncryptionPublicKeys = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());

		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccrjSchnorrProofs = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccrjSchnorrProofs)
				.collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey =
				genVerCardSetKeysAlgorithm.genVerCardSetKeys(electionEventId, ccrjChoiceReturnCodesEncryptionPublicKeys, ccrjSchnorrProofs);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());

		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccmjSchnorrProofs = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccmjSchnorrProofs)
				.collect(GroupVector.toGroupVector());

		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIds(electionEventId);
		final List<CombinedCorrectnessInformation> combinedCorrectnessInformations = votingCardSetIds.stream()
				.map(votingCardSetId -> {
					final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);
					final String ballotId = ballotBoxRepository.getBallotId(ballotBoxId);
					final Ballot ballot = ballotConfigService.getBallot(electionEventId, ballotId);
					return new CombinedCorrectnessInformation(ballot);
				})
				.toList();
		final int maximumNumberOfWriteIns = combinedCorrectnessInformations.stream()
				.mapToInt(CombinedCorrectnessInformation::getTotalNumberOfWriteInOptions)
				.max()
				.orElseThrow(IllegalArgumentException::new);

		final SetupTallyEBOutput setupTallyEBOutput =
				setupTallyEBAlgorithm.setupTallyEB(
						new SetupTallyEBInput(ccmElectionPublicKeys, ccmjSchnorrProofs, maximumNumberOfWriteIns, passwords), electionEventId);

		final ElGamalMultiRecipientPublicKey electionPublicKey = setupTallyEBOutput.getElectionPublicKey();
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = setupTallyEBOutput.getElectoralBoardPublicKey();
		final GroupVector<SchnorrProof, ZqGroup> electoralBoardSchnorrProofs = setupTallyEBOutput.getElectoralBoardSchnorrProofs();

		electoralBoardPersistenceService.persist(electionEventId, controlComponentPublicKeys, choiceReturnCodesEncryptionPublicKey, electionPublicKey,
				electoralBoardPublicKey, electoralBoardSchnorrProofs, passwordHashes);

		LOGGER.info("Electoral board successfully constituted and persisted. [electionEventId: {}]", electionEventId);

		setupComponentVerificationCardKeystoresPayloadGenerationService.generate(electionEventId, choiceReturnCodesEncryptionPublicKey,
				electionPublicKey);

		LOGGER.info("Successfully generated and persisted setup component verification card keystores payloads. [electionEventId: {}]",
				electionEventId);
	}

}
