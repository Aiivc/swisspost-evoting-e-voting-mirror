/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.cardmanagementapi;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.votingserver.process.VerificationCardService;
import ch.post.it.evoting.votingserver.process.VerificationCardState;
import ch.post.it.evoting.votingserver.process.VotingCardDto;

@WebFluxTest(controllers = VotingCardManagerController.class)
class VotingCardManagerControllerIT {

	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	@Autowired
	private WebTestClient webTestClient;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private VerificationCardService verificationCardService;

	@Test
	void searchHappyPathRest() throws Exception {
		// given
		final String electionEvenId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId2 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId3 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId4 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId5 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId6 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId7 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId8 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId9 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String votingCardId10 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

		final ImmutableList<VotingCardDto> expectedVotingCards = ImmutableList.of(
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId2, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId3, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId4, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId5, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId6, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId7, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId8, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId9, VerificationCardState.CONFIRMED,
						LocalDateTime.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId10, VerificationCardState.CONFIRMED,
						LocalDateTime.now()));

		final String targetUrl = "/api/v1/votingcardmanager/votingcards/query";
		final String url = UriComponentsBuilder.fromUriString(targetUrl)
				.toUriString();
		when(verificationCardService.searchVotingCards(votingCardId)).thenReturn(expectedVotingCards);

		// when
		final String jsonResult = webTestClient.post().uri(url)
				.bodyValue(votingCardId)
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody()
				.blockFirst();

		final ImmutableList<VotingCardDto> actualVotingCards = objectMapper.readValue(jsonResult, new TypeReference<>() {
		});

		// then
		assertEquals(expectedVotingCards, actualVotingCards);
	}

	@TestConfiguration
	static class Configuration {

		@Bean
		ObjectMapper objectMapper() {
			// Override default object mapper instantiated when using WebTestClient.
			return DomainObjectMapper.getNewInstance();
		}
	}
}
