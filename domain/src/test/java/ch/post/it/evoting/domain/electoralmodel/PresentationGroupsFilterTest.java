/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.electoralmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AnswerType;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.BallotQuestion;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Election;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardAnswer;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

@DisplayName("PresentationGroupsFilter")
class PresentationGroupsFilterTest {

	private static ExpectedText expectedText(final String identification, final int position) {
		return new ExpectedText(identification, position);
	}

	private static ExpectedGroup expectedGroup(final List<ExpectedText> votes, final List<ExpectedText> elections) {
		return new ExpectedGroup(votes, elections);
	}

	/**
	 * Asserts that the given, actual presentation groups match the given, expected ones, in order: same number of groups, and for each group, the
	 * same votes texts and elections texts identifications and positions, in order.
	 */
	private static void assertGroups(final ImmutableList<PresentationGroup> actual, final ExpectedGroup... expected) {
		assertEquals(expected.length, actual.size());
		IntStream.range(0, expected.length).forEach(i -> {
			final PresentationGroup actualGroup = actual.get(i);
			final ExpectedGroup expectedGroup = expected[i];

			assertEquals(i + 1, actualGroup.position());

			assertEquals(expectedGroup.votes().size(), actualGroup.votesTexts().size());
			IntStream.range(0, expectedGroup.votes().size()).forEach(v -> {
				assertEquals(expectedGroup.votes().get(v).identification(), actualGroup.votesTexts().get(v).voteIdentification());
				assertEquals(expectedGroup.votes().get(v).position(), actualGroup.votesTexts().get(v).votePosition());
			});

			assertEquals(expectedGroup.elections().size(), actualGroup.electionsTexts().size());
			IntStream.range(0, expectedGroup.elections().size()).forEach(e -> {
				assertEquals(expectedGroup.elections().get(e).identification(), actualGroup.electionsTexts().get(e).electionGroupIdentification());
				assertEquals(expectedGroup.elections().get(e).position(), actualGroup.electionsTexts().get(e).electionGroupPosition());
			});
		});
	}

	private static PresentationGroup presentationGroup(final int position, final ImmutableList<VoteTexts> votesTexts,
			final ImmutableList<ElectionTexts> electionsTexts) {
		return new PresentationGroup(UUID.randomUUID().toString(), languageMap(), position, false, votesTexts, electionsTexts);
	}

	private static VoteTexts voteTexts(final String voteIdentification, final String domainOfInfluence, final int votePosition) {
		final int answerPosition = 1;
		final StandardAnswer answer = new StandardAnswer(UUID.randomUUID().toString(), answerPosition, AnswerType.YES, languageMap());

		final int ballotPosition = 1;
		final String questionNumber = "1";
		final Ballot ballot = new StandardBallot(UUID.randomUUID().toString(), ballotPosition, UUID.randomUUID().toString(), questionNumber,
				new BallotQuestion(languageMap()), ImmutableList.of(answer));

		return new VoteTexts(voteIdentification, domainOfInfluence, votePosition, languageMap(), ImmutableList.of(ballot),
				ImmutableList.emptyList());
	}

	private static ElectionTexts electionTexts(final String electionGroupIdentification, final String domainOfInfluence,
			final int electionGroupPosition) {
		final int typeOfElection = 1;
		final int numberOfMandates = 1;
		final int candidateAccumulation = 1;
		final int minimalCandidateSelectionInList = 1;
		final Election election = new Election(electionGroupIdentification, typeOfElection, languageMap(), languageMap(), electionGroupPosition,
				numberOfMandates, false, candidateAccumulation, minimalCandidateSelectionInList, ImmutableList.emptyList());

		// The number of empty positions must match the election's numberOfMandates.
		final int positionOnList = 1;
		final EmptyPosition emptyPosition = new EmptyPosition(UUID.randomUUID().toString(), positionOnList, languageMap());
		final String listIndentureNumber = "1";
		final EmptyList emptyList = new EmptyList(UUID.randomUUID().toString(), listIndentureNumber, languageMap(), ImmutableList.of(emptyPosition));
		final ElectionInformation electionInformation = new ElectionInformation(election, ImmutableList.emptyList(), ImmutableList.emptyList(),
				emptyList, ImmutableList.emptyList(), ImmutableList.emptyList(), ImmutableList.emptyList(), ImmutableList.emptyList());

		return new ElectionTexts(electionGroupIdentification, domainOfInfluence, electionGroupPosition, ImmutableList.of(electionInformation));
	}

