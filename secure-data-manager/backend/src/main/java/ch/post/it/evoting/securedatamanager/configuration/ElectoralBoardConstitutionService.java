/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.securedatamanager.configuration.setuptally.SetupTallyEBService;
import ch.post.it.evoting.securedatamanager.configuration.setuptally.SetupTallyEBService.SetupTallyEBInput;
import ch.post.it.evoting.securedatamanager.configuration.setuptally.SetupTallyEBService.SetupTallyEBOutput;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.GenerateVerificationCardSetKeysService;

@Service
public class ElectoralBoardConstitutionService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardConstitutionService.class);
	private static final int MAX_WRITE_INS_IN_ALL_VERIFICATION_CARD_SETS = 0;

	private final ControlComponentPublicKeysService controlComponentPublicKeysService;
	private final GenerateVerificationCardSetKeysService generateVerificationCardSetKeysService;
	private final SetupTallyEBService setupTallyEBService;
	private final ElectoralBoardPersistenceService electoralBoardPersistenceService;

	public ElectoralBoardConstitutionService(final ControlComponentPublicKeysService controlComponentPublicKeysService,
			final GenerateVerificationCardSetKeysService generateVerificationCardSetKeysService, final SetupTallyEBService setupTallyEBService,
			final ElectoralBoardPersistenceService electoralBoardPersistenceService) {
		this.controlComponentPublicKeysService = controlComponentPublicKeysService;
		this.generateVerificationCardSetKeysService = generateVerificationCardSetKeysService;
		this.setupTallyEBService = setupTallyEBService;
		this.electoralBoardPersistenceService = electoralBoardPersistenceService;
	}

	/**
	 * Constitutes the electoral board.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws FailedValidationException if the election event id is invalid.
	 */
	public void constitute(final String electionEventId) {
		validateUUID(electionEventId);

		final List<ControlComponentPublicKeys> controlComponentPublicKeys = controlComponentPublicKeysService.load(electionEventId);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrjChoiceReturnCodesEncryptionPublicKeys = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcrChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey =
				generateVerificationCardSetKeysService.genVerCardSetKeys(ccrjChoiceReturnCodesEncryptionPublicKeys);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey)
				.collect(GroupVector.toGroupVector());

		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> schnorrProofs = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getSchnorrProofs)
				.collect(GroupVector.toGroupVector());

		final SetupTallyEBOutput setupTallyEBOutput =
				setupTallyEBService.setupTallyEB(
						new SetupTallyEBInput(ccmElectionPublicKeys, schnorrProofs, MAX_WRITE_INS_IN_ALL_VERIFICATION_CARD_SETS), electionEventId);

		final ElGamalMultiRecipientPublicKey electionPublicKey = setupTallyEBOutput.getElectionPublicKey();
		final ElGamalMultiRecipientKeyPair electoralBoardKeyPair = setupTallyEBOutput.getElectoralBoardKeyPair();

		electoralBoardPersistenceService.persist(electionEventId, controlComponentPublicKeys, choiceReturnCodesEncryptionPublicKey, electionPublicKey,
				electoralBoardKeyPair);

		LOGGER.info("Electoral board successfully constituted and persisted. [electionEventId: {}]", electionEventId);
	}

}
