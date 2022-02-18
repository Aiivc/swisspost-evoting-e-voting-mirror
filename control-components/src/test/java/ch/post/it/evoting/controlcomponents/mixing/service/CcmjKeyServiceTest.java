/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.mixing.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyManagementException;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.test.context.ActiveProfiles;

import ch.post.it.evoting.controlcomponents.keymanagement.NodeKeyTestService;
import ch.post.it.evoting.controlcomponents.keymanagement.NodeKeyTestService.IntermediateCAKeystore;
import ch.post.it.evoting.controlcomponents.keymanagement.NodeKeysActivator;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.domain.returncodes.CCPublicKey;
import ch.post.it.evoting.domain.returncodes.KeyCreationDTO;

@EnableRetry
@SpringBootTest
@ActiveProfiles("test")
class CcmjKeyServiceTest {

	@Autowired
	CcmjKeyService ccmjKeyService;

	@Autowired
	NodeKeysActivator nodeKeysActivator;

	@RepeatedTest(5)
	void testConcurrentElectionKeyCreation()
			throws InterruptedException, IOException, KeyManagementException, TimeoutException, GeneralCryptoLibException {

		List<String> ccPublicKeys = new ArrayList();

		CryptoPrimitives cryptoPrimitives = CryptoPrimitivesService.get();
		int NO_OF_THREADS = 5;

		CountDownLatch countDownLatch = new CountDownLatch(NO_OF_THREADS);
		ExecutorService executorService = Executors.newFixedThreadPool(NO_OF_THREADS);

		BigInteger P = new BigInteger(
				"25515082852221325227734875679796454760326467690112538918409444238866830264288928368643860210692030230970372642053699673880830938513755311613746769767735066124931265104230246714327140720231537205767076779634365989939295710998787785801877310580401262530818848712843191597770750843711630250668056368624192328749556025449493888902777252341817892959006585132698115406972938429732386814317498812002229915393331703423250137659204137625584559844531972832055617091033311878843608854983169553055109029654797488332746885443611918764277292979134833642098989040604523427961162591459163821790507259475762650859921432844527734894939");
		BigInteger Q = new BigInteger(
				"12757541426110662613867437839898227380163233845056269459204722119433415132144464184321930105346015115485186321026849836940415469256877655806873384883867533062465632552115123357163570360115768602883538389817182994969647855499393892900938655290200631265409424356421595798885375421855815125334028184312096164374778012724746944451388626170908946479503292566349057703486469214866193407158749406001114957696665851711625068829602068812792279922265986416027808545516655939421804427491584776527554514827398744166373442721805959382138646489567416821049494520302261713980581295729581910895253629737881325429960716422263867447469");
		BigInteger G = new BigInteger("3");

		ElGamalEncryptionParameters elGamalEncryptionParameters = new ElGamalEncryptionParameters(P, Q, G);;
		String encryptionParameters = elGamalEncryptionParameters.toJson();

		KeyCreationDTO keyCreationDTO = new KeyCreationDTO();
		keyCreationDTO.setCorrelationId(UUID.randomUUID());
		keyCreationDTO.setElectionEventId("9028538849ae422dbeb50831e0e5d552");
		keyCreationDTO.setResourceId(cryptoPrimitives.genRandomBase32String(16));
		keyCreationDTO.setRequestId(cryptoPrimitives.genRandomBase32String(16));
		keyCreationDTO.setEncryptionParameters(encryptionParameters);

		ZonedDateTime keysDateFrom = ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS);

		keyCreationDTO.setFrom(keysDateFrom.plusDays(1));
		keyCreationDTO.setTo(keysDateFrom.plusYears(1));

		IntermediateCAKeystore key = NodeKeyTestService.getOneIntermediateCAKeystore();

		nodeKeysActivator.activateNodeKeys(key.getKeyStoreFile(), NodeKeyTestService.NODE_ALIAS, key.getPasswordFile());

		for (int i = 0; i < NO_OF_THREADS ; i++) {
			executorService.execute(() -> {
				try {
					KeyCreationDTO electionKey = ccmjKeyService.getOrGenerateKey(keyCreationDTO);
					List<CCPublicKey> publicKeys = electionKey.getPublicKeys();
					ccPublicKeys.add(publicKeys.get(0).getPublicKey().toString());
					System.out.println("publicKeys = " + publicKeys);
					countDownLatch.countDown();
				} catch (KeyManagementException | InterruptedException | TimeoutException | GeneralCryptoLibException e) {
					throw new RuntimeException(e);
				}
			});
		}

		countDownLatch.await();
		long count = ccPublicKeys.stream().distinct().count();
		assertEquals(1, count);
	}

}