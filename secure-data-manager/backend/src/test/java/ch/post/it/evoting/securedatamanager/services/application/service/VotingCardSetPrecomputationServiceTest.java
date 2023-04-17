/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import static ch.post.it.evoting.securedatamanager.commons.Constants.SVK_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Security;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTable;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.VotingCardSetServiceTestBase;
import ch.post.it.evoting.securedatamanager.configuration.EncryptionParametersConfigService;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.BallotConfigService;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.GenVerDatOutput;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.GenVerDatService;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.PayloadStorageException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

@ExtendWith(MockitoExtension.class)
class VotingCardSetPrecomputationServiceTest extends VotingCardSetServiceTestBase {

	private static final Random random = RandomFactory.createRandom();
	private static final String RESOURCES_FOLDER_NAME = "GenerateVerificationDataTest";
	private static final String ADMIN_BOARD_ID = "ADMIN_BOARD_ID";
	private static final List<String> BALLOT_ALIAS_LIST = List.of("BE-CH-1|BE-MU-10001 + BE-CT-1|BE-MU-10001");
	private static final String BALLOT_JSON = "ballot.json";
	private static final String ELECTION_EVENT_ID = "be658216a38b421b943457846c6a68f9";
	private static final String VERIFICATION_CARD_SET_ID = "741d2ef91537496abc56dc0096adb8b2";
	private static final String VOTING_CARD_SET_ID = "28b5c934a7be4ea9abf0171470f6844a";

	private static final int SIGNING_KEY_SIZE = 1024;
	private static final BigInteger P = new BigInteger(
			"4688924687101842747043789622943639451238379583421515083490992727662966887592566806385937818968022125389969548661587837554751555551125316712096348517237427873704786293289327916804886782297937842786976257115026543950184245775805780806466220397371589271121288423507399259602000829340247207828163695625078614543895796426520749021726851028889703185286047412971103954221566262244551464311742715148749253272752397456639673970809661134301137187709504653404337846916552289737947354931132013578668381751783880929044628310827581093820299384525520498865891279620245835238216578248104372858793870818677470303875907983918128169426975079981824932085456362035949171853839641915630629131160070262536188292899390408699336228786000874475423989873636678599713537438189405718684830889918695758274995475275472436678812224043372657209577592652124268309300980776740510688847875393810499063675510899395946989871928027318991345508642195522561212328039");
	private static final BigInteger Q = new BigInteger(
			"2344462343550921373521894811471819725619189791710757541745496363831483443796283403192968909484011062694984774330793918777375777775562658356048174258618713936852393146644663958402443391148968921393488128557513271975092122887902890403233110198685794635560644211753699629801000414670123603914081847812539307271947898213260374510863425514444851592643023706485551977110783131122275732155871357574374626636376198728319836985404830567150568593854752326702168923458276144868973677465566006789334190875891940464522314155413790546910149692262760249432945639810122917619108289124052186429396935409338735151937953991959064084713487539990912466042728181017974585926919820957815314565580035131268094146449695204349668114393000437237711994936818339299856768719094702859342415444959347879137497737637736218339406112021686328604788796326062134154650490388370255344423937696905249531837755449697973494935964013659495672754321097761280606164019");
	private static final BigInteger G = new BigInteger("2");

	private static GqGroup gqGroup;

	private final ElGamal elGamal = ElGamalFactory.createElGamal();
	@Mock
	private BallotConfigService ballotConfigService;
	@Mock
	private GenVerDatService genVerDatService;
	@Mock
	private IdleStatusService idleStatusService;
	@Mock
	private ElectionEventService electionEventService;
	@Mock
	private BallotBoxService ballotBoxService;
	@Mock
	private EncryptionParametersConfigService encryptionParametersConfigService;
	@Mock
	private ConfigurationEntityStatusService configurationEntityStatusService;
	@Mock
	private VotingCardSetPrecomputationPersistenceService votingCardSetPrecomputationPersistenceService;
	@InjectMocks
	private VotingCardSetPrecomputationService votingCardSetPrecomputationService;
	@Mock
	private VotingCardSetRepository votingCardSetRepository;

