/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Stream;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.ElectionOption;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.EncryptionParametersPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.securedatamanager.EncryptionParametersPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.EncryptionParametersPayloadService;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith({ SystemStubsExtension.class })
class BallotUpdateServiceTest {

	private static final String encryptionParametersPayload_JSON = """
			{"encryptionGroup": {
				"p":"0xBFF67CCCAE0F61B38BA70AD736CFA8EA284B5D6CAEBF2FED2FC88D0ADFF9E2B220BFD9CCDA59BD3BD52B12CDFCCF41AA3D9BF81F95A7D59452690BF45F7993BE760ABBCA3E29705D473A66638DCD6EA78663C0DB91E3E0AB1DFE1AFF25181D4D2C3BA059F9131D95D37F431233EA2276E052C960DCB130F9DFFDC0BE977C9947E7AE05EA516AA81B2528FEF03625ACFCF495C3AB5D5F176E06F1382AE96A470321092C0C1C02A196AB4DA20D3605B4E72A5CFD16CF9381C83513EBD18A8A4A21BF95B864EDA4C0214583E99A3180F7A561F19D451BC4354E7A284DC7EB0C5A05DC58856C6DC8CF3A57B42D866D85F453D1BD8CC61117FB606A40AF0A0EF76D603C7A307C0B8854355D5836774C6BB12238E09806782A487BB9888AE1DB54DECA3FEC374D30CC9A722D3052585069D212B62FD6758710337CA17411E82FF7E7E7B754F4C9F3A1C49AA15E0D0A0E9B05A2EA880216D052B780E68168CA336309D3C1802A278AFCF1C0F8FA3381C145DA0864892221B960ECD6D46165E057B55EEB","q":"0x5FFB3E665707B0D9C5D3856B9B67D4751425AEB6575F97F697E446856FFCF159105FECE66D2CDE9DEA958966FE67A0D51ECDFC0FCAD3EACA293485FA2FBCC9DF3B055DE51F14B82EA39D3331C6E6B753C331E06DC8F1F0558EFF0D7F928C0EA6961DD02CFC898ECAE9BFA18919F5113B702964B06E58987CEFFEE05F4BBE4CA3F3D702F528B5540D92947F781B12D67E7A4AE1D5AEAF8BB703789C1574B52381908496060E0150CB55A6D1069B02DA73952E7E8B67C9C0E41A89F5E8C5452510DFCADC3276D26010A2C1F4CD18C07BD2B0F8CEA28DE21AA73D1426E3F5862D02EE2C42B636E4679D2BDA16C336C2FA29E8DEC663088BFDB035205785077BB6B01E3D183E05C42A1AAEAC1B3BA635D8911C704C033C15243DDCC44570EDAA6F651FF61BA698664D391698292C2834E9095B17EB3AC38819BE50BA08F417FBF3F3DBAA7A64F9D0E24D50AF0685074D82D17544010B68295BC07340B46519B184E9E0C01513C57E78E07C7D19C0E0A2ED0432449110DCB0766B6A30B2F02BDAAF75","g":"0x3"},
				"seed": "31",
				"smallPrimes": [7,13,19,31,37,41,59,61,71,73,79,89,101,103,107,113,131,151,181,211,223,241,251,257,263,271,281,283,313,317,331,337,353,359,379,383,409,419,421,433,443,467,479,491,499,503,521,523,541,547,557,563,571,577,593,619,641,643,647,653,659,661,673,677,683,691,709,719,733,739,743,757,787,809,821,827,859,877,881,887,919,929,947,977,991,997,1013,1021,1049,1061,1091,1093,1097,1103,1109,1129,1181,1193,1217,1223,1229,1231,1249,1259,1277,1279,1283,1291,1297,1301,1303,1307,1319,1321,1327,1361,1367,1381,1399,1409,1423,1427,1429,1433,1439,1447,1459,1471,1481,1487,1489,1511,1531,1559,1567,1571,1601,1607,1609,1613,1619,1627,1669,1697,1709,1747,1759,1777,1801,1823,1861,1871,1873,1877,1879,1889,1973,1987,1997,2003,2017,2029,2039,2069,2081,2083,2089,2099,2131,2137,2141,2143,2161,2237,2239,2251,2267,2273,2287,2293,2311,2339,2341,2347,2371,2381,2383,2393,2399,2411,2441,2447,2459,2467,2477,2543,2549,2551,2557,2579,2609,2617,2621,2659,2677,2683,2693,2707,2711,2731,2741,2749,2753,2767,2797,2819,2837,2843,2879,2897,2903,2917,2927,2969,2971,2999,3011,3019,3037,3041,3049,3067,3089,3109,3119,3121,3163,3169,3181,3187,3203,3209,3217,3229,3251,3257,3271,3301,3319,3329,3331,3359,3371,3391,3407,3413,3499,3527,3529,3539,3581,3583,3593,3607,3617,3631,3637,3673,3697,3709,3719,3733,3739,3793,3847,3851,3853,3863,3881,3889,3917,3929,3989,4001,4019,4073,4079,4093,4111,4133,4153,4157,4177,4201,4211,4217,4229,4241,4271,4289,4297,4339,4363,4391,4397,4409,4421,4423,4441,4447,4463,4481,4483,4493,4507,4517,4547,4561,4567,4583,4621,4637,4639,4643,4649,4651,4679,4691,4721,4723,4733,4783,4787,4793,4799,4813,4817,4871,4889,4909,4931,4933,4937,4943,4951,4957,4967,4973,4987,4999,5003,5023,5039,5051,5059,5077,5101,5107,5119,5167,5189,5197,5227,5231,5237,5261,5273,5281,5297,5303,5309,5347,5351,5381,5387,5417,5431,5437,5477,5501,5503,5507,5519,5527,5573,5581,5591,5641,5669,5683,5689,5701,5711,5717,5737,5741,5749,5783,5791,5807,5813,5843,5849,5851,5861,5867,5879,5881,5903,5927,5953,5987,6011,6047,6053,6067,6079,6121,6131,6143,6163,6199,6203,6221,6257,6269,6271,6277,6299,6317,6343,6353,6361,6367,6373,6389,6397,6427,6481,6521,6547,6563,6569,6571,6581,6607,6619,6661,6679,6689,6691,6701,6703,6719,6763,6793,6803,6827,6829,6833,6857,6869,6871,6883,6949,6959,6961,6967,6971,6977,6997,7001,7013,7043,7057,7069,7079,7127,7129,7151,7159,7177,7193,7207,7213,7229,7243,7253,7307,7321,7331,7369,7393,7411,7417,7433,7457,7459,7477,7499,7507,7517,7537,7547,7549,7561,7573,7583,7589,7603,7607,7643,7673,7681,7687,7691,7699,7703,7717,7723,7753,7757,7789,7793,7817,7829,7873,7877,7883,7901,7907,7919,7937,7949,7951,7963,7993,8011,8017,8089,8093,8111,8117,8123,8171,8209,8219,8243,8269,8273,8291,8293,8311,8353,8363,8387,8423,8443,8461,8513,8521,8527,8539,8543,8563,8597,8623,8641,8647,8677,8681,8693,8699,8707,8719,8731,8737,8747,8761,8783,8831,8839,8867,8887,8893,8923,8941,8951,8969,8999,9007,9013,9029,9043,9049,9059,9091,9103,9109,9133,9137,9151,9161,9187,9203,9227,9239,9241,9257,9281,9283,9311,9319,9341,9403,9437,9491,9511,9521,9539,9551,9587,9619,9623,9629,9677,9679,9689,9719,9743,9811,9833,9851,9857,9871,9901,9923,9929,9931,10009,10037,10067,10069,10093,10103,10163,10177,10181,10211,10223,10243,10247,10271,10289,10303,10313,10321,10331,10343,10357,10391,10399,10427,10429,10433,10457,10459,10477,10513,10529,10559,10567,10589,10631,10657,10709,10711,10723,10733,10739,10753,10799,10831,10837,10847,10853,10859,10867,10889,10891,10909,10949,10993,11003,11047,11057,11069,11087,11119,11131,11149,11161,11177,11197,11239,11251,11257,11261,11273,11279,11311,11321,11329,11369,11383,11393,11411,11423,11437,11443,11447,11467,11483,11489,11503,11527,11579,11597,11617,11621,11657,11677,11689,11699,11701,11717,11731,11783,11813,11821,11833,11897,11927,11939,11941,11953,11959,11971,12007,12037,12041,12049,12071,12097,12119,12149,12157,12161,12227,12241,12263,12269,12277,12281,12289,12323,12329,12343,12347,12379,12391,12401,12421,12451,12473,12479,12503,12511,12517,12527,12541,12583,12601,12611,12637,12647,12653,12659,12671,12689,12697,12739,12763,12791,12799,12823,12829,12889,12893,12907,12917,12923,12953,12967,12973,12979,12983,13009,13037,13099,13103,13109,13121,13163,13183,13187,13219,13241,13249,13259,13267,13327,13337,13339,13381,13397,13399,13411,13417,13441,13469,13477,13537,13577,13597,13613,13619,13649,13669,13679,13697,13709,13729,13751,13757,13789,13807,13829,13883,13903,13907,13913,13921,13933,13967,13997,14009,14057,14071,14087,14107,14149,14153,14221,14293,14347,14389,14407,14411,14419,14461,14479,14489,14503,14533,14537,14543,14557,14593,14627,14629,14639,14653,14669,14683,14699,14723,14737,14747,14753,14771,14779,14783,14813,14851,14879,14897,14923,14929,14947,14951,14957,14969,14983,15053,15061,15077,15083,15091,15107,15121,15131,15139,15187,15233,15241,15271,15277,15287,15289,15313,15329,15359,15377,15391,15413,15427,15461,15467,15511,15527,15541,15551,15569,15583,15629,15647,15667,15679,15683,15727,15749,15767,15773,15787,15791,15817,15859,15877,15887,15923,15959,15973,16057,16061,16063,16067,16073,16087,16103,16111,16139,16141,16189,16193,16217,16231,16253,16267,16273,16333,16349,16361,16363,16417,16421,16433,16451,16453,16477,16481,16493,16547,16561,16567,16603,16631,16651,16657,16691,16729,16763,16811,16823,16831,16871,16889,16901,16903,16931,16937,16963,16979,16981,16987,17021,17029,17033,17047,17077,17117,17123,17159,17167,17189,17207,17209,17231,17239,17291,17299,17327,17359,17377,17383,17393,17419,17431,17443,17449,17467,17471,17483,17489,17491,17539,17569,17573,17579,17597,17599,17627,17657,17681,17683,17729,17783,17789,17791,17807,17827,17851,17881,17903,17911,17921,17923,17939,17957,17959,17971,17987,17989,18047,18059,18061,18119,18127,18131,18143,18149,18169,18181,18191,18199,18217,18233,18253,18269,18287,18289,18301,18367,18371,18401,18413,18427,18439,18443,18451,18461,18493,18521,18523,18539,18541,18583,18587,18617,18671,18691,18713,18793,18803,18839,18859,18899,18919,18947,19001,19009,19037,19069,19073,19079,19081,19121,19141,19157,19163,19183,19207,19213,19219,19231,19237,19249,19273,19301,19309,19319,19333,19403,19423,19427,19429,19441,19457,19469,19471,19483,19507,19531,19543,19583,19609,19681,19699,19709,19717,19727,19739,19753,19777,19793,19801,19843,19861,19867,19889,19891,19913,19919,19937,19973,19979,19991,20047,20063,20071,20089,20101,20107,20113,20117,20143,20147,20149,20161,20231,20233,20249,20261,20269,20287,20323,20333,20341,20347,20353,20369,20389,20477,20479,20533,20549,20593,20639,20641,20663],
				"signature": {
					"signatureContents":"lZr7El0ysj0twf4HGKiKHVnQKWBHIlFzbSsAeymwiXictGeE5VtXLFDy3aDpPTcOFNYurxLSFCa+QeDgbItKpU57uFzp8pTjDD3FvwUzLhmL/1pkvuQeNvZ4ZIXlUAWF4SNXNZ/HV+NGwQPvfH+MUkJmL64GnuhIlaAi70+GNmO9R25oC/E9mynWvhS1Fyr56nCVGdijry6vXcTUSakVmHnu3du99sKKRMnTaopyFi2/tffDvU3lZFHHwHeXNh1XDmWMw3YIfQOCqnCNkNib0nRcd5FL2uuRjlFee8Sv61JbVDGqAxTE/cb5G+ZKoAE99HssjBwQCMDvp2KzWi5f+YCkcwRNd4r5gO8x4pchHzICmhGzJGB4HZn368Zj4y3ScR51+LJdXHbFx3z34ghRq/YNTIKC0h8NrH1nA7pFY3uUPyVWfZZXvqiwnTQvx2R3leAYK4lCKKWfZQw9s1WFG5Jnvqr8OwtPBsQy4VkAkaPNV7mbCpAN3XQxJMv5gIjZ"
					}
				}
			""";
	private static final String electionEventId = "be658216a38b421b943457846c6a68f9";
	private static String JSON_BALLOT_1;
	private static String JSON_BALLOT_2;
	@SystemStub
	private static EnvironmentVariables environmentVariables;
	private static PathResolver pathResolver;
	private static Path payloadPath;
	private static ObjectMapper objectMapper;
	private JsonObject ballotObject1;
	private JsonObject ballotObject2;
	private BallotUpdateService ballotUpdateService;

