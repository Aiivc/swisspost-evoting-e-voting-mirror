/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import java.math.BigInteger;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;

/**
 * Tests of {@link CcrjReturnCodesKeysSpec}.
 */
class CcrjReturnCodesKeysSpecTest {
	@Test
	void testBuilder() throws GeneralCryptoLibException {
		CcrjReturnCodesKeysSpec.Builder builder = new CcrjReturnCodesKeysSpec.Builder();
		builder.setElectionEventId("electionEventId");
		builder.setVerificationCardSetId("verificationCardSetId");
		builder.setCcrjReturnCodesGenerationKeyLength(1);
		builder.setCcrjChoiceReturnCodesEncryptionKeyLength(2);
		ElGamalEncryptionParameters parameters = new ElGamalEncryptionParameters(BigInteger.valueOf(7), BigInteger.valueOf(3), BigInteger.valueOf(2));
		builder.setParameters(parameters);

		CcrjReturnCodesKeysSpec spec = builder.build();

		Assertions.assertAll(() -> Assertions.assertEquals("electionEventId", spec.getElectionEventId()),
				() -> Assertions.assertEquals("verificationCardSetId", spec.getVerificationCardSetId()),
				() -> Assertions.assertEquals(1, spec.getCcrjReturnCodesGenerationKeyLength()),
				() -> Assertions.assertEquals(2, spec.getCcrjChoiceReturnCodesEncryptionKeyLength()), () -> Assertions.assertEquals(parameters, spec.getParameters()));
	}
}
