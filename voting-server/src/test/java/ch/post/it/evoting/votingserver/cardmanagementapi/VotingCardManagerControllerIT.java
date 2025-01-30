/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.cardmanagementapi;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardState;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.ContextHolder;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.TenantService;
import ch.post.it.evoting.votingserver.multitenancy.TenantLookupService;
import ch.post.it.evoting.votingserver.process.ElectionEventContextService;
import ch.post.it.evoting.votingserver.process.ElectionEventService;
import ch.post.it.evoting.votingserver.process.VerificationCardService;
import ch.post.it.evoting.votingserver.process.VotingCardDto;

@WebFluxTest(value = VotingCardManagerController.class)
class VotingCardManagerControllerIT {

	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	@Autowired
	private WebTestClient webTestClient;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private ElectionEventService electionEventService;

	@MockitoBean
	private ElectionEventContextService electionEventContextService;

	@MockitoBean
	private VerificationCardService verificationCardService;

	@MockitoBean
	private ContextHolder contextHolder;

	@MockitoBean
	private TenantLookupService tenantLookupService;

	@MockitoBean
	private TenantService tenantService;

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
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId2, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId3, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId4, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId5, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId6, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId7, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId8, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId9, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()),
				new VotingCardDto(electionEvenId, verificationCardSetId, verificationCardId, votingCardId10, VerificationCardState.CONFIRMED,
						LocalDateTimeUtils.now()));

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

	@Nested
	class getUsedVotingCards {
		final String targetUrl = "/api/v1/votingcardmanager/electionevents/%s/votingcards/used";

		@Test
		void happyPathNoBody() throws JsonProcessingException {
			final String electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

			// Make sure the service knows the event exists.
			when(electionEventService.exists(electionEventId)).thenReturn(true);

			// Make sure a used voting card exists.
			final ImmutableList<UsedVotingCardDTO> usedVotingCards = ImmutableList.of(
					new UsedVotingCardDTO(
							electionEventId,
							RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet),
							RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet),
							RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet),
							VerificationCardState.CONFIRMED,
							LocalDateTimeUtils.now())
			);
			when(verificationCardService.getUsedVotingCardsByElectionEventIdAndByFromLocalDateTime(electionEventId, Optional.empty())).thenReturn(
					usedVotingCards);

			final String URL = String.format(targetUrl, electionEventId);

			final String retrievedJson = webTestClient.post()
					.uri(URL)
					.exchange()
					.expectStatus().isOk()
					.returnResult(String.class)
					.getResponseBody()
					.blockFirst();

			final ImmutableList<UsedVotingCardDTO> retrievedUsedVotingCards = objectMapper.readValue(retrievedJson, new TypeReference<>() {
			});

			assertEquals(usedVotingCards, retrievedUsedVotingCards);
		}

		@Test
		void happyPathWithBody() throws JsonProcessingException {
			final String electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

			// Make sure the service knows the event exists.
			when(electionEventService.exists(electionEventId)).thenReturn(true);

			// Make sure a used voting card exists.
			final LocalDateTime now = LocalDateTimeUtils.now();
			final ImmutableList<UsedVotingCardDTO> usedVotingCards = ImmutableList.of(
					new UsedVotingCardDTO(
							electionEventId,
							RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet),
							RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet),
							RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet),
							VerificationCardState.CONFIRMED,
							now)
			);
			when(verificationCardService.getUsedVotingCardsByElectionEventIdAndByFromLocalDateTime(electionEventId, Optional.of(now))).thenReturn(
					usedVotingCards);

			final String URL = String.format(targetUrl, electionEventId);

			final String retrievedJson = webTestClient.post()
					.uri(URL)
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(objectMapper.writeValueAsString(now))
					.exchange()
					.expectStatus().isOk()
					.returnResult(String.class)
					.getResponseBody()
					.blockFirst();

			final ImmutableList<UsedVotingCardDTO> retrievedUsedVotingCards = objectMapper.readValue(retrievedJson, new TypeReference<>() {
			});

			assertEquals(usedVotingCards, retrievedUsedVotingCards);
		}

		@Test
		void electionEventNotfound() {
			final String electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

			// Make sure the service knows the event exists.
			when(electionEventService.exists(electionEventId)).thenReturn(false);

			final String URL = String.format(targetUrl, electionEventId);

			assertNotNull(webTestClient.post()
					.uri(URL)
					.exchange()
					.expectStatus()
					.isNotFound());
		}

		@Test
		void electionEventIdInvalid() {
			final String invalidElectionEventId = "invalidElectionEventId";

			final String URL = String.format(targetUrl, invalidElectionEventId);

			assertNotNull(webTestClient.post()
					.uri(URL)
					.exchange()
					.expectStatus().isEqualTo(HttpStatus.PRECONDITION_FAILED));
		}

		@Test
		void fromDateInvalid() {
			final String electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

			// Make sure the service knows the event exists.
			when(electionEventService.exists(electionEventId)).thenReturn(true);

			final String URL = String.format(targetUrl, electionEventId);

			final String body = "{from : invalid date}";

			assertNotNull(webTestClient.post()
					.uri(URL)
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.exchange()
					.expectStatus().isEqualTo(HttpStatus.BAD_REQUEST));
		}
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