	@BeforeAll
	static void setAll(
			@TempDir
			final Path tempDir) throws IOException {

		pathResolver = new PathResolver(tempDir.toString());

		final Path basePath = tempDir.resolve(Constants.CONFIG_FILES_BASE_DIR)
				.resolve(electionEventId)
				.resolve(Constants.CONFIG_DIR_NAME_CUSTOMER)
				.resolve(Constants.CONFIG_DIR_NAME_INPUT);

		payloadPath = basePath.resolve(Constants.CONFIG_FILE_NAME_ENCRYPTION_PARAMETERS_PAYLOAD_JSON);
		objectMapper = DomainObjectMapper.getNewInstance();

		Files.createDirectories(basePath);

		final ClassLoader classLoader = BallotUpdateServiceTest.class.getClassLoader();
		JSON_BALLOT_1 = IOUtils.toString(Objects.requireNonNull(classLoader.getResource("ballot.json")).openStream(),
						StandardCharsets.UTF_8)
				.replaceAll("(\"representation\": \"\\d+\")", "\"representation\": \"1\"");

		JSON_BALLOT_2 = IOUtils.toString(Objects.requireNonNull(classLoader.getResource("ballot2.json")).openStream(),
						StandardCharsets.UTF_8)
				.replaceAll("(\"representation\": \"\\d+\")", "\"representation\": \"1\"");
	}

