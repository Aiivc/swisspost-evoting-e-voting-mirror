/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.extendedauthentication.domain.crypto;

import static org.hamcrest.CoreMatchers.isA;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
class AsymmetricServiceProducerTest {

	private static final String SOME_NUMBER = "50";
	private static final String MAX_ELEMENTS_CRYPTO_POOL = "ASYMMETRIC_MAX_ELEMENTS_CRYPTO_POOL";

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@Test
	void testCreation() {

		environmentVariables.set(MAX_ELEMENTS_CRYPTO_POOL, SOME_NUMBER);
		final AsymmetricServiceProducer producer = new AsymmetricServiceProducer();
		assertThat(producer.getInstance(), isA(AsymmetricServiceAPI.class));

	}
}
