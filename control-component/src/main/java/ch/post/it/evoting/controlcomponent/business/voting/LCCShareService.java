/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.business.voting;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static com.google.common.base.Preconditions.checkArgument;

import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponent.domain.CcrjReturnCodesKeys;
import ch.post.it.evoting.controlcomponent.domain.PartialChoiceReturnCodeAllowList;
import ch.post.it.evoting.controlcomponent.domain.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.CreateLCCShareAlgorithm;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.CreateLCCShareContext;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.CreateLCCShareInput;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.CreateLCCShareOutput;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.DecryptPCCAlgorithm;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.DecryptPCCContext;
import ch.post.it.evoting.controlcomponent.protocol.voting.sendvote.DecryptPCCInput;
import ch.post.it.evoting.controlcomponent.service.BallotBoxService;
import ch.post.it.evoting.controlcomponent.service.CcrjReturnCodesKeysService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventService;
import ch.post.it.evoting.controlcomponent.service.EncryptedVerifiableVoteService;
import ch.post.it.evoting.controlcomponent.service.IdentifierValidationService;
import ch.post.it.evoting.controlcomponent.service.SetupComponentPublicKeysService;
import ch.post.it.evoting.controlcomponent.service.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.LongChoiceReturnCodesShare;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;

/**
 * Decrypts the partially decrypted encrypted Choice Return Codes and creates the CCR_j long Choice Return Code shares.
 */