	@BeforeEach
	void setup() throws IOException {
		try (final JsonReader jsonReader = Json.createReader(new StringReader(JSON_BALLOT_1))) {

			ballotObject1 = jsonReader.readObject();
		}
		try (final JsonReader jsonReader = Json.createReader(new StringReader(JSON_BALLOT_2))) {

			ballotObject2 = jsonReader.readObject();
		}

		Files.deleteIfExists(payloadPath);
		Files.writeString(payloadPath, encryptionParametersPayload_JSON);

		final EncryptionParametersPayloadFileRepository encryptionParametersPayloadFileRepository = new EncryptionParametersPayloadFileRepository(
				pathResolver, objectMapper);
		final EncryptionParametersPayloadService encryptionParametersPayloadService = new EncryptionParametersPayloadService(
				encryptionParametersPayloadFileRepository);

		final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig = mock(SignatureKeystore.class);
		final CantonConfigConfigFileRepository cantonConfigConfigFileRepository = new CantonConfigConfigFileRepository(
				pathResolver, signatureKeystoreServiceSdmConfig);
		final CantonConfigConfigService cantonConfigConfigService = new CantonConfigConfigService(
				cantonConfigConfigFileRepository);

		ballotUpdateService = new BallotUpdateService(encryptionParametersPayloadService, objectMapper, cantonConfigConfigService);
	}

