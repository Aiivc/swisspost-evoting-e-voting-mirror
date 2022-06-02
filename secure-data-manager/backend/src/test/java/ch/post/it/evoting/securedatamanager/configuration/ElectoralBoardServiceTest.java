/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Objects;

import javax.json.JsonObject;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.config.commons.utils.ConfigObjectMapper;
import ch.post.it.evoting.securedatamanager.config.commons.utils.JsonUtils;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.SigningTestData;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electoralauthority.ElectoralAuthorityRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;

@ExtendWith(MockitoExtension.class)
class ElectoralBoardServiceTest {

	private static final String ELECTION_EVENT_ID = "0b149cfdaad04b04b990c3b1d4ca7639";
	private static final String ELECTORAL_AUTHORITY_ID = "16e020d934594544a6e17d1e410da513";
	private static final String ELECTORAL_AUTHORITY_LOCKED_JSON = ElectoralBoardServiceTest.class.getSimpleName() + "/electoralAuthority_LOCKED.json";
	private static final String ELECTORAL_AUTHORITY_READY_JSON = ElectoralBoardServiceTest.class.getSimpleName() + "/electoralAuthority_READY.json";
	private static final String ELECTORAL_AUTHORITY_JSON_WITHOUT_STATUS = "{" +
			"    \"id\": \"16e020d934594544a6e17d1e410da513\"," +
			"    \"defaultTitle\": \"Electoral authority\"," +
			"    \"defaultDescription\": \"A  sample EA\"," +
			"    \"alias\": \"EA1\"," +
			"    \"electionEvent\": {" +
			"        \"id\": \"0b149cfdaad04b04b990c3b1d4ca7639\"" +
			"    }," +
			"    \"minimumThreshold\": \"2\"," +
			"    \"electoralBoard\": [" +
			"        \"John\"," +
			"        \"Peter\"" +
			"    ]" +
			"}";
	private static final char[] ELECTORAL_BOARD_1_PASSWORD = "Password_EB1_2".toCharArray();
	private static final char[] ELECTORAL_BOARD_2_PASSWORD = "Password_EB2_2".toCharArray();
	private static final ImmutableList<char[]> ELECTORAL_BOARD_PASSWORDS = ImmutableList.of(ELECTORAL_BOARD_1_PASSWORD, ELECTORAL_BOARD_2_PASSWORD);
	private static final ImmutableList<String> ELECTORAL_BOARD_HASHES = ImmutableList.of(
			"JGFyZ29uMmlkJHY9MTkkbT0xNjM4NCx0PTIscD0xJC80ZWZXWWRzYzZUS1gvZndRODlrdWckRGczd1g1ZEUzZ2Q1UGY3cXV0VlNockpCMHdjeTQxM0RJL3J2OG4zWUJHTQ==",
			"JGFyZ29uMmlkJHY9MTkkbT0xNjM4NCx0PTIscD0xJERuaDBkYVRQd1dTOWJMVjRyYU5DbVEkcGZnUmJ6MWR2RU1XdE50YnRTbHl1Zjk3RUwyeWpncHRpaThPZ2hJTkgrTQ==");
	private static final ElectoralAuthorityRepository electoralAuthorityRepositoryMock = mock(ElectoralAuthorityRepository.class);
	private static final ConfigurationEntityStatusService statusService = mock(ConfigurationEntityStatusService.class);
	private static final PathResolver pathResolver = mock(PathResolver.class);
	private static final ConfigObjectMapper configObjectMapper = new ConfigObjectMapper();
	private static final ElectoralBoardConstitutionService constituteService = mock(ElectoralBoardConstitutionService.class);
	private static final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService = mock(ElectoralBoardHashesPayloadService.class);
	private static JsonObject electoralAuthorityRepositoryReadyJson;
	private static JsonObject electoralAuthorityRepositoryLockedJson;
	private static ElectoralBoardService electoralBoardService;