	@BeforeAll
	static void setUp() throws NoSuchAlgorithmException, NoSuchProviderException {
		Security.addProvider(new BouncyCastleProvider());

		gqGroup = new GqGroup(P, Q, G);

		// Generate the signing key pair.
		final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA", BouncyCastleProvider.PROVIDER_NAME);
		generator.initialize(SIGNING_KEY_SIZE);
	}

	@Test
	void precompute() throws ResourceNotFoundException, IOException, URISyntaxException, PayloadStorageException {

		setUpService();

		when(idleStatusService.getIdLock(anyString())).thenReturn(true);
		when(electionEventService.exists(ELECTION_EVENT_ID)).thenReturn(true);
		doReturn(null).when(configurationEntityStatusService).update(any(), any(), any());

		when(encryptionParametersConfigService.loadEncryptionGroup(any())).thenReturn(gqGroup);

		when(genVerDatService.genVerDat(any(), anyInt())).thenReturn(
				List.of(getGenVerDatOutput(
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH)),
						getGenVerDatOutput(
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH)),
						getGenVerDatOutput(
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH)),
						getGenVerDatOutput(
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
								random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH))));

		doNothing().when(votingCardSetPrecomputationPersistenceService).persistPrecomputationPayloads(any(), any(), any(), any(), any(), any());

		assertDoesNotThrow(
				() -> votingCardSetPrecomputationService.precomputeVotingCardSet(VOTING_CARD_SET_ID, ELECTION_EVENT_ID, ADMIN_BOARD_ID));
	}

	@Test
	void precomputeInvalidParams() {
		assertThrows(FailedValidationException.class, () -> votingCardSetPrecomputationService.precomputeVotingCardSet("", "", ""));
	}

	@Test
	void precomputeInvalidStatus() throws ResourceNotFoundException {
		when(votingCardSetRepository.getBallotBoxId(any())).thenReturn(BALLOT_BOX_ID);
		when(votingCardSetRepository.getVerificationCardSetId(VOTING_CARD_SET_ID)).thenReturn(VERIFICATION_CARD_SET_ID);

		setStatusForVotingCardSetFromRepository(Status.SIGNED.name(), votingCardSetRepository);

		when(idleStatusService.getIdLock(anyString())).thenReturn(true);
		when(electionEventService.exists(ELECTION_EVENT_ID)).thenReturn(true);

		assertThrows(InvalidStatusTransitionException.class,
				() -> votingCardSetPrecomputationService.precomputeVotingCardSet(VOTING_CARD_SET_ID, ELECTION_EVENT_ID, ADMIN_BOARD_ID));
	}

	private void setUpService() throws ResourceNotFoundException, IOException {
		setStatusForVotingCardSetFromRepository(Status.LOCKED.name(), votingCardSetRepository);

		when(ballotBoxService.getBallotId(any())).thenReturn(BALLOT_ID);
		final String prefix = "{\"" + JsonConstants.RESULT + "\":[";
		final String ballotBox = "{ \"id\": \"" + BALLOT_BOX_ID
				+ "\", \"defaultTitle\": \"Ballot Box Title\", \"defaultDescription\": \"Ballot Box Description\", \"alias\": \""
				+ BALLOT_ALIAS_LIST.get(0)
				+ "\", "
				+ "\"dateFrom\": \"12/12/2012\", \"dateTo\": \"14/12/2012\"," + "\"electionEvent\": { \"id\": \"314bd34dcf6e4de4b771a92fa3849d3d\"},"
				+ "\"ballot\": { \"id\": \"" + BALLOT_ID + "\"}, \"electoralBoard\": { \"id\": \"hhhbd34dcf6e4de4b771a92fa38abhhh\"}"
				+ "}";
		final String suffix = "]}";
		when(ballotBoxService.listByElectionEvent(any())).thenReturn(prefix + ballotBox + suffix);
		when(ballotBoxService.listAliases(any())).thenReturn(BALLOT_ALIAS_LIST);
		when(votingCardSetRepository.getVerificationCardSetId(VOTING_CARD_SET_ID)).thenReturn(VERIFICATION_CARD_SET_ID);
		when(votingCardSetRepository.getNumberOfVotingCards(ELECTION_EVENT_ID, VOTING_CARD_SET_ID)).thenReturn(10);
		when(votingCardSetRepository.getBallotBoxId(any())).thenReturn(BALLOT_BOX_ID);
		when(ballotConfigService.getBallot(ELECTION_EVENT_ID, BALLOT_ID)).thenReturn(getBallotFromResourceFolder());
	}

	private static Ballot getBallotFromResourceFolder() throws IOException {
		return DomainObjectMapper.getNewInstance()
				.readValue(VotingCardSetPrecomputationServiceTest.class.getClassLoader()
						.getResource(RESOURCES_FOLDER_NAME + File.separator + BALLOT_JSON), Ballot.class);
	}

	private GenVerDatOutput getGenVerDatOutput(final String verificationCardId1, final String verificationCardId2, final String verificationCardId3) {
		final List<String> verificationCardIds = List.of(verificationCardId1, verificationCardId2, verificationCardId3);
		final List<String> startVotingKeys = List.of(
				random.genRandomBase32String(SVK_LENGTH).toLowerCase(Locale.ENGLISH),
				random.genRandomBase32String(SVK_LENGTH).toLowerCase(Locale.ENGLISH),
				random.genRandomBase32String(SVK_LENGTH).toLowerCase(Locale.ENGLISH));
		final List<String> ballotCastingKeys = random.genUniqueDecimalStrings(9, 3);
		final ElGamalMultiRecipientKeyPair keyPair = ElGamalMultiRecipientKeyPair.genKeyPair(gqGroup, 1, RandomFactory.createRandom());
		final List<ElGamalMultiRecipientKeyPair> keyPairs = Collections.nCopies(3, keyPair);
		final List<String> allowList = List.of("+ivmzla8ALXHkq4ssfQU9wlE8GvwUOHFDik3MYW5D4I=", "+oICJQGqd+n1qyxRmfgfZZkw4+HpR7wxMXlzeXu5yXY=",
				"/G9WM/QYtDypeTX145qZBSvu3d6n9xE6nqFzh1hCq80=", "/HJU7k/zhGihPP6izDvl3Xtax0Uhh9vNwH8JbCg9gWU=",
				"/TJeRo+zUgxTYDkRuTAzUQ43OYS92ze/aCHfst8vmiA=", "/dzRBCJL3nmsjMtRmjlVRm0IS+bUSJEV3gJGOziZvtw=",
				"/gjPZIPxnPFpZh/UrfK3mLs6RyMNq5WL9jVYCaRnW/M=", "/jLd+Zs5hJw7HXe3r8qCSVW/UTA1cSYr2krm+Bua1dU=",
				"/mFIunEisguqvYDgzFkVsbFhX2/jooRmWv/C/4d+vDw=");

		final ElGamalMultiRecipientCiphertext ciphertext = elGamal.neutralElement(3, gqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> returnCodes = GroupVector.of(ciphertext, ciphertext, ciphertext);
		final ElGamalMultiRecipientCiphertext ciphertextConfirmationKey = elGamal.neutralElement(1, gqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> confirmationKey = GroupVector.of(ciphertextConfirmationKey,
				ciphertextConfirmationKey, ciphertextConfirmationKey);
		GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers;
		do {
			smallPrimeGroupMembers = PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, 3);
		} while (smallPrimeGroupMembers.contains(gqGroup.getGenerator()) || // avoid generator g
				new HashSet<>(smallPrimeGroupMembers).size() != smallPrimeGroupMembers.size()); // avoid duplicates.
		final GroupVector<PrimeGqElement, GqGroup> finalSmallPrimeGroupMembers = smallPrimeGroupMembers;
		final PrimesMappingTable pTable = IntStream.range(0, 3)
				.mapToObj(i -> new PrimesMappingTableEntry("actualVotingOption" + i, finalSmallPrimeGroupMembers.get(i), "semantics"))
				.collect(Collectors.collectingAndThen(Collectors.toList(), PrimesMappingTable::from));

		return new GenVerDatOutput.Builder()
				.setVerificationCardIds(verificationCardIds)
				.setStartVotingKeys(startVotingKeys)
				.setVerificationCardKeyPairs(keyPairs)
				.setPartialChoiceReturnCodesAllowList(allowList)
				.setBallotCastingKeys(ballotCastingKeys)
				.setEncryptedHashedPartialChoiceReturnCodes(returnCodes)
				.setEncryptedHashedConfirmationKeys(confirmationKey)
				.setPTable(pTable)
				.build();
	}

}
