/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
package ch.post.it.evoting.cryptolib.mathematical.groups.activity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.Exponent;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpSubgroup;

class ExponentCompressorTest {

	private static BigInteger q;
	private static ExponentCompressor<ZpSubgroup> compressor;

	@BeforeAll
	static void setUp() throws GeneralCryptoLibException {

		final BigInteger p = new BigInteger("23");
		q = new BigInteger("11");
		final BigInteger g = new BigInteger("2");

		final ZpSubgroup group = new ZpSubgroup(g, p, q);

		compressor = new ExponentCompressor<>(group);
	}

	@Test
	void attemptToCreateCompressorWithNullGroupThenException() {
		assertThrows(GeneralCryptoLibException.class, () -> new ExponentCompressor<ZpSubgroup>(null));
	}

	@Test
	void attempToCompressNullListThenException() {
		assertThrows(GeneralCryptoLibException.class, () -> compressor.compress(null));
	}

	@Test
	void attempToCompressEmptyListThenException() {
		final List<Exponent> emptyListExponents = new ArrayList<>();

		assertThrows(GeneralCryptoLibException.class, () -> compressor.compress(emptyListExponents));
	}

	@Test
	void givenListExponentsTotalValueLessThanQWhenCompressThenOK() throws GeneralCryptoLibException {
		final List<Exponent> listExponents = getListExponentsTotalValuesLessThenQ();

		final Exponent result = compressor.compress(listExponents);

		final Exponent expectedResult = new Exponent(q, new BigInteger("9"));

		final String errorMsg = "The compressed exponent did not have the expected value";
		assertEquals(expectedResult, result, errorMsg);
	}

	@Test
	void givenListExponentsTotalValueGreaterThanQWhenCompressThenOK() throws GeneralCryptoLibException {
		final List<Exponent> listExponents = getListExponentsTotalValuesGreaterThenQ();

		final Exponent result = compressor.compress(listExponents);

		final Exponent expectedResult = new Exponent(q, new BigInteger("3"));

		final String errorMsg = "The compressed exponent did not have the expected value";
		assertEquals(expectedResult, result, errorMsg);
	}

	@Test
	void givenListContainingExponentFromOtherGroupWhenCompressThenException() throws GeneralCryptoLibException {
		final BigInteger otherQ = new BigInteger("3");
		final Exponent exponentOtherGroup = new Exponent(otherQ, new BigInteger("2"));

		final List<Exponent> listExponents = getListExponentsTotalValuesGreaterThenQ();
		listExponents.add(exponentOtherGroup);

		assertThrows(GeneralCryptoLibException.class, () -> compressor.compress(listExponents));
	}

	@Test
	void givenNegativeNumRequiredExponentsWhenBuildNewListThenException() throws GeneralCryptoLibException {
		final List<Exponent> originalList = getListExponents();
		final int numRequired = -1;

		assertThrows(GeneralCryptoLibException.class, () -> compressor.buildListWithCompressedFinalElement(numRequired, originalList));
	}

	@Test
	void givenNullListWhenBuildNewListThenException() {
		final int numRequired = 2;

		assertThrows(GeneralCryptoLibException.class, () -> compressor.buildListWithCompressedFinalElement(numRequired, null));
	}

	@Test
	void givenEmptyListWhenBuildNewListThenException() {
		final List<Exponent> emptyList = new ArrayList<>();
		final int numRequired = 2;

		assertThrows(GeneralCryptoLibException.class, () -> compressor.buildListWithCompressedFinalElement(numRequired, emptyList));
	}

	@Test
	void givenListAndNumRequiredExponentsWhenBuildNewListThenOK() throws GeneralCryptoLibException {
		final List<Exponent> originalList = getListExponents();
		final int numRequired = 2;

		final List<Exponent> newList = compressor.buildListWithCompressedFinalElement(numRequired, originalList);

		final List<Exponent> expectedList = getExpectedCompressedList();

		String errorMsg = "The created compressed list was not the expected size, expected: " + numRequired + ", but was: " + newList.size();
		assertEquals(numRequired, newList.size(), errorMsg);

		errorMsg = "The created compressed did not have the expected values, expected: " + expectedList + ", but was: " + newList;
		assertEquals(expectedList, newList, errorMsg);
	}

	@Test
	void moreElementsThanExisting() throws GeneralCryptoLibException {
		final List<Exponent> originalList = getListExponents();
		final int numRequired = 102;

		assertThrows(GeneralCryptoLibException.class, () -> compressor.buildListWithCompressedFinalElement(numRequired, originalList));
	}

	@Test
	void differentGroupElementTest() throws GeneralCryptoLibException {
		final BigInteger otherQ = new BigInteger("4");
		final Exponent exponentOtherGroup = new Exponent(otherQ, new BigInteger("2"));

		final List<Exponent> lst = new ArrayList<>();

		final List<Exponent> originalList = getListExponents();
		lst.add(exponentOtherGroup);
		lst.addAll(originalList);
		final int numRequired = 2;

		assertThrows(GeneralCryptoLibException.class, () -> compressor.buildListWithCompressedFinalElement(numRequired, lst));
	}

	private List<Exponent> getListExponentsTotalValuesLessThenQ() throws GeneralCryptoLibException {

		final Exponent exponent2 = new Exponent(q, new BigInteger("2"));
		final Exponent exponent3 = new Exponent(q, new BigInteger("3"));
		final Exponent exponent4 = new Exponent(q, new BigInteger("4"));

		final List<Exponent> listExponents = new ArrayList<>();

		listExponents.add(exponent2);
		listExponents.add(exponent3);
		listExponents.add(exponent4);

		return listExponents;
	}

	private List<Exponent> getListExponentsTotalValuesGreaterThenQ() throws GeneralCryptoLibException {

		final Exponent exponent2 = new Exponent(q, new BigInteger("2"));
		final Exponent exponent3 = new Exponent(q, new BigInteger("3"));
		final Exponent exponent4 = new Exponent(q, new BigInteger("4"));
		final Exponent exponent5 = new Exponent(q, new BigInteger("5"));

		final List<Exponent> listExponents = new ArrayList<>();

		listExponents.add(exponent2);
		listExponents.add(exponent3);
		listExponents.add(exponent4);
		listExponents.add(exponent5);

		return listExponents;
	}

	private List<Exponent> getListExponents() throws GeneralCryptoLibException {

		final Exponent exponent2 = new Exponent(q, new BigInteger("2"));
		final Exponent exponent3 = new Exponent(q, new BigInteger("3"));
		final Exponent exponent4 = new Exponent(q, new BigInteger("4"));
		final Exponent exponent5 = new Exponent(q, new BigInteger("5"));
		final Exponent exponent6 = new Exponent(q, new BigInteger("6"));

		final List<Exponent> listExponents = new ArrayList<>();

		listExponents.add(exponent2);
		listExponents.add(exponent3);
		listExponents.add(exponent4);
		listExponents.add(exponent5);
		listExponents.add(exponent6);

		return listExponents;
	}

	private List<Exponent> getExpectedCompressedList() throws GeneralCryptoLibException {

		final Exponent exponent2 = new Exponent(q, new BigInteger("2"));
		final Exponent exponent7 = new Exponent(q, new BigInteger("7"));

		final List<Exponent> listExponents = new ArrayList<>();

		listExponents.add(exponent2);
		listExponents.add(exponent7);

		return listExponents;
	}
}
