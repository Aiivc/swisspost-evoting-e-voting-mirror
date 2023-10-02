/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.tally.mixonline;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Streams;

import ch.post.it.evoting.controlcomponent.ElectionContextService;
import ch.post.it.evoting.controlcomponent.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.ElectionEventService;
import ch.post.it.evoting.controlcomponent.EncryptedVerifiableVoteService;
import ch.post.it.evoting.controlcomponent.MessageBrokerIntegrationTestBase;
import ch.post.it.evoting.controlcomponent.SetupComponentPublicKeysService;
import ch.post.it.evoting.controlcomponent.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponent.VerificationCard;
import ch.post.it.evoting.controlcomponent.VerificationCardService;
import ch.post.it.evoting.controlcomponent.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;

public class MixDecryptProcessorTestBase extends MessageBrokerIntegrationTestBase {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptProcessorTestBase.class);

	private static final Map<Integer, MixDecryptResponse> responseMessages = new HashMap<>();
	private static final Random random = RandomFactory.createRandom();
	private static final ElGamal elGamal = ElGamalFactory.createElGamal();
	private static final int NUMBER_OF_VERIFICATION_CARD_SETS = 5;
	private static final int NUMBER_OF_VERIFICATION_CARDS = 2000;
	private static final int NUMBER_OF_CONFIRMED_VOTES = 2000; // Be sure to have NUMBER_OF_CONFIRMED_VOTES <= NUMBER_OF_VERIFICATION_CARDS
	protected static GqGroup gqGroup;
	protected static String ballotBoxIdToMix;
	protected static ElectionEventContext electionEventContext;
	private static ElGamalGenerator elGamalGenerator;
	private static SetupComponentPublicKeys setupComponentPublicKeys;
	private static List<ElGamalMultiRecipientKeyPair> ccmjElectionKeyPairs;
	private static List<String> verificationCardIds;
	private static List<EncryptedVerifiableVote> confirmedVotes;

	static {
		// Generates initial election data shared by all control-components.
		setUpElection();
	}

	@BeforeAll
	static void setUpAll(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final ElectionContextService electionContextService,
			@Autowired
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			@Autowired
			final VerificationCardSetService verificationCardSetService,
			@Autowired
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService,
			@Autowired
			final VerificationCardService verificationCardService) {

		// Save election event.
		final String electionEventId = electionEventContext.electionEventId();
		final ElectionEventEntity electionEventEntity = electionEventService.save(electionEventId, gqGroup);
		LOGGER.info("Election event saved.");

		// Save verification card sets.
		final List<VerificationCardSetContext> verificationCardSetContexts = electionEventContext.verificationCardSetContexts();
		verificationCardSetContexts.forEach(verificationCardSetContext -> {
			final String verificationCardSetId = verificationCardSetContext.verificationCardSetId();
			final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId, electionEventEntity);
			verificationCardSetService.save(verificationCardSetEntity);
		});
		LOGGER.info("Verification card sets saved.");

		// Save election context
		electionContextService.save(electionEventContext);
		setupComponentPublicKeysService.save(electionEventId, setupComponentPublicKeys);
		LOGGER.info("Election event context and public keys saved.");

		// Save cards.
		final String verificationCardSetId = verificationCardSetContexts.get(0).verificationCardSetId();
		final List<VerificationCard> verificationCards = verificationCardIds.stream()
				.map(verificationCardId -> new VerificationCard(verificationCardId, verificationCardSetId, elGamalGenerator.genRandomPublicKey(1)))
				.toList();
		verificationCardService.saveAll(verificationCards);
		LOGGER.info("Verification cards saved.");

		// Save votes.
		confirmedVotes.forEach(encryptedVerifiableVoteService::save);
		LOGGER.info("Encrypted verifiable votes saved.");

		ballotBoxIdToMix = verificationCardSetContexts.get(0).ballotBoxId();
	}

	@AfterAll
	static void cleanUp(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {

		// Since all Spring-boot tests share the same database, we have to clean-up after each run otherwise the control-component will have the state
		// of the previous one in database.
		testDatabaseCleanUpService.cleanUp();
		LOGGER.info("Cleaned database.");
	}

	private static void setUpElection() {
		final BigInteger p = new BigInteger(
				"BFF67CCCAE0F61B38BA70AD736CFA8EA284B5D6CAEBF2FED2FC88D0ADFF9E2B220BFD9CCDA59BD3BD52B12CDFCCF41AA3D9BF81F95A7D59452690BF45F7993BE760ABBCA3E29705D473A66638DCD6EA78663C0DB91E3E0AB1DFE1AFF25181D4D2C3BA059F9131D95D37F431233EA2276E052C960DCB130F9DFFDC0BE977C9947E7AE05EA516AA81B2528FEF03625ACFCF495C3AB5D5F176E06F1382AE96A470321092C0C1C02A196AB4DA20D3605B4E72A5CFD16CF9381C83513EBD18A8A4A21BF95B864EDA4C0214583E99A3180F7A561F19D451BC4354E7A284DC7EB0C5A05DC58856C6DC8CF3A57B42D866D85F453D1BD8CC61117FB606A40AF0A0EF76D603C7A307C0B8854355D5836774C6BB12238E09806782A487BB9888AE1DB54DECA3FEC374D30CC9A722D3052585069D212B62FD6758710337CA17411E82FF7E7E7B754F4C9F3A1C49AA15E0D0A0E9B05A2EA880216D052B780E68168CA336309D3C1802A278AFCF1C0F8FA3381C145DA0864892221B960ECD6D46165E057B55EEB",
				16);
		final BigInteger q = new BigInteger(
				"5FFB3E665707B0D9C5D3856B9B67D4751425AEB6575F97F697E446856FFCF159105FECE66D2CDE9DEA958966FE67A0D51ECDFC0FCAD3EACA293485FA2FBCC9DF3B055DE51F14B82EA39D3331C6E6B753C331E06DC8F1F0558EFF0D7F928C0EA6961DD02CFC898ECAE9BFA18919F5113B702964B06E58987CEFFEE05F4BBE4CA3F3D702F528B5540D92947F781B12D67E7A4AE1D5AEAF8BB703789C1574B52381908496060E0150CB55A6D1069B02DA73952E7E8B67C9C0E41A89F5E8C5452510DFCADC3276D26010A2C1F4CD18C07BD2B0F8CEA28DE21AA73D1426E3F5862D02EE2C42B636E4679D2BDA16C336C2FA29E8DEC663088BFDB035205785077BB6B01E3D183E05C42A1AAEAC1B3BA635D8911C704C033C15243DDCC44570EDAA6F651FF61BA698664D391698292C2834E9095B17EB3AC38819BE50BA08F417FBF3F3DBAA7A64F9D0E24D50AF0685074D82D17544010B68295BC07340B46519B184E9E0C01513C57E78E07C7D19C0E0A2ED0432449110DCB0766B6A30B2F02BDAAF75",
				16);
		final BigInteger g = new BigInteger(
				"3",
				16);
		gqGroup = new GqGroup(p, q, g);
		elGamalGenerator = new ElGamalGenerator(gqGroup);
		final int l = 2;

		// Generate key pairs for each control-component.
		ccmjElectionKeyPairs = IntStream.rangeClosed(1, 4)
				.mapToObj(nodeId -> ElGamalMultiRecipientKeyPair.genKeyPair(gqGroup, l, random))
				.toList();

		electionEventContext = genElectionEventContext();
		setupComponentPublicKeys = genSetupComponentPublicKeys(l);

		verificationCardIds = IntStream.range(0, NUMBER_OF_VERIFICATION_CARDS)
				.mapToObj(i -> random.genRandomBase16String(32))
				.toList();

		final String electionEventId = electionEventContext.electionEventId();
		final String verificationCardSetId = electionEventContext.verificationCardSetContexts().get(0).verificationCardSetId();
		confirmedVotes = verificationCardIds.stream()
				.limit(NUMBER_OF_CONFIRMED_VOTES)
				.map(verificationCardId -> {
					final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
					return genEncryptedVerifiableVote(contextIds);
				})
				.toList();
		LOGGER.info("Election data generated.");
	}

	private static ElectionEventContext genElectionEventContext() {
		final int size = 2;
		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
				gqGroup, size);
		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(
				IntStream.range(0, size)
						.mapToObj(i -> new PrimesMappingTableEntry("actualVotingOption" + i, smallPrimeGroupMembers.get(i), "semantic" + i,
								"correctnessInformation" + i))
						.toList());
		final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions = GroupVector.of(smallPrimeGroupMembers.get(0));

		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, NUMBER_OF_VERIFICATION_CARD_SETS)
				.mapToObj(i -> {
					final String verificationCardSetId = random.genRandomBase16String(32);
					final String verificationCardSetAlias = verificationCardSetId + "_alias";
					final String verificationCardSetDescription = verificationCardSetId + "_description";
					final String ballotBoxId = random.genRandomBase16String(32);
					final LocalDateTime ballotBoxStartTime = LocalDateTime.now();
					final LocalDateTime ballotBoxFinishTime = ballotBoxStartTime.plusDays(1);

					final List<String> ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0));

					return new VerificationCardSetContext.Builder()
							.setVerificationCardSetId(verificationCardSetId)
							.setVerificationCardSetAlias(verificationCardSetAlias)
							.setVerificationCardSetDescription(verificationCardSetDescription)
							.setBallotBoxId(ballotBoxId)
							.setBallotBoxStartTime(ballotBoxStartTime)
							.setBallotBoxFinishTime(ballotBoxFinishTime)
							.setTestBallotBox(true)
							.setNumberOfVotingCards(NUMBER_OF_VERIFICATION_CARDS)
							.setGracePeriod(900)
							.setPrimesMappingTable(primesMappingTable)
							.setCiSelections(ciSelections)
							.setListOfWriteInOptions(listOfWriteInOptions).build();
				})
				.toList();

		final String electionEventId = random.genRandomBase16String(32);
		final String electionEventAlias = electionEventId + "_alias";
		final String electionEventDescription = electionEventId + "_description";
		final LocalDateTime startTime = LocalDateTime.now().minusMinutes(15);
		final LocalDateTime finishTime = startTime.plusWeeks(1);

		return new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
				finishTime);
	}

	private static SetupComponentPublicKeys genSetupComponentPublicKeys(final int l) {
		final List<ControlComponentPublicKeys> combinedControlComponentPublicKeys = IntStream.rangeClosed(1, 4)
				.mapToObj(nodeId -> generateCombinedControlComponentPublicKeys(nodeId, l))
				.toList();

		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = elGamalGenerator.genRandomPublicKey(l);
		final GroupVector<SchnorrProof, ZqGroup> electoralBoardSchnorrProofs = generateSchnorrProofs(l);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodePublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey choiceReturnCodesPublicKey = elGamal.combinePublicKeys(ccrChoiceReturnCodePublicKeys);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmEBElectionPublicKeys = Streams.concat(
						combinedControlComponentPublicKeys.stream().map(ControlComponentPublicKeys::ccmjElectionPublicKey),
						Stream.of(electoralBoardPublicKey))
				.collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey electionPublicKey = elGamal.combinePublicKeys(ccmEBElectionPublicKeys);

		return new SetupComponentPublicKeys(combinedControlComponentPublicKeys, electoralBoardPublicKey, electoralBoardSchnorrProofs,
				electionPublicKey, choiceReturnCodesPublicKey);
	}

	private static ControlComponentPublicKeys generateCombinedControlComponentPublicKeys(final int nodeId, final int l) {
		final GroupVector<SchnorrProof, ZqGroup> schnorrProofs = generateSchnorrProofs(l);
		final ElGamalMultiRecipientPublicKey ccrjChoiceReturnCodesPublicKey = elGamalGenerator.genRandomPublicKey(l);

		return new ControlComponentPublicKeys(nodeId, ccrjChoiceReturnCodesPublicKey, schnorrProofs,
				ccmjElectionKeyPairs.get(nodeId - 1).getPublicKey(), schnorrProofs);
	}

	private static GroupVector<SchnorrProof, ZqGroup> generateSchnorrProofs(final int l) {
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(gqGroup);
		final ZqElement e = ZqElement.create(2, zqGroup);
		final ZqElement z = ZqElement.create(2, zqGroup);
		final SchnorrProof schnorrProof = new SchnorrProof(e, z);

		return Collections.nCopies(l, schnorrProof)
				.stream()
				.collect(GroupVector.toGroupVector());
	}

	private static EncryptedVerifiableVote genEncryptedVerifiableVote(final ContextIds contextIds) {
		final int numberOfWriteInsPlusOne = 1;
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final GqGroup encryptionGroup = encryptedVote.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final BigInteger exponentValue = RandomFactory.createRandom().genRandomInteger(encryptionGroup.getQ());
		final ZqElement exponent = ZqElement.create(exponentValue, zqGroup);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = encryptedVote.getCiphertextExponentiation(exponent);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);

		return new EncryptedVerifiableVote(contextIds, encryptedVote, encryptedPartialChoiceReturnCodes, exponentiatedEncryptedVote,
				exponentiationProof, plaintextEqualityProof);
	}

	protected static ElGamalMultiRecipientKeyPair getCcmjKeyPair(final int nodeId) {
		return ccmjElectionKeyPairs.get(nodeId - 1);
	}

	protected void addResponseMessage(final int nodeId, final String electionEventId, final String ballotBoxId, final Message responseMessage) {
		responseMessages.put(nodeId, new MixDecryptResponse(electionEventId, ballotBoxId, responseMessage));
	}

	protected MixDecryptResponse getResponseMessage(final int nodeId) {
		return responseMessages.get(nodeId);
	}

	protected static class MixDecryptResponse {

		private final String electionEventId;
		private final String ballotBoxId;
		private final Message message;

		MixDecryptResponse(final String electionEventId, final String ballotBoxId, final Message message) {
			this.electionEventId = electionEventId;
			this.ballotBoxId = ballotBoxId;
			this.message = message;
		}

		public String getElectionEventId() {
			return electionEventId;
		}

		public String getBallotBoxId() {
			return ballotBoxId;
		}

		public Message getMessage() {
			return message;
		}
	}

}
