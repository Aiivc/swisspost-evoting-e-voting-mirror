/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setuptally;

import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofFactory;

@DisplayName("A SetupTallyCCMService")
class SetupTallyCCMServiceTest extends TestGroupSetup {

	private static final String ELECTION_EVENT_ID = "0b88257ec32142bb8ee0ed1bb70f362e";
	private static final String VERIFICATION_CARD_SET_ID = "f0dd956605bb47d589f1bd7b195d6f38";
	private static final GqGroup GQ_GROUP = gqGroup;
	private static final int NODE_ID = 1;
	private static SetupTallyCCMService setupTallyCCMService;
	private static ZqGroup group;
	private static Random random;
	private static ZeroKnowledgeProof zeroKnowledgeProof;
	private static SetupTallyCCMContext context;

	@BeforeAll
	static void setUpAll() {
		random = RandomFactory.createRandom();
		gqGroup = GroupTestData.getLargeGqGroup();
		zeroKnowledgeProof = ZeroKnowledgeProofFactory.createZeroKnowledgeProof();
		setupTallyCCMService = new SetupTallyCCMService(random, zeroKnowledgeProof);
	}

	@BeforeEach
	void setup() {
		context = new SetupTallyCCMContext.Builder()
				.electionEventId(ELECTION_EVENT_ID)
				.gqGroup(gqGroup)
				.nodeId(NODE_ID)
				.build();
	}

	@Test
	@DisplayName("with a valid parameter does not throw any Exception.")
	void validParamDoesNotThrow() {
		assertDoesNotThrow(() -> setupTallyCCMService.setupTallyCCM(context));
	}

	@Test
	@DisplayName("with a null parameter throws a NullPointerException.")
	void nullParamThrowsANullPointer() {
		assertThrows(NullPointerException.class, () -> setupTallyCCMService.setupTallyCCM(null));
	}

	@Test
	@DisplayName("with a valid parameter returns a non-null keypair with expected size.")
	void nonNullOutput() {
		final int mu = MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1;

		final SetupTallyCCMOutput setupTallyCCMOutput = setupTallyCCMService.setupTallyCCM(context);

		assertNotNull(setupTallyCCMOutput);
		assertEquals(mu, setupTallyCCMOutput.getCcmjElectionKeyPair().getPublicKey().size());
		assertEquals(mu, setupTallyCCMOutput.getCcmjElectionKeyPair().getPrivateKey().size());
	}
}