	@BeforeAll
	static void setUp() throws IOException, URISyntaxException {

		final Path pathReady = Paths.get(
				Objects.requireNonNull(ElectoralBoardServiceTest.class.getClassLoader().getResource(ELECTORAL_AUTHORITY_READY_JSON)).toURI());
		electoralAuthorityRepositoryReadyJson = JsonUtils.getJsonObject(Files.readString(pathReady));

		final Path pathLocked = Paths.get(
				Objects.requireNonNull(ElectoralBoardServiceTest.class.getClassLoader().getResource(ELECTORAL_AUTHORITY_LOCKED_JSON)).toURI());
		electoralAuthorityRepositoryLockedJson = JsonUtils.getJsonObject(Files.readString(pathLocked));

		electoralBoardService = new ElectoralBoardService(electoralAuthorityRepositoryMock, statusService, pathResolver, configObjectMapper,
				constituteService, electoralBoardHashesPayloadService);
	}

	@Test
	void notSignAnElectoralAuthorityWithoutStatus() throws ResourceNotFoundException, GeneralCryptoLibException, IOException {
		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(ELECTORAL_AUTHORITY_JSON_WITHOUT_STATUS);

		assertFalse(electoralBoardService.sign(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID, SigningTestData.PRIVATE_KEY_PEM));
	}

	@Test
	void signHappyPath(
			@TempDir
			final Path tempDir) throws ResourceNotFoundException, GeneralCryptoLibException, IOException {
		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(electoralAuthorityRepositoryReadyJson.toString());
		when(pathResolver.resolve(any())).thenReturn(tempDir);

		assertTrue(electoralBoardService.sign(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID, SigningTestData.PRIVATE_KEY_PEM));
	}

	@Test
	void constituteHappyPath() {
		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(electoralAuthorityRepositoryLockedJson.toString());

		assertTrue(electoralBoardService.constitute(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID));
	}

	@Test
	void constituteElectoralAuthorityReady() {
		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(electoralAuthorityRepositoryReadyJson.toString());

		assertFalse(electoralBoardService.constitute(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID));
	}

	@Test
	void constituteElectoralAuthorityNotfound() {
		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(null);

		assertFalse(electoralBoardService.constitute(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsHappyPath() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(
				ImmutableList.copyOf(ELECTORAL_BOARD_HASHES.stream().map(hash -> Base64.getDecoder().decode(hash)).toList()));

		assertTrue(electoralBoardService.verifyElectoralBoardMembersPasswords(ELECTION_EVENT_ID, 0, ELECTORAL_BOARD_PASSWORDS.get(0)));
		assertTrue(electoralBoardService.verifyElectoralBoardMembersPasswords(ELECTION_EVENT_ID, 1, ELECTORAL_BOARD_PASSWORDS.get(1)));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsInvalidPassword() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(
				ImmutableList.copyOf(ELECTORAL_BOARD_HASHES.stream().map(hash -> Base64.getDecoder().decode(hash)).toList()));

		assertFalse(electoralBoardService.verifyElectoralBoardMembersPasswords(ELECTION_EVENT_ID, 0, "Not_EB1_password".toCharArray()));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsWithNullParam() {
		assertThrows(NullPointerException.class,
				() -> electoralBoardService.verifyElectoralBoardMembersPasswords(null, 0, ELECTORAL_BOARD_1_PASSWORD));
		assertThrows(NullPointerException.class, () -> electoralBoardService.verifyElectoralBoardMembersPasswords(ELECTION_EVENT_ID, 0, null));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsInvalidParam() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(
				ImmutableList.copyOf(ELECTORAL_BOARD_HASHES.stream().map(hash -> Base64.getDecoder().decode(hash)).toList()));

		assertThrows(IllegalArgumentException.class,
				() -> electoralBoardService.verifyElectoralBoardMembersPasswords(ELECTION_EVENT_ID, -1, ELECTORAL_BOARD_1_PASSWORD));
		assertThrows(IllegalArgumentException.class,
				() -> electoralBoardService.verifyElectoralBoardMembersPasswords(ELECTION_EVENT_ID, 5, ELECTORAL_BOARD_1_PASSWORD));
	}
}
