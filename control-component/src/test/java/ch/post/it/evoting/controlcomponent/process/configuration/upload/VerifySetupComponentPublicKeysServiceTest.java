/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.configuration.upload;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.SetupComponentPublicKeysPayloadGenerator;

@DisplayName("VerifySetupComponentPublicKeysService calling")
class VerifySetupComponentPublicKeysServiceTest {

	private static VerifySetupComponentPublicKeysService verifySetupComponentPublicKeysService;

	private String electionEventId;
	private SetupComponentPublicKeys setupComponentPublicKeys;

	@BeforeAll
	static void setupAll() {
		verifySetupComponentPublicKeysService = new VerifySetupComponentPublicKeysService(null, null, null, null, null);
	}

	@BeforeEach
	void setup() {
		final SetupComponentPublicKeysPayloadGenerator generator = new SetupComponentPublicKeysPayloadGenerator();
		final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload = generator.generate();
		setupComponentPublicKeys = setupComponentPublicKeysPayload.getSetupComponentPublicKeys();
		electionEventId = setupComponentPublicKeysPayload.getElectionEventId();
	}

	@Test
	@DisplayName("verifySetupComponentPublicKeys with null arguments throws a NullPointerException")
	void verifySetupComponentPublicKeysWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> verifySetupComponentPublicKeysService.verifySetupComponentPublicKeys(null, setupComponentPublicKeys));
		assertThrows(NullPointerException.class, () -> verifySetupComponentPublicKeysService.verifySetupComponentPublicKeys(electionEventId, null));
	}
}
