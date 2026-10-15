/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static ch.post.it.evoting.votingserver.process.Constants.DUMMY_ELECTION_EVENT_ID;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation;

@ExtendWith(MockitoExtension.class)
@DisplayName("Configure voter portal service")
class ConfigureVoterPortalServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Mock
	private ImageDetectionService imageDetectionService;
	@Mock
	private VoterPortalConfigurationRepository voterPortalConfigurationRepository;
	@Mock
	private DummyVoterPortalConfigurationFileRepository dummyVoterPortalConfigPayloadFileRepository;
	@Mock
	private ElectionEventStateService electionEventStateService;

	private ConfigureVoterPortalService configureVoterPortalService;

	private String electionEventId;
	private VoterPortalConfigPayload voterPortalConfigPayload;

	@BeforeEach
	void setup() {
		configureVoterPortalService = newService(false);

		electionEventId = uuidGenerator.generate();
		final ImmutableByteArray config = ImmutableByteArray.of("{}".getBytes(StandardCharsets.UTF_8));
		final ImmutableByteArray favicon = ImmutableByteArray.of((byte) 1);
		final ImmutableByteArray logo = ImmutableByteArray.of((byte) 2);
		voterPortalConfigPayload = new VoterPortalConfigPayload(electionEventId, config, favicon, logo);
	}

	@Test
	@DisplayName("when election event is already configured and the configuration differs, refuses with a conflict and does not save")
	void alreadyConfiguredWithADifferentConfigurationIsAConflict() {
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(true);
		final VoterPortalConfiguration storedConfiguration = new VoterPortalConfiguration(electionEventId);
		storedConfiguration.setConfig(ImmutableByteArray.of("{\"other\":true}".getBytes(StandardCharsets.UTF_8)));
		storedConfiguration.setFavicon(voterPortalConfigPayload.favicon());
		storedConfiguration.setLogo(voterPortalConfigPayload.logo());
		when(voterPortalConfigurationRepository.findById(electionEventId)).thenReturn(Optional.of(storedConfiguration));

		final ElectionEventAlreadyConfiguredException exception = assertThrowsExactly(ElectionEventAlreadyConfiguredException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload));

		assertEquals(
				"The election event is already configured and its voter portal configuration can no longer be changed. [electionEventId: %s]".formatted(
						electionEventId), exception.getMessage());
		verify(voterPortalConfigurationRepository, never()).save(any());
		verifyNoInteractions(imageDetectionService);
	}

	@Test
	@DisplayName("when election event is already configured but has no stored configuration, refuses with a conflict and does not save")
	void alreadyConfiguredWithoutAStoredConfigurationIsAConflict() {
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(true);
		when(voterPortalConfigurationRepository.findById(electionEventId)).thenReturn(Optional.empty());

		final ElectionEventAlreadyConfiguredException exception = assertThrowsExactly(ElectionEventAlreadyConfiguredException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload));

		assertEquals(
				"The election event is already configured and its voter portal configuration can no longer be changed. [electionEventId: %s]".formatted(
						electionEventId), exception.getMessage());
		verify(voterPortalConfigurationRepository, never()).save(any());
		verifyNoInteractions(imageDetectionService);
	}

	@Test
	@DisplayName("when election event is not in the setup phase for any other reason, refuses with a precondition failure")
	void notInSetupPhaseIsAPreconditionFailure() {
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(false);
		doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
				.checkInSetupPhase(electionEventId);

		// A precondition failure, not the conflict.
		assertThrowsExactly(IllegalStateException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload));

		verify(voterPortalConfigurationRepository, never()).save(any());
		verifyNoInteractions(imageDetectionService);
	}

	@Test
	@DisplayName("when election event is already configured and the configuration is identical, does nothing and does not reject")
	void alreadyConfiguredWithAnIdenticalConfigurationDoesNothing() {
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(true);
		final VoterPortalConfiguration storedConfiguration = new VoterPortalConfiguration(electionEventId);
		storedConfiguration.setConfig(ImmutableByteArray.of(voterPortalConfigPayload.config().elements()));
		storedConfiguration.setFavicon(ImmutableByteArray.of(voterPortalConfigPayload.favicon().elements()));
		storedConfiguration.setLogo(ImmutableByteArray.of(voterPortalConfigPayload.logo().elements()));
		when(voterPortalConfigurationRepository.findById(electionEventId)).thenReturn(Optional.of(storedConfiguration));

		assertDoesNotThrow(() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload));

		verify(voterPortalConfigurationRepository, never()).save(any());
		verify(electionEventStateService, never()).checkInSetupPhase(any());
		verify(electionEventStateService, never()).updateElectionEventState(any(), any());
		verifyNoInteractions(imageDetectionService);
	}

	@Test
	@DisplayName("when election event is in the setup phase, saves and transitions to configured")
	void inSetupPhaseSavesAndTransitionsToConfigured() {
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(false);
		when(imageDetectionService.isAnIcon(any())).thenReturn(true);
		when(imageDetectionService.isAnImage(any())).thenReturn(true);

		try (final MockedStatic<JsonSchemaValidation> jsonSchemaValidation = mockStatic(JsonSchemaValidation.class)) {
			jsonSchemaValidation.when(() -> JsonSchemaValidation.validate(any(), any())).thenAnswer(invocation -> null);

			configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload);
		}

		verify(electionEventStateService).checkInSetupPhase(electionEventId);
		verify(voterPortalConfigurationRepository).save(any());
		verify(electionEventStateService).updateElectionEventState(electionEventId, ElectionEventState.CONFIGURED);
	}

	private ConfigureVoterPortalService newService(final boolean modificationAllowed) {
		return new ConfigureVoterPortalService(imageDetectionService, voterPortalConfigurationRepository,
				dummyVoterPortalConfigPayloadFileRepository, electionEventStateService, JsonMapper.builder().build(),
				new VoterPortalConfigurationProperties(modificationAllowed));
	}

	@Test
	@DisplayName("when modification is allowed and the configuration differs, replaces it without re-checking the setup phase")
	void modificationAllowedReplacesTheStoredConfiguration() {
		configureVoterPortalService = newService(true);
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(true);
		final VoterPortalConfiguration storedConfiguration = new VoterPortalConfiguration(electionEventId);
		storedConfiguration.setConfig(ImmutableByteArray.of("{\"other\":true}".getBytes(StandardCharsets.UTF_8)));
		storedConfiguration.setFavicon(voterPortalConfigPayload.favicon());
		storedConfiguration.setLogo(voterPortalConfigPayload.logo());
		when(voterPortalConfigurationRepository.findById(electionEventId)).thenReturn(Optional.of(storedConfiguration));
		when(imageDetectionService.isAnIcon(any())).thenReturn(true);
		when(imageDetectionService.isAnImage(any())).thenReturn(true);

		try (final MockedStatic<JsonSchemaValidation> jsonSchemaValidation = mockStatic(JsonSchemaValidation.class)) {
			jsonSchemaValidation.when(() -> JsonSchemaValidation.validate(any(), any())).thenAnswer(invocation -> null);

			configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload);
		}

		verify(voterPortalConfigurationRepository).save(storedConfiguration);
		// Neither of the two refusals that follow the conflict may be reached.
		verify(electionEventStateService, never()).checkInSetupPhase(any());
		verify(electionEventStateService, never()).updateElectionEventState(any(), any());
	}

	@Test
	@DisplayName("when modification is allowed, the payload is still validated")
	void modificationAllowedStillValidatesThePayload() {
		configureVoterPortalService = newService(true);
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(true);
		when(voterPortalConfigurationRepository.findById(electionEventId)).thenReturn(Optional.empty());
		when(imageDetectionService.isAnIcon(any())).thenReturn(false);

		final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload));

		assertEquals("Favicon is not an icon. [electionEventId: %s]".formatted(electionEventId), exception.getMessage());
		verify(voterPortalConfigurationRepository, never()).save(any());
	}

	@Test
	@DisplayName("when modification is allowed, the dummy election event is still rejected")
	void modificationAllowedStillRejectsTheDummyElectionEvent() {
		configureVoterPortalService = newService(true);

		final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(DUMMY_ELECTION_EVENT_ID, voterPortalConfigPayload));

		assertEquals("The election event id must be different than %s".formatted(DUMMY_ELECTION_EVENT_ID), exception.getMessage());
		verifyNoInteractions(electionEventStateService);
	}

	@Test
	@DisplayName("when modification is allowed and the configuration is identical, still does nothing")
	void modificationAllowedWithAnIdenticalConfigurationDoesNothing() {
		configureVoterPortalService = newService(true);
		when(electionEventStateService.isConfigured(electionEventId)).thenReturn(true);
		final VoterPortalConfiguration storedConfiguration = new VoterPortalConfiguration(electionEventId);
		storedConfiguration.setConfig(ImmutableByteArray.of(voterPortalConfigPayload.config().elements()));
		storedConfiguration.setFavicon(ImmutableByteArray.of(voterPortalConfigPayload.favicon().elements()));
		storedConfiguration.setLogo(ImmutableByteArray.of(voterPortalConfigPayload.logo().elements()));
		when(voterPortalConfigurationRepository.findById(electionEventId)).thenReturn(Optional.of(storedConfiguration));

		assertDoesNotThrow(() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, voterPortalConfigPayload));

		verify(voterPortalConfigurationRepository, never()).save(any());
		verifyNoInteractions(imageDetectionService);
	}

	@Test
	@DisplayName("upload is allowed in the initial state")
	void uploadIsAllowedInTheInitialState() {
		when(electionEventStateService.getElectionEventState(electionEventId)).thenReturn(ElectionEventState.INITIAL);

		assertTrue(configureVoterPortalService.isUploadAllowed(electionEventId));
	}

	@Test
	@DisplayName("upload is refused in the configured state when the deployment does not allow modification")
	void uploadIsRefusedInTheConfiguredStateWhenModificationIsNotAllowed() {
		when(electionEventStateService.getElectionEventState(electionEventId)).thenReturn(ElectionEventState.CONFIGURED);

		assertFalse(configureVoterPortalService.isUploadAllowed(electionEventId));
	}

	@Test
	@DisplayName("upload is allowed in the configured state when the deployment allows modification")
	void uploadIsAllowedInTheConfiguredStateWhenModificationIsAllowed() {
		configureVoterPortalService = newService(true);
		when(electionEventStateService.getElectionEventState(electionEventId)).thenReturn(ElectionEventState.CONFIGURED);

		assertTrue(configureVoterPortalService.isUploadAllowed(electionEventId));
	}

	@Test
	@DisplayName("with null arguments throws NullPointerException")
	void nullArgumentsThrows() {
		assertThrowsExactly(NullPointerException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(null, voterPortalConfigPayload));
		assertThrowsExactly(NullPointerException.class, () -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, null));
	}
}
