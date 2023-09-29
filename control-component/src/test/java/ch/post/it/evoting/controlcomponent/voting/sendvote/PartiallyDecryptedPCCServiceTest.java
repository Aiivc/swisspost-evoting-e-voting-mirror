/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.voting.sendvote;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.UncheckedIOException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.controlcomponent.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardService;
import ch.post.it.evoting.controlcomponent.VerificationCardSetEntity;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@ExtendWith(MockitoExtension.class)
@DisplayName("PartiallyDecryptedPCCService calling")
class PartiallyDecryptedPCCServiceTest extends TestGroupSetup {

	private static final int l_ID = 32;
	private static final Random random = RandomFactory.createRandom();

	@Spy
	private ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	@Mock
	private VerificationCardService verificationCardService;

	@Mock
	private PartiallyDecryptedPCCRepository partiallyDecryptedPCCRepository;

	@InjectMocks
	private PartiallyDecryptedPCCService partiallyDecryptedPCCService;

	@Nested
	@DisplayName("save with")
	class saveTest {

		private ContextIds contextIds;
		private PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC;

		@BeforeEach
		void setUp() {
			final String electionEventId = random.genRandomBase16String(l_ID);
			final String verificationCardSetId = random.genRandomBase16String(l_ID);
			final String verificationCardId = random.genRandomBase16String(l_ID);
			contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

			final GroupVector<GqElement, GqGroup> exponentiatedGammas = gqGroupGenerator.genRandomGqElementVector(1);

			final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
					zqGroupGenerator.genRandomZqElementMember());

			partiallyDecryptedEncryptedPCC = new PartiallyDecryptedEncryptedPCC(contextIds, 1, exponentiatedGammas,
					GroupVector.of(exponentiationProof));
		}

		@Test
		@DisplayName("null partiallyDecryptedEncryptedPCC throws NullPointerException")
		void nullPCCThrows() {
			assertThrows(NullPointerException.class, () -> partiallyDecryptedPCCService.save(null));
		}

		@Test
		@DisplayName("serialization failing throws UncheckedIOException")
		void serializationFailingThrows() throws JsonProcessingException {
			final String verificationCardId = partiallyDecryptedEncryptedPCC.contextIds().verificationCardId();

			final VerificationCardEntity verificationCardEntity = new VerificationCardEntity();
			when(verificationCardService.getVerificationCardEntity(verificationCardId)).thenReturn(verificationCardEntity);

			when(objectMapper.writeValueAsBytes(partiallyDecryptedEncryptedPCC)).thenThrow(JsonProcessingException.class);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> partiallyDecryptedPCCService.save(partiallyDecryptedEncryptedPCC));
			final String errorMessage = String.format("Failed to serialize partially decrypted encrypted PCC. [contextId: %s]", contextIds);
			assertEquals(errorMessage, exception.getMessage());
		}

		@Test
		@DisplayName("valid partiallyDecryptedEncryptedPCC does not throw")
		void validPartiallyDecryptedEncryptedPCC() {
			final String verificationCardId = partiallyDecryptedEncryptedPCC.contextIds().verificationCardId();

			final VerificationCardEntity verificationCardEntity = new VerificationCardEntity();
			when(verificationCardService.getVerificationCardEntity(verificationCardId)).thenReturn(verificationCardEntity);

			doReturn(null).when(partiallyDecryptedPCCRepository).save(any());

			assertDoesNotThrow(() -> partiallyDecryptedPCCService.save(partiallyDecryptedEncryptedPCC));
			verify(partiallyDecryptedPCCRepository).save(any());
		}

	}

	@Nested
	@DisplayName("get with")
	class getTest {

		private String verificationCardId;

		@BeforeEach
		void setUp() {
			verificationCardId = random.genRandomBase16String(l_ID);
		}

		@Test
		@DisplayName("invalid verification card id throws")
		void invalidVerificationCardIdThrows() {
			assertThrows(FailedValidationException.class, () -> partiallyDecryptedPCCService.get("invalidId"));
			assertThrows(NullPointerException.class, () -> partiallyDecryptedPCCService.get(null));
		}

		@Test
		@DisplayName("partially decrypted pcc not found throws IllegalStateException")
		void partiallyDecryptedPCCNotFoundThrows() {
			when(partiallyDecryptedPCCRepository.findByVerificationCardId(verificationCardId)).thenReturn(Optional.empty());

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> partiallyDecryptedPCCService.get(verificationCardId));
			final String errorMessage = String.format("Partially decrypted encrypted pcc not found. [verificationCardId: %s]", verificationCardId);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("deserialization failing throws UncheckIOException")
		void deserializationFailingThrows() {
			final String verificationCardSetId = random.genRandomBase16String(l_ID);
			final String electionEventId = random.genRandomBase16String(l_ID);
			final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, gqGroup);
			final CombinedCorrectnessInformation combinedCorrectnessInformation = mock(CombinedCorrectnessInformation.class);
			final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId, electionEventEntity,
					combinedCorrectnessInformation);
			final VerificationCardEntity verificationCardEntity = new VerificationCardEntity(verificationCardId, verificationCardSetEntity,
					new byte[] {});
			final PartiallyDecryptedPCCEntity partiallyDecryptedPCCEntity = new PartiallyDecryptedPCCEntity(verificationCardEntity, new byte[] {});
			when(partiallyDecryptedPCCRepository.findByVerificationCardId(verificationCardId)).thenReturn(Optional.of(partiallyDecryptedPCCEntity));

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> partiallyDecryptedPCCService.get(verificationCardId));
			final String errorMessage = String.format("Failed to deserialize partially decrypted encrypted PCC. [verificationCardId: %s]",
					verificationCardId);
			assertEquals(errorMessage, exception.getMessage());
		}

	}

}