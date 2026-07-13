/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.configuration.generateenclongcodeshares;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static ch.post.it.evoting.domain.multitenancy.TenantConstants.TEST_TENANT_ID;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer;
import ch.post.it.evoting.controlcomponent.process.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.process.ElectionEventService;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("EncryptedLongReturnCodeSharesService")
@ContextConfiguration(initializers = TestKeyStoreInitializer.class)
class EncryptedLongReturnCodeSharesServiceIT {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Autowired
	private EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private VerificationCardSetService verificationCardSetService;

	@Autowired
	private ContextHolder contextHolder;

	// This test does not need keystore functionality
	@MockitoBean
	private SignatureKeystore<Alias> signatureKeystoreService;

	private String electionEventId;
	private String verificationCardSetId;
	private GqGroup encryptionGroup;
	private int chunkId;
	private ImmutableList<ControlComponentCodeShare> controlComponentCodeShares;

	@BeforeEach
	void setup() {
		contextHolder.setValue(TENANT_ID, TEST_TENANT_ID);

		electionEventId = uuidGenerator.generate();
		verificationCardSetId = uuidGenerator.generate();
		encryptionGroup = GroupTestData.getLargeGqGroup();
		chunkId = 0;

		// Generate test data using the generator
		final ControlComponentCodeSharesPayloadGenerator generator = new ControlComponentCodeSharesPayloadGenerator(encryptionGroup);
		final ImmutableList<ControlComponentCodeSharesPayload> payloads = generator.generate(electionEventId, verificationCardSetId, chunkId, 3, 2);
		controlComponentCodeShares = payloads.get(0).getControlComponentCodeShares();

		// Setup election event and verification card set
		final ElectionEventEntity electionEventEntity = electionEventService.save(electionEventId, encryptionGroup);
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity.Builder()
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardSetAlias("alias-" + verificationCardSetId)
				.setVerificationCardSetDescription("Description " + verificationCardSetId)
				.setElectoralModelContext(ElectionEventContextPayloadGenerator.generateElectoralModelContext())
				.setElectionEventEntity(electionEventEntity)
				.build();
		verificationCardSetService.save(verificationCardSetEntity);
	}

	@Test
	@DisplayName("save with valid arguments saves successfully")
	void testSaveWithValidArguments() {
		// When
		encryptedLongReturnCodeSharesService.save(chunkId, verificationCardSetId, controlComponentCodeShares);

		// Then - retrieve and verify
		final ImmutableList<ControlComponentCodeShare> retrievedShares = encryptedLongReturnCodeSharesService.getControlComponentCodeShares(
				chunkId, verificationCardSetId);

		assertEquals(controlComponentCodeShares.size(), retrievedShares.size());
		assertEquals(controlComponentCodeShares.get(0).verificationCardId(), retrievedShares.get(0).verificationCardId());
	}

	@Test
	@DisplayName("save with negative chunkId throws IllegalArgumentException")
	void testSaveWithNegativeChunkIdThrows() {
		assertThrows(IllegalArgumentException.class,
				() -> encryptedLongReturnCodeSharesService.save(-1, verificationCardSetId, controlComponentCodeShares));
	}

	@Test
	@DisplayName("save with null verificationCardSetId throws exception")
	void testSaveWithNullVerificationCardSetIdThrows() {
		assertThrows(Exception.class,
				() -> encryptedLongReturnCodeSharesService.save(chunkId, null, controlComponentCodeShares));
	}

	@Test
	@DisplayName("save with null controlComponentCodeShares throws NullPointerException")
	void testSaveWithNullControlComponentCodeSharesThrows() {
		assertThrows(NullPointerException.class,
				() -> encryptedLongReturnCodeSharesService.save(chunkId, verificationCardSetId, null));
	}

	@Test
	@DisplayName("getControlComponentCodeShares with valid arguments retrieves correctly")
	void testGetWithValidArguments() {
		// Given
		encryptedLongReturnCodeSharesService.save(chunkId, verificationCardSetId, controlComponentCodeShares);

		// When
		final ImmutableList<ControlComponentCodeShare> retrievedShares = encryptedLongReturnCodeSharesService.getControlComponentCodeShares(
				chunkId, verificationCardSetId);

		// Then
		assertEquals(controlComponentCodeShares.size(), retrievedShares.size());
		for (int i = 0; i < controlComponentCodeShares.size(); i++) {
			assertEquals(controlComponentCodeShares.get(i).verificationCardId(), retrievedShares.get(i).verificationCardId());
			assertEquals(controlComponentCodeShares.get(i).voterChoiceReturnCodeGenerationPublicKey(),
					retrievedShares.get(i).voterChoiceReturnCodeGenerationPublicKey());
			assertEquals(controlComponentCodeShares.get(i).voterVoteCastReturnCodeGenerationPublicKey(),
					retrievedShares.get(i).voterVoteCastReturnCodeGenerationPublicKey());
		}
	}

	@Test
	@DisplayName("getControlComponentCodeShares with negative chunkId throws IllegalArgumentException")
	void testGetWithNegativeChunkIdThrows() {
		assertThrows(IllegalArgumentException.class,
				() -> encryptedLongReturnCodeSharesService.getControlComponentCodeShares(-1, verificationCardSetId));
	}

	@Test
	@DisplayName("getControlComponentCodeShares with null verificationCardSetId throws exception")
	void testGetWithNullVerificationCardSetIdThrows() {
		assertThrows(Exception.class,
				() -> encryptedLongReturnCodeSharesService.getControlComponentCodeShares(chunkId, null));
	}

	@Test
	@DisplayName("getControlComponentCodeShares for unsaved entity throws IllegalStateException")
	void testGetForUnsavedEntityThrows() {
		assertThrows(IllegalStateException.class,
				() -> encryptedLongReturnCodeSharesService.getControlComponentCodeShares(chunkId, verificationCardSetId));
	}

	@Test
	@DisplayName("save and retrieve multiple chunks")
	void testSaveAndRetrieveMultipleChunks() {
		// Given - Generate and save multiple chunks
		final ControlComponentCodeSharesPayloadGenerator generator = new ControlComponentCodeSharesPayloadGenerator(encryptionGroup);

		for (int i = 0; i < 3; i++) {
			final ImmutableList<ControlComponentCodeSharesPayload> payloads = generator.generate(
					electionEventId, verificationCardSetId, i, 2, 2);
			final ImmutableList<ControlComponentCodeShare> shares = payloads.get(0).getControlComponentCodeShares();
			encryptedLongReturnCodeSharesService.save(i, verificationCardSetId, shares);
		}

		// When & Then - Retrieve each chunk and verify
		for (int i = 0; i < 3; i++) {
			final ImmutableList<ControlComponentCodeShare> retrievedShares =
					encryptedLongReturnCodeSharesService.getControlComponentCodeShares(i, verificationCardSetId);
			assertEquals(2, retrievedShares.size());
		}
	}
}