	private static ImmutableMap<Language, String> languageMap() {
		return ImmutableMap.of(Language.DE, "de", Language.FR, "fr", Language.IT, "it", Language.RM, "rm");
	}

	private record ExpectedText(String identification, int position) {
	}

	private record ExpectedGroup(List<ExpectedText> votes, List<ExpectedText> elections) {
	}

	@Nested
	@DisplayName("filterAndReindexByDomainOfInfluence with")
	class FilterAndReindexByDomainOfInfluenceTest {

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1");
			final ImmutableList<PresentationGroup> emptyPresentationGroups = ImmutableList.emptyList();

			assertThrows(NullPointerException.class,
					() -> PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(null, domainsOfInfluence));
			assertThrows(NullPointerException.class,
					() -> PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(emptyPresentationGroups, null));
		}

		@Test
		@DisplayName("no presentation groups returns an empty list")
		void noPresentationGroups() {
			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					ImmutableList.emptyList(), ImmutableList.of("doi_1"));

			assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("no matching domain of influence drops all presentation groups")
		void noMatchingDomainOfInfluence() {
			final PresentationGroup presentationGroup = presentationGroup(1, ImmutableList.emptyList(),
					ImmutableList.of(electionTexts("e_1", "doi_1", 1)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(presentationGroup);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_9");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("partially matching domains of influence filters and re-indexes, preserving the interleaved order")
		void partiallyMatchingDomainsOfInfluence() {
			final PresentationGroup pg1 = presentationGroup(1, ImmutableList.emptyList(),
					ImmutableList.of(electionTexts("e_1", "doi_1", 1)));

			final PresentationGroup pg2 = presentationGroup(2,
					ImmutableList.of(voteTexts("pv_1", "doi_2", 2), voteTexts("pv_2", "doi_3", 4)),
					ImmutableList.of(electionTexts("e_2", "doi_3", 3)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg1, pg2);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_3");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertEquals(1, result.size());

			final PresentationGroup reindexedPg2 = result.getFirst();
			assertEquals(1, reindexedPg2.position());

			assertEquals(1, reindexedPg2.electionsTexts().size());
			assertEquals("e_2", reindexedPg2.electionsTexts().getFirst().electionGroupIdentification());
			assertEquals(1, reindexedPg2.electionsTexts().getFirst().electionGroupPosition());

			assertEquals(1, reindexedPg2.votesTexts().size());
			assertEquals("pv_2", reindexedPg2.votesTexts().getFirst().voteIdentification());
			assertEquals(2, reindexedPg2.votesTexts().getFirst().votePosition());
		}

		@Test
		@DisplayName("all texts matching re-indexes positions to a contiguous, 1-based sequence")
		void allTextsMatching() {
			final PresentationGroup pg1 = presentationGroup(5, ImmutableList.of(voteTexts("pv_1", "doi_1", 10)), ImmutableList.emptyList());

			final PresentationGroup pg2 = presentationGroup(8, ImmutableList.emptyList(),
					ImmutableList.of(electionTexts("e_1", "doi_1", 20)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg1, pg2);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertEquals(2, result.size());

			final PresentationGroup reindexedPg1 = result.get(0);
			assertEquals(1, reindexedPg1.position());
			assertEquals(1, reindexedPg1.votesTexts().getFirst().votePosition());

			final PresentationGroup reindexedPg2 = result.get(1);
			assertEquals(2, reindexedPg2.position());
			assertEquals(2, reindexedPg2.electionsTexts().getFirst().electionGroupPosition());
		}

		@Test
		@DisplayName("presentation groups out of order are processed in position order")
		void presentationGroupsOutOfOrder() {
			final PresentationGroup pg2 = presentationGroup(2, ImmutableList.of(voteTexts("pv_2", "doi_1", 2)), ImmutableList.emptyList());
			final PresentationGroup pg1 = presentationGroup(1, ImmutableList.of(voteTexts("pv_1", "doi_1", 1)), ImmutableList.emptyList());

			// pg2 is passed in before pg1, even though its original position is greater.
			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg2, pg1);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertEquals(2, result.size());
			assertEquals("pv_1", result.get(0).votesTexts().getFirst().voteIdentification());
			assertEquals("pv_2", result.get(1).votesTexts().getFirst().voteIdentification());
		}

		@Test
		@DisplayName("well-formed presentation groups with all domains of influence provided are returned unchanged")
		void allDomainsOfInfluenceProvided() {
			final PresentationGroup pg1 = presentationGroup(1, ImmutableList.of(voteTexts("pv_1", "doi_1", 1)),
					ImmutableList.of(electionTexts("e_1", "doi_2", 2)));
			final PresentationGroup pg2 = presentationGroup(2, ImmutableList.emptyList(), ImmutableList.of(electionTexts("e_2", "doi_3", 3)));
			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg1, pg2);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1", "doi_2", "doi_3");

			// The input is already well-formed: contiguous, 1-based presentation group positions and a contiguous, 1-based, interleaved text
			// position sequence. Providing every domain of influence present in the input must therefore be a no-op.
			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertEquals(presentationGroups, result);
		}

		@Test
		@DisplayName("multiple presentation groups with one election each")
		void multiplePresentationGroupsWithOneElectionEach() {
			final PresentationGroup pg1 = presentationGroup(1, ImmutableList.emptyList(), ImmutableList.of(electionTexts("e_1", "doi_1", 1)));
			final PresentationGroup pg2 = presentationGroup(2, ImmutableList.emptyList(), ImmutableList.of(electionTexts("e_2", "doi_2", 2)));
			final PresentationGroup pg3 = presentationGroup(3, ImmutableList.emptyList(), ImmutableList.of(electionTexts("e_3", "doi_3", 3)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg1, pg2, pg3);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1", "doi_3");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertGroups(result,
					expectedGroup(List.of(), List.of(expectedText("e_1", 1))),
					expectedGroup(List.of(), List.of(expectedText("e_3", 2))));
		}

		@Test
		@DisplayName("multiple presentation groups with one popular vote each")
		void multiplePresentationGroupsWithOnePopularVoteEach() {
			final PresentationGroup pg1 = presentationGroup(1, ImmutableList.of(voteTexts("pv_1", "doi_1", 1)), ImmutableList.emptyList());
			final PresentationGroup pg2 = presentationGroup(2, ImmutableList.of(voteTexts("pv_2", "doi_2", 2)), ImmutableList.emptyList());
			final PresentationGroup pg3 = presentationGroup(3, ImmutableList.of(voteTexts("pv_3", "doi_3", 3)), ImmutableList.emptyList());

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg1, pg2, pg3);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_2");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertGroups(result, expectedGroup(List.of(expectedText("pv_2", 1)), List.of()));
		}

		@Test
		@DisplayName("single presentation group with only multiple popular votes")
		void singlePresentationGroupWithOnlyPopularVotes() {
			final PresentationGroup pg = presentationGroup(1,
					ImmutableList.of(voteTexts("pv_1", "doi_1", 1), voteTexts("pv_2", "doi_2", 2), voteTexts("pv_3", "doi_3", 3)),
					ImmutableList.emptyList());

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1", "doi_3");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertGroups(result, expectedGroup(List.of(expectedText("pv_1", 1), expectedText("pv_3", 2)), List.of()));
		}

		@Test
		@DisplayName("single presentation group with only elections")
		void singlePresentationGroupWithOnlyElections() {
			final PresentationGroup pg = presentationGroup(1, ImmutableList.emptyList(),
					ImmutableList.of(electionTexts("e_1", "doi_1", 1), electionTexts("e_2", "doi_2", 2), electionTexts("e_3", "doi_3", 3)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1", "doi_3");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertGroups(result, expectedGroup(List.of(), List.of(expectedText("e_1", 1), expectedText("e_3", 2))));
		}

		@Test
		@DisplayName("single presentation group with interleaved elections and popular votes")
		void singlePresentationGroupWithInterleavedElectionsAndPopularVotes() {
			final PresentationGroup pg = presentationGroup(1, ImmutableList.of(voteTexts("pv_1", "doi_1", 1), voteTexts("pv_2", "doi_3", 3)),
					ImmutableList.of(electionTexts("e_1", "doi_2", 2), electionTexts("e_2", "doi_1", 4)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(pg);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doi_1");

			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertGroups(result, expectedGroup(List.of(expectedText("pv_1", 1)), List.of(expectedText("e_2", 2))));
		}

		@ParameterizedTest(name = "domains of influence {0}")
		@MethodSource("domainOfInfluenceCombinations")
		@DisplayName("all combinations of domains of influence")
		void domainOfInfluenceCombinations(final ImmutableList<String> domainsOfInfluence, final List<ExpectedGroup> expectedGroups) {
			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					toyPresentationGroups(), domainsOfInfluence);

			assertGroups(result, expectedGroups.toArray(new ExpectedGroup[0]));
		}

		@ParameterizedTest(name = "domains of influence order {0}")
		@MethodSource("domainOfInfluencePermutations")
		@DisplayName("order of the domains of influence does not affect the result")
		void domainOfInfluenceOrderDoesNotMatter(final ImmutableList<String> domainsOfInfluence) {
			final ImmutableList<PresentationGroup> presentationGroups = toyPresentationGroups();
			final ImmutableList<String> allDomainsOfInfluence = ImmutableList.of("doi_1", "doi_2", "doi_3");

			final ImmutableList<PresentationGroup> reference = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, allDomainsOfInfluence);
			final ImmutableList<PresentationGroup> result = PresentationGroupsFilter.filterAndReindexByDomainOfInfluence(
					presentationGroups, domainsOfInfluence);

			assertEquals(reference, result);
		}

		private static Stream<Arguments> domainOfInfluencePermutations() {
			return Stream.of(
					Arguments.of(ImmutableList.of("doi_1", "doi_2", "doi_3")),
					Arguments.of(ImmutableList.of("doi_1", "doi_3", "doi_2")),
					Arguments.of(ImmutableList.of("doi_2", "doi_1", "doi_3")),
					Arguments.of(ImmutableList.of("doi_2", "doi_3", "doi_1")),
					Arguments.of(ImmutableList.of("doi_3", "doi_1", "doi_2")),
					Arguments.of(ImmutableList.of("doi_3", "doi_2", "doi_1"))
			);
		}

		/**
		 * pg_1 (position 1): election e_1 (doi_1, position 1). pg_2 (position 2): vote pv_1 (doi_2, position 2), election e_2 (doi_3, position 3),
		 * vote pv_2 (doi_3, position 4).
		 */
		private static ImmutableList<PresentationGroup> toyPresentationGroups() {
			final PresentationGroup pg1 = presentationGroup(1, ImmutableList.emptyList(),
					ImmutableList.of(electionTexts("e_1", "doi_1", 1)));

			final PresentationGroup pg2 = presentationGroup(2,
					ImmutableList.of(voteTexts("pv_1", "doi_2", 2), voteTexts("pv_2", "doi_3", 4)),
					ImmutableList.of(electionTexts("e_2", "doi_3", 3)));

			return ImmutableList.of(pg1, pg2);
		}

		private static Stream<Arguments> domainOfInfluenceCombinations() {
			return Stream.of(
					Arguments.of(ImmutableList.of("doi_1", "doi_2", "doi_3"), List.of(
							expectedGroup(List.of(), List.of(expectedText("e_1", 1))),
							expectedGroup(List.of(expectedText("pv_1", 2), expectedText("pv_2", 4)), List.of(expectedText("e_2", 3))))),
					Arguments.of(ImmutableList.of("doi_1", "doi_2"), List.of(
							expectedGroup(List.of(), List.of(expectedText("e_1", 1))),
							expectedGroup(List.of(expectedText("pv_1", 2)), List.of()))),
					Arguments.of(ImmutableList.of("doi_1", "doi_3"), List.of(
							expectedGroup(List.of(), List.of(expectedText("e_1", 1))),
							expectedGroup(List.of(expectedText("pv_2", 3)), List.of(expectedText("e_2", 2))))),
					Arguments.of(ImmutableList.of("doi_2", "doi_3"), List.of(
							expectedGroup(List.of(expectedText("pv_1", 1), expectedText("pv_2", 3)), List.of(expectedText("e_2", 2))))),
					Arguments.of(ImmutableList.of("doi_1"), List.of(
							expectedGroup(List.of(), List.of(expectedText("e_1", 1))))),
					Arguments.of(ImmutableList.of("doi_2"), List.of(
							expectedGroup(List.of(expectedText("pv_1", 1)), List.of()))),
					Arguments.of(ImmutableList.of("doi_3"), List.of(
							expectedGroup(List.of(expectedText("pv_2", 2)), List.of(expectedText("e_2", 1))))),
					Arguments.of(ImmutableList.emptyList(), List.of())
			);
		}

	}

}
