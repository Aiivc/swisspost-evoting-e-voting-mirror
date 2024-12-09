/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;

@DisplayName("CombineEncLongCodeSharesOutput with")
class CombineEncLongCodeSharesOutputTest extends TestGroupSetup {

	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector_4;
	private GroupVector<GqElement, GqGroup> preVoteCastReturnCodes4G1;
	private GroupVector<GqElement, GqGroup> preVoteCastReturnCodes3G1;
	private GroupVector<GqElement, GqGroup> preVoteCastReturnCodes4G2;
	private ImmutableList<String> longVoteCastReturnCodesVector_4;
	private ImmutableList<String> longVoteCastReturnCodesVector_3;

	@BeforeEach
	void setUp() {
		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final int numberOfVotingOptions = 10;
		encryptedPreChoiceReturnCodesVector_4 = GroupVector.of(elGamal.neutralElement(numberOfVotingOptions, gqGroup),
				elGamal.neutralElement(numberOfVotingOptions, gqGroup),
				elGamal.neutralElement(numberOfVotingOptions, gqGroup),
				elGamal.neutralElement(numberOfVotingOptions, gqGroup));

		preVoteCastReturnCodes4G1 = GroupVector.of(gqGroup.getGenerator(), gqGroup.getGenerator(), gqGroup.getGenerator(),
				gqGroup.getGenerator());

		preVoteCastReturnCodes3G1 = GroupVector.of(gqGroup.getGenerator(), gqGroup.getGenerator(),
				gqGroup.getGenerator());

		preVoteCastReturnCodes4G2 = GroupVector.of(otherGqGroup.getGenerator(), otherGqGroup.getGenerator(),
				otherGqGroup.getGenerator(),
				otherGqGroup.getGenerator());

		longVoteCastReturnCodesVector_4 = ImmutableList.of("lVCC1", "lVCC2", "lVCC3", "longVCC4");

		longVoteCastReturnCodesVector_3 = ImmutableList.of("lVCC1", "lVCC2", "lVCC3");
	}

	@Test
	@DisplayName("The Vector encrypted pre-Choice Return Codes null")
	void outputWithNullEncryptedPreChoiceReturnCodes() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(null)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G1)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_4);

		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("The Vector pre-Choice Return Codes null")
	void outputWithNullPreVoteCastReturnCodes() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(null)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_4);

		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("The Vector long Vote Cast Return Codes null")
	void outputWithNullLongVoteCastReturnCodesVector() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G1)
				.setLongVoteCastReturnCodesAllowList(null);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("The Vector Encrypted Pre-Choice Return Codes empty")
	void outputWithEmptyPreChoiceReturnCodes() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(GroupVector.from(ImmutableList.emptyList()))
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G1)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_3);

		final Exception exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "The vector of encrypted pre-Choice Return Codes must have more than zero elements.";
		final String actualMessage = exception.getMessage();

		assertEquals(expectedMessage, actualMessage);
	}

	@Test
	@DisplayName("The Vector of pre-Vote Cast Return Codes empty")
	void outputWithEmptyPreVoteCastReturnCodes() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(GroupVector.from(ImmutableList.emptyList()))
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_3);

		final Exception exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The vector of pre-Vote Cast Return Codes is of incorrect size [size: expected: %s, actual: %s].",
				encryptedPreChoiceReturnCodesVector_4.size(), 0);
		final String actualMessage = exception.getMessage();

		assertEquals(expectedMessage, actualMessage);
	}

	@Test
	@DisplayName("Vector of long Vote Cast Return Codes empty")
	void outputWithEmptyLongVoteCastReturnCodesVector() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G1)
				.setLongVoteCastReturnCodesAllowList(ImmutableList.emptyList());

		final Exception exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The long Vote Cast Return Codes allow list is of incorrect size [size: expected: %s, "
						+ "actual: %s].", encryptedPreChoiceReturnCodesVector_4.size(), 0);
		final String actualMessage = exception.getMessage();

		assertEquals(expectedMessage, actualMessage);
	}

	@Test
	@DisplayName("Vector of pre-Vote Cast Return Codes is of incorrect size")
	void buildInputWithWrongChoiceReturnCodesMatrixColumnSize() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes3G1)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_4);

		final Exception exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The vector of pre-Vote Cast Return Codes is of incorrect size [size: expected: %s, actual: %s].",
				encryptedPreChoiceReturnCodesVector_4.size(), preVoteCastReturnCodes3G1.size());
		final String actualMessage = exception.getMessage();

		assertEquals(expectedMessage, actualMessage);
	}

	@Test
	@DisplayName("Vector of long Vote Cast Return Codes is of incorrect size")
	void buildInputWithWrongLongVoteCastReturnCodesSize() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G1)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_3);

		final Exception exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The long Vote Cast Return Codes allow list is of incorrect size [size: expected: %s, actual: %s].",
				encryptedPreChoiceReturnCodesVector_4.size(), longVoteCastReturnCodesVector_3.size());
		final String actualMessage = exception.getMessage();

		assertEquals(expectedMessage, actualMessage);
	}

	@Test
	@DisplayName("the Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes have different Gd groups")
	void buildInputWithWrongConfirmationKeysMatrixRowSize() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G2)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_4);

		final Exception exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "The vector of encrypted pre-Choice Return Codes and the vector of pre-Vote Cast Return Codes do not have the same group order.";
		final String actualMessage = exception.getMessage();

		assertEquals(expectedMessage, actualMessage);
	}

	@Test
	@DisplayName("output for input with same size and Gd group")
	void outputWithCorrectValues() {
		final CombineEncLongCodeSharesOutput.Builder builder = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector_4)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodes4G1)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesVector_4);

		final CombineEncLongCodeSharesOutput output = builder.build();

		assertEquals(encryptedPreChoiceReturnCodesVector_4, output.getEncryptedPreChoiceReturnCodesVector(),
				"EncryptedPreChoiceReturnCodesVector expected");
		assertEquals(preVoteCastReturnCodes4G1, output.getPreVoteCastReturnCodesVector(),
				"PreVoteCastReturnCodesVector expected");
		assertEquals(longVoteCastReturnCodesVector_4, output.getLongVoteCastReturnCodesAllowList(),
				"LongVoteCastReturnCodesVector expected");
	}
}