	@Test
	void happyPathForOneBallot() {
		environmentVariables.set("SECURITY_LEVEL", null);

		final Ballot ballot = toBallot(ballotObject1);
		final Map<String, String> mapRepresentation = new TreeMap<>();

		// Extract original representation values of ballot1
		ballot.getOrderedElectionOptions().forEach(option -> mapRepresentation.put(option.getId(), option.getRepresentation()));

		final JsonObject updatedBallotObject = ballotUpdateService.updateOptionsRepresentation(electionEventId, ballotObject1);

		assertNotNull(updatedBallotObject);

		final Ballot updatedBallot = toBallot(updatedBallotObject);

		assertTrue(optionStream(updatedBallot).noneMatch(option -> option.getRepresentation().equals(mapRepresentation.get(option.getId()))),
				"Not all representation of ballot have been set.");

		final List<Long> representationValues = optionStream(updatedBallot)
				.map(ElectionOption::getRepresentation)
				.map(Long::valueOf)
				.toList();

		assertEquals(representationValues, representationValues.stream().sorted(Comparator.comparing(Long::valueOf)).toList(),
				"The representation values are not ascending.");
	}

	@Test
	void happyPathWithTwoBallots() throws ResourceNotFoundException {
		environmentVariables.set("SECURITY_LEVEL", null);
		final Map<String, String> mapRepresentation = new TreeMap<>();

		final Ballot ballot1 = toBallot(ballotObject1);

		// Extract original representation values of ballot1
		ballot1.getOrderedElectionOptions().forEach(option -> mapRepresentation.put(option.getId(), option.getRepresentation()));

		// Update the representations of ballot1
		final JsonObject updatedBallotObject1 = ballotUpdateService.updateOptionsRepresentation(electionEventId, ballotObject1);
		final Ballot updatedBallot1 = toBallot(updatedBallotObject1);

		// Check that all representation of ballot1 have been set
		assertTrue(optionStream(updatedBallot1).noneMatch(option -> option.getRepresentation().equals(mapRepresentation.get(option.getId()))),
				"Not all representation of ballot1 have been set.");

		// Check that the representation in ballot1 are in ascending order
		final List<Long> ballot1RepresentationValues = optionStream(updatedBallot1)
				.map(ElectionOption::getRepresentation)
				.map(Long::valueOf)
				.toList();

		assertEquals(ballot1RepresentationValues, ballot1RepresentationValues.stream().sorted(Comparator.comparing(Long::valueOf)).toList(),
				"The representation in ballot1 values are not in ascending order.");

		// Get higher representation value of ballot1
		final long greaterRepresentationId = Long.parseLong(optionStream(updatedBallot1)
				.map(ElectionOption::getRepresentation)
				.max(Comparator.comparingLong(Long::valueOf))
				.orElseThrow());

		final Ballot ballot2 = toBallot(ballotObject2);

		// Extract ID of the options that are in both ballots
		final List<String> commonOptionIds = optionStream(ballot2)
				.map(ElectionOption::getId)
				.filter(mapRepresentation::containsKey)
				.toList();

		// Extract original representation values of ballot2 (but not in ballot1)
		optionStream(ballot2)
				.filter(option -> !commonOptionIds.contains(option.getId()))
				.forEach(option -> mapRepresentation.put(option.getId(), option.getRepresentation()));

		// Update the representations of ballot2
		final JsonObject updatedBallotObject2 = ballotUpdateService.updateOptionsRepresentation(electionEventId, ballotObject2);
		final Ballot updatedBallot2 = toBallot(updatedBallotObject2);

		// Check that all representation of ballot2 have been set
		assertTrue(optionStream(updatedBallot2)
						.noneMatch(option -> option.getRepresentation().equals(mapRepresentation.get(option.getId()))),
				"Not all representation of ballot2 have been set.");

		// Check that the representation in ballot2 are in ascending order
		final List<Long> ballot2RepresentationValues = optionStream(updatedBallot2)
				.filter(option -> !commonOptionIds.contains(option.getId()))
				.map(ElectionOption::getRepresentation)
				.map(Long::valueOf)
				.toList();

		assertEquals(ballot2RepresentationValues, ballot2RepresentationValues.stream().sorted(Comparator.comparing(Long::valueOf)).toList(),
				"The representation in ballot2 values are not in ascending order.");

		// Check that all representation of ballot2 have higher values than in ballot1
		assertTrue(optionStream(updatedBallot2)
						.filter(option -> !commonOptionIds.contains(option.getId()))
						.map(ElectionOption::getRepresentation)
						.map(Long::parseLong)
						.allMatch(representation -> representation > greaterRepresentationId),
				String.format("Representation of Ballot2 must be greater than Ballot1 higher value (except for id=%s)", commonOptionIds));
	}

	private Stream<ElectionOption> optionStream(final Ballot ballot) {
		return ballot.contests().stream().flatMap(c -> c.options().stream());
	}

	private Ballot toBallot(final JsonObject ballotObject) {
		final Ballot ballot;
		try {
			ballot = objectMapper.readValue(ballotObject.toString(), Ballot.class);
		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot deserialize the ballot box json string to a valid Ballot object.", e);
		}
		return ballot;
	}

	@Test
	void moreOptionsThanPrimes() throws IOException {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		final GqGroup gqGroup = new GqGroup(new BigInteger("3B", 16), new BigInteger("1D", 16), new BigInteger("3", 16));
		final EncryptionParametersPayload encryptionParametersPayload = new EncryptionParametersPayload(gqGroup, "13",
				PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, 7), new CryptoPrimitivesSignature(new byte[] {}));
		Files.deleteIfExists(payloadPath);
		Files.write(payloadPath, objectMapper.writeValueAsBytes(encryptionParametersPayload));

		final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> ballotUpdateService.updateOptionsRepresentation(electionEventId, ballotObject1));

		final String message = "The number of ballot options must be smaller than or equal to the available primes. [#options:432, #primes:7]";
		assertEquals(message, ex.getMessage());
	}

}
