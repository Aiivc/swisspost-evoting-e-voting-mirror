/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.setup.domain.PrimesMappingTableEntrySubset;

@DisplayName("GenSetupDataInput constructed with")
class GenSetupDataInputTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final GqGroup group = GroupTestData.getLargeGqGroup();
	private static final String seed = "NE_20231124_TT05";
	private Map<String, List<PrimesMappingTableEntrySubset>> optionsInformation;
	private Map<String, List<PrimesMappingTableEntrySubset>> invalidOptionsInformation;

	@BeforeEach
	void setUp() {
		final List<String> verificationCardSetIds = List.of(
				random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet)
		);
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTableVcs0 = genPrimesMappingTable(group, 4, 1).getPTable();
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTableVcs1 = genPrimesMappingTable(group, 2, 2).getPTable();
		optionsInformation = Map.of(
				verificationCardSetIds.get(0), pTableVcs0.stream()
						.map(entry -> new PrimesMappingTableEntrySubset(entry.actualVotingOption(), entry.semanticInformation(),
								entry.correctnessInformation()))
						.toList(),
				verificationCardSetIds.get(1), pTableVcs1.stream()
						.map(entry -> new PrimesMappingTableEntrySubset(entry.actualVotingOption(), entry.semanticInformation(),
								entry.correctnessInformation()))
						.toList()
		);
		invalidOptionsInformation = Map.of(
				verificationCardSetIds.get(0), pTableVcs0.stream()
						.map(entry -> new PrimesMappingTableEntrySubset(entry.actualVotingOption(), entry.semanticInformation(),
								entry.correctnessInformation()))
						.toList(),
				"invalid UUID", pTableVcs1.stream()
						.map(entry -> new PrimesMappingTableEntrySubset(entry.actualVotingOption(), entry.semanticInformation(),
								entry.correctnessInformation()))
						.toList()
		);
	}

	@Test
	@DisplayName("any null parameter throws NullPointerException")
	void anyNullParamThrows() {
		assertThrows(NullPointerException.class, () -> new GenSetupDataInput(null, optionsInformation));
		assertThrows(NullPointerException.class, () -> new GenSetupDataInput(seed, null));
	}

	@Test
	@DisplayName("invalid seed throws FailedValidationException")
	void invalidSeedThrows() {
		final String wrongSizeSeed = "NE_20231124_TT055";
		FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new GenSetupDataInput(wrongSizeSeed, optionsInformation));
		String expected = String.format("The seed doesn't comply with the required format. [seed: %s]", wrongSizeSeed);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());

		final String invalidDateSeed = "NE_20231324_TT05";
		exception = assertThrows(FailedValidationException.class,
				() -> new GenSetupDataInput(invalidDateSeed, optionsInformation));
		expected = String.format("The seed doesn't comply with the required format. [seed: %s]", invalidDateSeed);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());

	}

	@Test
	@DisplayName("invalid options information throws FailedValidationException")
	void invalidOptionsInformationThrows() {
		assertThrows(FailedValidationException.class, () -> new GenSetupDataInput(seed, invalidOptionsInformation));

	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParamsDoesNotThrow() {
		assertDoesNotThrow(() -> new GenSetupDataInput(seed, optionsInformation));
	}

}