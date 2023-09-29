/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import java.security.SignatureException;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.internal.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.utils.KeyDerivationFactory;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.votingserver.orchestrator.OrchestratorFacade;
import ch.post.it.evoting.votingserver.processor.ElectionEventEntity;
import ch.post.it.evoting.votingserver.processor.ElectionEventRepository;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.ReturnCodesMappingTableRepository;
import ch.post.it.evoting.votingserver.processor.ReturnCodesMappingTableService;
import ch.post.it.evoting.votingserver.processor.VerificationCardEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardRepository;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetRepository;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetService;
import ch.post.it.evoting.votingserver.processor.VerificationCardStateEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardStateRepository;
import ch.post.it.evoting.votingserver.processor.VerificationCardStateService;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTableSupplier;

class VoteCastReturnCodeServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();

	private static VoteCastReturnCodeService voteCastReturnCodeService;
	private static OrchestratorFacade orchestratorFacade;
	private static SignatureKeystoreService<Alias> signatureKeystoreService;
	private static ElectionEventRepository electionEventRepository;
	private static VerificationCardRepository verificationCardRepository;
	private static VerificationCardService verificationCardService;
	private static ReturnCodesMappingTableRepository returnCodesMappingTableRepository;

	private ContextIds contextIds;
	private GqElement confirmationKey;

	@BeforeAll
	static void setupAll() {
		orchestratorFacade = mock(OrchestratorFacade.class);
		final ExtractVCCAlgorithm extractVCCAlgorithm = new ExtractVCCAlgorithm(HashFactory.createHash(), SymmetricFactory.createSymmetric(),
				KeyDerivationFactory.createKeyDerivation());
		electionEventRepository = mock(ElectionEventRepository.class);
		final ElectionEventService electionEventService = new ElectionEventService(electionEventRepository);
		verificationCardRepository = mock(VerificationCardRepository.class);
		VerificationCardStateRepository verificationCardStateRepository = mock(VerificationCardStateRepository.class);
		final VerificationCardStateService verificationCardStateService = new VerificationCardStateService(verificationCardStateRepository);
		verificationCardService = new VerificationCardService(verificationCardRepository, verificationCardStateService,
				5);
		signatureKeystoreService = mock(SignatureKeystoreService.class);
		final VerificationCardSetRepository verificationCardSetRepository = mock(VerificationCardSetRepository.class);
		final VerificationCardSetService verificationCardSetService = new VerificationCardSetService(DomainObjectMapper.getNewInstance(),
				electionEventService, verificationCardSetRepository);
		returnCodesMappingTableRepository = mock(ReturnCodesMappingTableRepository.class);
		final ReturnCodesMappingTableService returnCodesMappingTableService = new ReturnCodesMappingTableService(verificationCardSetService,
				returnCodesMappingTableRepository, 10);
		final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier = new ReturnCodesMappingTableSupplier(returnCodesMappingTableService);
		voteCastReturnCodeService = new VoteCastReturnCodeService(orchestratorFacade, extractVCCAlgorithm, electionEventService,
				verificationCardService, signatureKeystoreService, returnCodesMappingTableSupplier);
	}

	@BeforeEach
	void setup() {
		reset(orchestratorFacade, electionEventRepository, verificationCardRepository, signatureKeystoreService, returnCodesMappingTableRepository);
		final String electionEventId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String verificationCardSetId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String verificationCardId = RANDOM.genRandomBase16String(ID_LENGTH);
		contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		final GqGroup encryptionGroup = GroupTestData.getGqGroup();
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		confirmationKey = gqGroupGenerator.genNonIdentityMember();

		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionGroup);
		doReturn(Optional.of(electionEventEntity)).when(electionEventRepository).findById(electionEventId);

		final VerificationCardStateEntity verificationCardStateEntity = new VerificationCardStateEntity(verificationCardId);

		final String votingCardSetId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String ballotBoxId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String ballotId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String credentialId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String votingCardId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String baseAuthenticationChallenge = RANDOM.genRandomBase64String(44);
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity();
		final SetupComponentVoterAuthenticationData voterAuthenticationData = new SetupComponentVoterAuthenticationData(electionEventId,
				verificationCardSetId, votingCardSetId, ballotBoxId, ballotId, verificationCardId, votingCardId, credentialId,
				baseAuthenticationChallenge);
		final VerificationCardEntity verificationCardEntity = new VerificationCardEntity(verificationCardId, verificationCardSetEntity, credentialId,
				votingCardId, voterAuthenticationData, verificationCardStateEntity);
		doReturn(Optional.of(verificationCardEntity)).when(verificationCardRepository).findById(verificationCardId);
	}

	@Test
	@DisplayName("with null arguments throws a NullPointerException")
	void retrieveShortVoteCastCodeWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> voteCastReturnCodeService.retrieveShortVoteCastCode(null, confirmationKey));
		assertThrows(NullPointerException.class, () -> voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds, null));
	}

	@Test
	@DisplayName("with confirmationKey from different group than encryptionGroup throws an IllegalArgumentException")
	void retrieveShortVoteCastCodeWithConfirmationKeyFromBadGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(confirmationKey.getGroup());
		final GqElement badConfirmationKey = new GqGroupGenerator(differentGqGroup).genNonIdentityMember();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds, badConfirmationKey));
		final String expectedErrorMessage = String.format("The encryption group does not match the confirmation key's group. [contextIds: %s]",
				contextIds);
		assertEquals(expectedErrorMessage, exception.getMessage());
	}

	@Test
	@DisplayName("when retrieving ControlComponentlVCCSharePayloads with a null signature throws an IllegalStateException")
	void retrieveShortVoteCastCodeWhenRetrievingControlComponentlVCCSharePayloadWithNullSignatureThrows() {
		final GqGroup encryptionGroup = confirmationKey.getGroup();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload1 = new ControlComponentlVCCSharePayload(encryptionGroup,
				electionEventId, verificationCardSetId, verificationCardId, 1, new ConfirmationKey(contextIds, confirmationKey), false);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload2 = new ControlComponentlVCCSharePayload(encryptionGroup,
				electionEventId, verificationCardSetId, verificationCardId, 2, new ConfirmationKey(contextIds, confirmationKey), false);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload3 = new ControlComponentlVCCSharePayload(encryptionGroup,
				electionEventId, verificationCardSetId, verificationCardId, 3, new ConfirmationKey(contextIds, confirmationKey), false);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload4 = new ControlComponentlVCCSharePayload(encryptionGroup,
				electionEventId, verificationCardSetId, verificationCardId, 4, new ConfirmationKey(contextIds, confirmationKey), false);
		final List<ControlComponentlVCCSharePayload> longVoteCastReturnCodesContributions = List.of(controlComponentlVCCSharePayload1,
				controlComponentlVCCSharePayload2, controlComponentlVCCSharePayload3, controlComponentlVCCSharePayload4);

		when(orchestratorFacade.getLongVoteCastReturnCodesContributions(contextIds, confirmationKey)).thenReturn(
				longVoteCastReturnCodesContributions);

		final List<String> shortChoiceReturnCodes = RANDOM.genUniqueDecimalStrings(4, 5);
		verificationCardService.saveSentState(verificationCardId, shortChoiceReturnCodes);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds, confirmationKey));
		final String expectedErrorMessage = String.format(
				"The signature of the Control Component lVCC Share payload is null. [nodeId: %s, contextIds: %s]", 1,
				contextIds);
		assertEquals(expectedErrorMessage, exception.getMessage());
	}

	@Test
	@DisplayName("with invalid payload signatures throws an InvalidPayloadSignatureException")
	void retrieveShortVoteCastCodeWithInvalidSignaturesThrows() {
		final GqGroup encryptionGroup = confirmationKey.getGroup();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof1 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare1 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 1, gqGroupGenerator.genMember(), exponentiationProof1);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload1 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 1, encryptionGroup, longVoteCastReturnCodesShare1, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final ExponentiationProof exponentiationProof2 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare2 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 2, gqGroupGenerator.genMember(), exponentiationProof2);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload2 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 2, encryptionGroup, longVoteCastReturnCodesShare2, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final ExponentiationProof exponentiationProof3 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare3 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 3, gqGroupGenerator.genMember(), exponentiationProof3);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload3 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 3, encryptionGroup, longVoteCastReturnCodesShare3, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final ExponentiationProof exponentiationProof4 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare4 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 4, gqGroupGenerator.genMember(), exponentiationProof4);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload4 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 4, encryptionGroup, longVoteCastReturnCodesShare4, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final List<ControlComponentlVCCSharePayload> longVoteCastReturnCodesContributions = List.of(controlComponentlVCCSharePayload1,
				controlComponentlVCCSharePayload2, controlComponentlVCCSharePayload3, controlComponentlVCCSharePayload4);

		when(orchestratorFacade.getLongVoteCastReturnCodesContributions(contextIds, confirmationKey)).thenReturn(
				longVoteCastReturnCodesContributions);

		final List<String> shortChoiceReturnCodes = RANDOM.genUniqueDecimalStrings(4, 5);
		verificationCardService.saveSentState(verificationCardId, shortChoiceReturnCodes);
		final InvalidPayloadSignatureException exception = assertThrows(InvalidPayloadSignatureException.class,
				() -> voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds, confirmationKey));
		final String expectedErrorMessage = String.format("Signature of payload %s is invalid. [nodeId: %s, contextIds: %s]",
				ControlComponentlVCCSharePayload.class.getSimpleName(), 1, contextIds);
		assertEquals(expectedErrorMessage, exception.getMessage());
	}

	@Test
	@DisplayName("when Encrypted short Vote Cast Return Code not found then throws an IllegalStateException")
	void retrieveShortVoteCastCodeWhenEncryptedShortVoteCastReturnCodeNotFoundThrows() throws SignatureException {
		final GqGroup encryptionGroup = confirmationKey.getGroup();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof1 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare1 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 1, gqGroupGenerator.genMember(), exponentiationProof1);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload1 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 1, encryptionGroup, longVoteCastReturnCodesShare1, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final ExponentiationProof exponentiationProof2 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare2 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 2, gqGroupGenerator.genMember(), exponentiationProof2);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload2 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 2, encryptionGroup, longVoteCastReturnCodesShare2, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final ExponentiationProof exponentiationProof3 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare3 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 3, gqGroupGenerator.genMember(), exponentiationProof3);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload3 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 3, encryptionGroup, longVoteCastReturnCodesShare3, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final ExponentiationProof exponentiationProof4 = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare4 = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, 4, gqGroupGenerator.genMember(), exponentiationProof4);
		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload4 = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, 4, encryptionGroup, longVoteCastReturnCodesShare4, true,
				new ConfirmationKey(contextIds, confirmationKey), new CryptoPrimitivesSignature(new byte[] {}));
		final List<ControlComponentlVCCSharePayload> longVoteCastReturnCodesContributions = List.of(controlComponentlVCCSharePayload1,
				controlComponentlVCCSharePayload2, controlComponentlVCCSharePayload3, controlComponentlVCCSharePayload4);

		when(orchestratorFacade.getLongVoteCastReturnCodesContributions(contextIds, confirmationKey)).thenReturn(
				longVoteCastReturnCodesContributions);

		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);

		doReturn(Optional.empty()).when(returnCodesMappingTableRepository).findByHashedLongReturnCode(eq(verificationCardSetId), anyString());

		final List<String> shortChoiceReturnCodes = RANDOM.genUniqueDecimalStrings(4, 5);
		verificationCardService.saveSentState(verificationCardId, shortChoiceReturnCodes);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds, confirmationKey));
		final String expectedErrorMessage = String.format(
				"Encrypted short Vote Cast Return Code not found in CMtable. [electionEventId: %s, verificationCardId: %s]", electionEventId,
				verificationCardId);
		assertEquals(expectedErrorMessage, exception.getMessage());
	}
}
