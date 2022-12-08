/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.controlcomponents.voting.SetupComponentPublicKeysEntity;
import ch.post.it.evoting.cryptoprimitives.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.SecurityLevelTestingOnly;

@SecurityLevelTestingOnly
@DisplayName("SetupComponentPublicKeysServiceTest")
class SetupComponentPublicKeysServiceTest {

	private static final ObjectMapper objectMapper = mock(ObjectMapper.class);
	private static final SetupComponentPublicKeysRepository SETUP_COMPONENT_PUBLIC_KEYS_REPOSITORY = mock(SetupComponentPublicKeysRepository.class);
	private static final ElectionEventService electionEventService = mock(ElectionEventService.class);
	private static final BallotBoxService ballotBoxService = mock(BallotBoxService.class);

	private static SetupComponentPublicKeysService setupComponentPublicKeysService;
	private static SetupComponentPublicKeys setupComponentPublicKeys;
	private static String electionEventId;

	@BeforeAll
	static void setUpAll() throws IOException {
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final URL setupComponentPublicKeysPayloadUrl = SetupComponentPublicKeysServiceTest.class.getResource(
				"/configuration/setupkeys/setup-component-public-keys-payload.json");
		final GqGroup encryptionParameters;
		final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload = mapper.readValue(setupComponentPublicKeysPayloadUrl,
				SetupComponentPublicKeysPayload.class);
		setupComponentPublicKeys = setupComponentPublicKeysPayload.getSetupComponentPublicKeys();
		encryptionParameters = setupComponentPublicKeysPayload.getEncryptionGroup();
		electionEventId = setupComponentPublicKeysPayload.getElectionEventId();
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionParameters);

		final SetupComponentPublicKeysEntity electionContextEntity = new SetupComponentPublicKeysEntity.Builder()
				.setElectionEventEntity(electionEventEntity)
				.setCombinedControlComponentPublicKey(mapper.writeValueAsBytes(setupComponentPublicKeys.combinedControlComponentPublicKeys()))
				.setElectoralBoardPublicKey(mapper.writeValueAsBytes(setupComponentPublicKeys.electoralBoardPublicKey()))
				.setElectoralBoardSchnorrProofs(mapper.writeValueAsBytes(setupComponentPublicKeys.electoralBoardSchnorrProofs()))
				.setElectionPublicKey(mapper.writeValueAsBytes(setupComponentPublicKeys.electionPublicKey()))
				.setChoiceReturnCodesEncryptionPublicKey(mapper.writeValueAsBytes(setupComponentPublicKeys.choiceReturnCodesEncryptionPublicKey()))
				.build();

		when(SETUP_COMPONENT_PUBLIC_KEYS_REPOSITORY.save(any())).thenReturn(new SetupComponentPublicKeysEntity());
		when(SETUP_COMPONENT_PUBLIC_KEYS_REPOSITORY.findByElectionEventId(electionEventId)).thenReturn(
				Optional.ofNullable(electionContextEntity));
		when(electionEventService.getElectionEventEntity(electionEventId)).thenReturn(electionEventEntity);
		when(ballotBoxService.saveFromContexts(any())).thenReturn(Collections.emptyList());
		when(electionEventService.getEncryptionGroup(any())).thenReturn(encryptionParameters);

		setupComponentPublicKeysService = new SetupComponentPublicKeysService(mapper, electionEventService, SETUP_COMPONENT_PUBLIC_KEYS_REPOSITORY);
	}

	@Test
	@DisplayName("saving with failed serialization of SetupComponentPublicKeys throws UncheckedIOException")
	void failedToSerializeElectionEventContextThrows() throws JsonProcessingException {
		when(objectMapper.writeValueAsBytes(any())).thenThrow(JsonProcessingException.class);
		setupComponentPublicKeysService = new SetupComponentPublicKeysService(objectMapper, electionEventService, SETUP_COMPONENT_PUBLIC_KEYS_REPOSITORY);
		final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> setupComponentPublicKeysService.save(electionEventId, setupComponentPublicKeys));
		assertEquals("Failed to serialize setup component public keys.", exception.getMessage());
	}

	@Test
	@DisplayName("saving with valid SetupComponentPublicKeys does not throw")
	void savingValidElectionEventContextDoesNotThrow() {
		setupComponentPublicKeysService.save(electionEventId, setupComponentPublicKeys);
		verify(SETUP_COMPONENT_PUBLIC_KEYS_REPOSITORY, times(1)).save(any());
	}

	@Test
	@DisplayName("loading non existing SetupComponentPublicKeys throws IllegalStateException")
	void loadNonExistingThrows() {
		final String nonExistingElectionId = "e77dbe3c70874ea584c490a0c6ac0ca4";
		final IllegalStateException exceptionCcm = assertThrows(IllegalStateException.class,
				() -> setupComponentPublicKeysService.getSetupComponentPublicKeysEntity(nonExistingElectionId));
		assertEquals(String.format("Setup component public keys entity not found. [electionEventId: %s]", nonExistingElectionId),
				Throwables.getRootCause(exceptionCcm).getMessage());
	}
}
