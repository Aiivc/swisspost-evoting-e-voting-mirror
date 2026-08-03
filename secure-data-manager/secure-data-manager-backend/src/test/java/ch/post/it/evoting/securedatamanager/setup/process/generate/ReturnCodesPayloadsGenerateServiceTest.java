/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generate;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_CHOICE_RETURN_CODE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_VOTE_CAST_RETURN_CODE_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.SignatureException;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.configuration.AbstentionChoiceReturnCodeToPresentationGroup;
import ch.post.it.evoting.domain.configuration.VoterReturnCodes;
import ch.post.it.evoting.domain.configuration.VoterReturnCodesPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;

@DisplayName("ReturnCodesPayloadsGenerateService")
class ReturnCodesPayloadsGenerateServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final UUIDGenerator UUID_GENERATOR = UUIDGenerator.getInstance();

	private static PrimesMappingTableAlgorithms primesMappingTableAlgorithms;
	private static String electionEventId;
	private static String verificationCardSetId;
	private static PrimesMappingTable primesMappingTable;
	private static ImmutableList<String> expectedAbstentionGroupIdentifiers;
	private static int numberOfVoters;
	private static int numberOfVotingOptions;

	private static VerificationCardSetDataGenerationService verificationCardSetDataGenerationService;
	private static ReturnCodesPayloadsPersistenceService returnCodesPayloadsPersistenceService;
	private static ReturnCodesPayloadsGenerateService returnCodesPayloadsGenerateService;

	@BeforeAll
	static void setUpAll() {
		final ElectionEventContextPayloadGenerator payloadGenerator = new ElectionEventContextPayloadGenerator();
		final ElectionEventContextPayload electionEventContextPayload = payloadGenerator.generate();
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		electionEventId = electionEventContext.electionEventId();

		final ImmutableList<VerificationCardSetContext> verificationCardSetContexts = electionEventContext.verificationCardSetContexts();
		assertTrue(verificationCardSetContexts.size() >= 2,
				"This test requires an election event with at least two verification card sets to exercise the fix.");

		final VerificationCardSetContext targetContext = verificationCardSetContexts.get(1);
		verificationCardSetId = targetContext.getVerificationCardSetId();
		primesMappingTable = targetContext.getPrimesMappingTable();

		primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
		expectedAbstentionGroupIdentifiers = targetContext.getElectoralModelContext()
				.presentationGroupsVector().values().stream()
				.distinct()
				.flatMap(pg -> primesMappingTableAlgorithms.getAbstentionActualVotingOptions(primesMappingTable, pg).stream())
				.map(ActualVotingOption::getFirstIdentifier)
				.distinct()
				.collect(toImmutableList());

		numberOfVoters = verificationCardSetContexts.size() + 3;
		numberOfVotingOptions = primesMappingTable.getNumberOfVotingOptions();

		final ElectionEventContextPayloadService electionEventContextPayloadService = mock(ElectionEventContextPayloadService.class);
		when(electionEventContextPayloadService.load(electionEventId)).thenReturn(electionEventContextPayload);
		when(electionEventContextPayloadService.loadPrimesMappingTable(electionEventId, verificationCardSetId)).thenReturn(primesMappingTable);

		verificationCardSetDataGenerationService = mock(VerificationCardSetDataGenerationService.class);
		final VerificationCardSetService verificationCardSetService = mock(VerificationCardSetService.class);
		returnCodesPayloadsPersistenceService = mock(ReturnCodesPayloadsPersistenceService.class);

		@SuppressWarnings("unchecked")
		final SignatureKeystore<Alias> mockedSignatureKeystoreService = mock(SignatureKeystore.class);
		try {
			when(mockedSignatureKeystoreService.generateSignature(any(), any())).thenReturn(ImmutableByteArray.of((byte) 1, (byte) 2, (byte) 3));
		} catch (final SignatureException e) {
			throw new IllegalStateException(e);
		}

		returnCodesPayloadsGenerateService = new ReturnCodesPayloadsGenerateService(
				mockedSignatureKeystoreService,
				verificationCardSetService,
				primesMappingTableAlgorithms,
				electionEventContextPayloadService,
				returnCodesPayloadsPersistenceService,
				verificationCardSetDataGenerationService,
				1000);
	}

	@BeforeEach
	void setUp() {
		final ImmutableList<String> verificationCardIds = Stream.generate(UUID_GENERATOR::generate)
				.limit(numberOfVoters)
				.collect(toImmutableList());
		final ImmutableList<String> shortVoteCastReturnCodes = RANDOM.genUniqueDecimalStrings(SHORT_VOTE_CAST_RETURN_CODE_LENGTH, numberOfVoters);
		final ImmutableList<String> longVoteCastReturnCodesAllowList = IntStream.range(0, numberOfVoters)
				.mapToObj(i -> RANDOM.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance()))
				.collect(toImmutableList());
		final ImmutableList<ImmutableList<String>> shortChoiceReturnCodes = IntStream.range(0, numberOfVoters)
				.mapToObj(i -> RANDOM.genUniqueDecimalStrings(SHORT_CHOICE_RETURN_CODE_LENGTH, numberOfVotingOptions))
				.collect(toImmutableList());
		final ImmutableList<ImmutableList<String>> abstentionChoiceReturnCodes = IntStream.range(0, numberOfVoters)
				.mapToObj(i -> ImmutableList.<String>emptyList())
				.collect(toImmutableList());

		final ReturnCodesGenerationOutput returnCodesGenerationOutput = new ReturnCodesGenerationOutput.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardIds(verificationCardIds)
				.setShortVoteCastReturnCodes(shortVoteCastReturnCodes)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
				.setReturnCodesMappingTable(ImmutableMap.from(
						new TreeMap<>(Map.of(
								RANDOM.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance()),
								RANDOM.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance())))))
				.setShortChoiceReturnCodes(shortChoiceReturnCodes)
				.setAbstentionChoiceReturnCodes(abstentionChoiceReturnCodes)
				.build();

		when(verificationCardSetDataGenerationService.generate(electionEventId, verificationCardSetId)).thenReturn(returnCodesGenerationOutput);
	}

	@Test
	@DisplayName("generate is called for an election event with multiple verification card sets")
	void generateWithMultipleVerificationCardSetsUsesTheCorrectContextForEveryVoter() {
		assertDoesNotThrow(() -> returnCodesPayloadsGenerateService.generate(electionEventId, verificationCardSetId));

		final ArgumentCaptor<VoterReturnCodesPayload> voterReturnCodesPayloadCaptor = ArgumentCaptor.forClass(VoterReturnCodesPayload.class);
		verify(returnCodesPayloadsPersistenceService)
				.save(eq(electionEventId), eq(verificationCardSetId), any(), voterReturnCodesPayloadCaptor.capture(), any());

		final VoterReturnCodesPayload voterReturnCodesPayload = voterReturnCodesPayloadCaptor.getValue();
		assertEquals(numberOfVoters, voterReturnCodesPayload.voterReturnCodes().size());

		// Every voter must be mapped using the abstention group identifiers of the correct (targeted) verification card set context, in the
		// correct order, regardless of the voter's position in the list.
		for (final VoterReturnCodes voterReturnCodes : voterReturnCodesPayload.voterReturnCodes()) {
			final ImmutableList<String> actualIdentifiers = voterReturnCodes.abstentionChoiceReturnCodeToPresentationGroups().stream()
					.map(AbstentionChoiceReturnCodeToPresentationGroup::presentationGroupIdentifier)
					.collect(toImmutableList());
			assertEquals(expectedAbstentionGroupIdentifiers, actualIdentifiers);
		}
	}

}
