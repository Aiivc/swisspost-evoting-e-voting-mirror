/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.securedatamanager.sdmcommon.CCKeysNotExistException;
import ch.post.it.evoting.securedatamanager.sdmcommon.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.sdmcommon.Constants;
import ch.post.it.evoting.securedatamanager.sdmcommon.ControlComponentPublicKeysService;
import ch.post.it.evoting.securedatamanager.sdmcommon.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.sdmcommon.EncryptionParametersPayloadService;
import ch.post.it.evoting.securedatamanager.sdmcommon.infrastructure.PathResolver;

@DisplayName("An electionEventService")
@ExtendWith(MockitoExtension.class)
class ElectionEventConfigServiceTest {

	private static final Random random = RandomFactory.createRandom();
	private static final String ELECTION_EVENT_ID = random.genRandomBase16String(32);

	private static GqGroup gqGroup;
	private static ElGamalMultiRecipientKeyPair keyPair;

	@Spy
	private final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

	@Mock
	private PathResolver pathResolver;
	@Mock
	private SetupKeyPairService setupKeyPairService;
	@Mock
	private EncryptionParametersPayloadService encryptionParametersPayloadServiceMock;
	@Mock
	private GenSetupEncryptionKeysAlgorithm genSetupEncryptionKeysAlgorithm;
	@Mock
	private ConfigurationEntityStatusService configurationEntityStatusService;
	@Mock
	private ControlComponentPublicKeysService controlComponentPublicKeysService;
	@Mock
	private ElectionEventDataGeneratorService electionEventDataGeneratorServiceMock;

	private ElectionEventConfigService electionEventConfigService;

	@BeforeEach
	void setUp() {
		electionEventConfigService = new ElectionEventConfigService(mapper, pathResolver, setupKeyPairService, mock(ElectionEventRepository.class),
				genSetupEncryptionKeysAlgorithm, configurationEntityStatusService, controlComponentPublicKeysService,
				electionEventDataGeneratorServiceMock, encryptionParametersPayloadServiceMock);
	}

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationUtils.getGqGroup();
		keyPair = ElGamalMultiRecipientKeyPair.genKeyPair(gqGroup, 1, random);
	}

	@DisplayName("executing create(), with an unsuccessful election event generation, returns an unsuccessful response.")
	@Test
	void createElectionEventGenerateFails() throws IOException, CCKeysNotExistException {
		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(true);
		when(pathResolver.resolveOfflinePath(anyString())).thenReturn(Paths.get("test"));
		when(encryptionParametersPayloadServiceMock.loadEncryptionGroup(any())).thenReturn(gqGroup);
		when(genSetupEncryptionKeysAlgorithm.genSetupEncryptionKeys(any())).thenReturn(keyPair);

		doNothing().when(setupKeyPairService).save(anyString(), any());
		doNothing().when(mapper).writeValue((File) any(), any());

		when(electionEventDataGeneratorServiceMock.generate(anyString())).thenReturn(false);

		assertFalse(electionEventConfigService.create(ELECTION_EVENT_ID));
	}

	@DisplayName("executing create(), with a successful election event generation, returns a successful response and write the related file.")
	@Test
	void create(
			@TempDir
			final Path tempDir) throws IOException, CCKeysNotExistException {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(true);

		final Path offlinePath = tempDir.resolve(Constants.CONFIG_DIR_NAME_OFFLINE);
		Files.createDirectories(offlinePath);
		when(pathResolver.resolveOfflinePath(anyString())).thenReturn(offlinePath);

		when(encryptionParametersPayloadServiceMock.loadEncryptionGroup(any())).thenReturn(gqGroup);
		when(genSetupEncryptionKeysAlgorithm.genSetupEncryptionKeys(any())).thenReturn(keyPair);
		when(configurationEntityStatusService.update(anyString(), anyString(), any())).thenReturn("");

		doNothing().when(setupKeyPairService).save(anyString(), any());

		when(electionEventDataGeneratorServiceMock.generate(anyString())).thenReturn(true);

		assertTrue(electionEventConfigService.create(ELECTION_EVENT_ID));
		assertTrue(Files.exists(offlinePath.resolve(Constants.SETUP_SECRET_KEY_FILE_NAME)));
	}

	@DisplayName("executing create(), with non-existing keys, throws an CCKeysNotExistException.")
	@Test
	void createNotExist() {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(false);

		final CCKeysNotExistException ccKeysNotExistException =
				assertThrows(CCKeysNotExistException.class, () -> electionEventConfigService.create(ELECTION_EVENT_ID));

		final String expectedMessage = String.format("The Control Components keys do not exist for this election event. [electionEventId: %s]",
				ELECTION_EVENT_ID);

		assertEquals(expectedMessage, Throwables.getRootCause(ccKeysNotExistException).getMessage());
	}

}
