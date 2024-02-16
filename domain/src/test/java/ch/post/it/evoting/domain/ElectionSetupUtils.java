/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.UsabilityBase32Alphabet;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.Contest;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributes;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionOption;
import ch.post.it.evoting.evotinglibraries.domain.election.Identifier;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimarySecondaryType;
import ch.post.it.evoting.evotinglibraries.domain.election.Question;

public class ElectionSetupUtils {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	public static List<String> genBlankCorrectnessInformation(final int psi) {
		return IntStream.range(0, psi)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();
	}

	/**
	 * @return a {@link Ballot} representing a simple election with write-ins. There are 4 options where 1 is blank and 1 is write-in.
	 */
	public static Ballot genBallot(final String electionEventId, final String ballotId) {
		final List<ElectionOption> options = List.of(
				new ElectionOption("B50AE2ACFA2573B9C0A24E7FB483A19C", "E6D91886D8F57596EE31D28949CE477C",
						"BLANK|EMPTY_CANDIDATE_POSITION-1", "677"),
				new ElectionOption("063D85D1B62912592F75FEF637472DBD", "A08FFAFBC80EE0AABC3D0F12512B518D",
						"WRITE_IN|WRITE_IN_POSITION-1", "683"),
				new ElectionOption("E7F2F9C36F0A68B35FED994D9520B5A0", "363A386062069E54E97426C7E3D42935",
						"NON_BLANK|Rot|Doris|Doris|1961-11-29", "691"),
				new ElectionOption("37A26D34507470892FD0D87928FACD8C", "B4CE5EFC36556EC0AA98702760E493E1",
						"NON_BLANK|Gelb|Henry|Henry|1954-11-29", "709"));

		final List<ElectionAttributes> attributes = List.of(
				new ElectionAttributes("CF641EC39D9A1E36C0152831E339FF47", "candidates", List.of(), true),
				new ElectionAttributes("363A386062069E54E97426C7E3D42935",
						"b1d85030-9104-48e6-9108-94cf16b8aad8|9bfe1f69-6d35-4966-b281-a5dc39655e3a",
						List.of("CF641EC39D9A1E36C0152831E339FF47", "DCF1074F28742AC2D4100BB23C386C39"), false),
				new ElectionAttributes("B4CE5EFC36556EC0AA98702760E493E1",
						"b1d85030-9104-48e6-9108-94cf16b8aad8|b5c605ec-9398-41d9-b934-006c548381c3",
						List.of("CF641EC39D9A1E36C0152831E339FF47", "8596688335D97699895E93F72A233AC9"), false),
				new ElectionAttributes("E6D91886D8F57596EE31D28949CE477C", "7a31df2c-f3fe-3187-8e3f-a88e31582a64",
						List.of("CF641EC39D9A1E36C0152831E339FF47"), false),
				new ElectionAttributes("A08FFAFBC80EE0AABC3D0F12512B518D", "WRITE_IN_7a31df2c-f3fe-3187-8e3f-a88e31582a64",
						List.of("CF641EC39D9A1E36C0152831E339FF47"), false),
				new ElectionAttributes("DCF1074F28742AC2D4100BB23C386C39", "list_for_9bfe1f69-6d35-4966-b281-a5dc39655e3a", List.of(), false),
				new ElectionAttributes("8596688335D97699895E93F72A233AC9", "list_for_b5c605ec-9398-41d9-b934-006c548381c3", List.of(), false)
		);

		final Question question = new Question(random.genRandomString(Constants.ID_LENGTH, base16Alphabet), 1, 1, 1, true,
				List.of("E6D91886D8F57596EE31D28949CE477C"), List.of("A08FFAFBC80EE0AABC3D0F12512B518D"), "CF641EC39D9A1E36C0152831E339FF47",
				List.of(), "-", false, "-", "", PrimarySecondaryType.STANDARD, List.of(), List.of());

		final Contest contest = new Contest(random.genRandomString(Constants.ID_LENGTH, base16Alphabet), "Beispielwahl mit Write-Ins",
				"Beispielwahl mit Write-Ins", "b1d85030-9104-48e6-9108-94cf16b8aad8", "listsAndCandidates", true, options, attributes,
				List.of(question));

		return new Ballot(ballotId, "ballot_CH_Testurne", "ballot_7228df42-9812-3434-a123-7af149a88672", "ballot_1", "UPDATED",
				new Identifier(electionEventId), List.of(contest));
	}

	public static String genStartVotingKey() {
		final UsabilityBase32Alphabet usabilityBase32Alphabet = UsabilityBase32Alphabet.getInstance();
		final int alphabetSize = usabilityBase32Alphabet.size();
		return IntStream.range(0, Constants.SVK_LENGTH)
				.mapToObj(i -> random.genRandomInteger(alphabetSize))
				.map(usabilityBase32Alphabet::get)
				.collect(Collectors.joining());
	}
}