@Service
public class LCCShareService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LCCShareService.class);

	private final DecryptPCCAlgorithm decryptPCCAlgorithm;
	private final CreateLCCShareAlgorithm createLCCShareAlgorithm;
	private final CcrjReturnCodesKeysService ccrjReturnCodesKeysService;
	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final ElectionEventService electionEventService;
	private final VerificationCardSetService verificationCardSetService;
	private final IdentifierValidationService identifierValidationService;
	private final BallotBoxService ballotBoxService;

	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	@Value("${nodeID}")
	private int nodeId;

	public LCCShareService(
			final DecryptPCCAlgorithm decryptPCCAlgorithm,
			final CreateLCCShareAlgorithm createLCCShareAlgorithm,
			final CcrjReturnCodesKeysService ccrjReturnCodesKeysService,
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService,
			final ElectionEventService electionEventService,
			final VerificationCardSetService verificationCardSetService,
			final IdentifierValidationService identifierValidationService,
			final BallotBoxService ballotBoxService,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.decryptPCCAlgorithm = decryptPCCAlgorithm;
		this.createLCCShareAlgorithm = createLCCShareAlgorithm;
		this.ccrjReturnCodesKeysService = ccrjReturnCodesKeysService;
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.electionEventService = electionEventService;
		this.verificationCardSetService = verificationCardSetService;
		this.identifierValidationService = identifierValidationService;
		this.ballotBoxService = ballotBoxService;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
	}

	/**
	 * Decrypts the partially decrypted encrypted Choice Return Codes with the DecryptPCC_j algorithm and computes the CCR_j long Choice Return Codes
	 * share with the CreateLCCShare_j algorithm.
	 *
	 * @param controlComponentPartialDecryptPayloads the partially decrypted encrypted node contributions.
	 * @return the Long Choice Return Codes share.
	 */
	LongChoiceReturnCodesShare computeLCCShares(final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads) {
		final ContextIds contextIds = controlComponentPartialDecryptPayloads.get(0).getPartiallyDecryptedEncryptedPCC().contextIds();

		identifierValidationService.validateContextIds(contextIds);
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		checkArgument(controlComponentPartialDecryptPayloads.get(0).getEncryptionGroup().equals(encryptionGroup),
				"The control component partial decrypt payloads do not have the expected encryption group.");

		LOGGER.debug("Starting decryption of the partially decrypted encrypted Choice Return Codes. [contextIds: {}]", contextIds);

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		final PrimesMappingTable primesMappingTable = ballotBoxService.getBallotBoxPrimesMappingTable(verificationCardSetEntity);

		// Decrypt.
		final DecryptPCCContext decryptPCCContext = new DecryptPCCContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setNodeId(nodeId)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setPrimesMappingTable(primesMappingTable)
				.build();

		final DecryptPCCInput decryptPCCInput = buildDecryptPCCInput(controlComponentPartialDecryptPayloads, contextIds);

		final GroupVector<GqElement, GqGroup> decryptedPartialChoiceReturnCodes = decryptPCCAlgorithm.decryptPCC(decryptPCCContext, decryptPCCInput);

		// Create LCC shares.
		final PartialChoiceReturnCodeAllowList allowList = verificationCardSetService.getPartialChoiceReturnCodesAllowList(verificationCardSetId);
		final List<String> blankCorrectnessInformation = primesMappingTableAlgorithms.getBlankCorrectnessInformation(primesMappingTable);
		final CreateLCCShareContext createLCCShareContext = new CreateLCCShareContext(encryptionGroup, nodeId, electionEventId, verificationCardSetId,
				blankCorrectnessInformation, allowList);

		final CcrjReturnCodesKeys ccrjReturnCodesKeys = ccrjReturnCodesKeysService.getCcrjReturnCodesKeys(electionEventId);
		final ZqElement ccrjReturnCodesGenerationSecretKey = ccrjReturnCodesKeys.ccrjReturnCodesGenerationSecretKey();
		final CreateLCCShareInput createLCCShareInput = new CreateLCCShareInput(decryptedPartialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKey,
				verificationCardId);

		final CreateLCCShareOutput createLCCShareOutput = createLCCShareAlgorithm.createLCCShare(createLCCShareContext, createLCCShareInput);

		return new LongChoiceReturnCodesShare(electionEventId, verificationCardSetId, verificationCardId, nodeId,
				createLCCShareOutput.longChoiceReturnCodeShare());
	}

	private DecryptPCCInput buildDecryptPCCInput(final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads,
			final ContextIds contextIds) {
		final String verificationCardId = contextIds.verificationCardId();
		final String electionEventId = contextIds.electionEventId();

		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = controlComponentPartialDecryptPayloads.stream()
				.map(ControlComponentPartialDecryptPayload::getPartiallyDecryptedEncryptedPCC)
				.filter(pcc -> pcc.nodeId() == nodeId)
				.findAny() // Uniqueness ensured by the combined payload.
				.orElseThrow(() -> new IllegalStateException(
						String.format("Missing node contribution. [contextIds: %s, nodeId: %d]", contextIds, nodeId)));
		final GroupVector<GqElement, GqGroup> exponentiatedGammas = partiallyDecryptedEncryptedPCC.exponentiatedGammas();
		final List<PartiallyDecryptedEncryptedPCC> otherPartiallyDecryptedEncryptedPCC = controlComponentPartialDecryptPayloads.stream()
				.map(ControlComponentPartialDecryptPayload::getPartiallyDecryptedEncryptedPCC)
				.filter(pcc -> pcc.nodeId() != nodeId)
				.sorted(Comparator.comparingInt(PartiallyDecryptedEncryptedPCC::nodeId))
				.toList();
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherCcrExponentiatedGammas = otherPartiallyDecryptedEncryptedPCC.stream()
				.map(PartiallyDecryptedEncryptedPCC::exponentiatedGammas)
				.collect(toGroupVector());
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherCcrExponentiationProofs = otherPartiallyDecryptedEncryptedPCC.stream()
				.map(PartiallyDecryptedEncryptedPCC::exponentiationProofs)
				.collect(toGroupVector());

		final EncryptedVerifiableVote encryptedVerifiableVote = encryptedVerifiableVoteService.getEncryptedVerifiableVote(verificationCardId);

		final List<ControlComponentPublicKeys> combinedControlComponentPublicKeys = setupComponentPublicKeysService.getCombinedControlComponentPublicKeys(
				electionEventId);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherCcrjEncryptionPublicKeys = combinedControlComponentPublicKeys.stream()
				.filter(ccpk -> ccpk.nodeId() != nodeId)
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());

		return new DecryptPCCInput.Builder()
				.setVerificationCardId(verificationCardId)
				.setExponentiatedGammaElements(exponentiatedGammas)
				.setOtherCcrExponentiatedGammaElements(otherCcrExponentiatedGammas)
				.setOtherCcrExponentiationProofs(otherCcrExponentiationProofs)
				.setOtherCcrChoiceReturnCodesEncryptionKeys(otherCcrjEncryptionPublicKeys)
				.setEncryptedVote(encryptedVerifiableVote.encryptedVote())
				.setExponentiatedEncryptedVote(encryptedVerifiableVote.exponentiatedEncryptedVote())
				.setEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.encryptedPartialChoiceReturnCodes())
				.build();
	}
}
