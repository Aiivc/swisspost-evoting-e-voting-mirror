/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmtally.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.SignatureException;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;
import ch.post.it.evoting.securedatamanager.BoardPasswordHashService;
import ch.post.it.evoting.securedatamanager.ElectoralBoardHashesPayloadService;
import ch.post.it.evoting.securedatamanager.sdmtally.tally.mixoffline.ElectoralBoardTallyService;

@ExtendWith(MockitoExtension.class)
class ElectoralBoardTallyServiceTest {

	private static final String ELECTION_EVENT_ID = "0b149cfdaad04b04b990c3b1d4ca7639";
	private static final char[] ELECTORAL_BOARD_1_PASSWORD = "Password_EB1_2".toCharArray();
	private static final char[] ELECTORAL_BOARD_2_PASSWORD = "Password_EB2_2".toCharArray();
	private static final List<char[]> ELECTORAL_BOARD_PASSWORDS = List.of(ELECTORAL_BOARD_1_PASSWORD, ELECTORAL_BOARD_2_PASSWORD);
	private static final List<String> ELECTORAL_BOARD_HASHES = List.of(
			"Q+Lo83LsPZejxGFv4rDvOBLe72gvMcJw6yT7/HkG8PU0ZWZXWWRzYzZUS1gvZndRODlrdWckRGczd1g1ZEUzZ2Q1UGY3cXV0VlNockpCMHdjeTQxM0RJL3J2OG4zWUJHTQ==",
			"4LAw7fKOvybxsxRqN8WcFtUCN4FcUgvwSUmmeZUHOQtuaDBkYVRQd1dTOWJMVjRyYU5DbVEkcGZnUmJ6MWR2RU1XdE50YnRTbHl1Zjk3RUwyeWpncHRpaThPZ2hJTkgrTQ==");
	private static final CryptoPrimitivesSignature ELECTORAL_BOARD_HASHES_SIGNATURE = new CryptoPrimitivesSignature(new byte[] { 1, 2 });
	private static final ElectoralBoardHashesPayload ELECTORAL_BOARD_HASHES_PAYLOAD = new ElectoralBoardHashesPayload(ELECTION_EVENT_ID,
			ELECTORAL_BOARD_HASHES, ELECTORAL_BOARD_HASHES_SIGNATURE);
	private static final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService = mock(ElectoralBoardHashesPayloadService.class);
	@SuppressWarnings("unchecked")
	private static final SignatureKeystore<Alias> signatureKeystoreServiceSdmTally = mock(SignatureKeystore.class);
	private static final BoardPasswordHashService boardPasswordHashService = mock(BoardPasswordHashService.class);
	private static ElectoralBoardTallyService electoralBoardTallyService;

	@BeforeAll
	static void setUp() throws SignatureException {
		electoralBoardTallyService = new ElectoralBoardTallyService(
				boardPasswordHashService,
				signatureKeystoreServiceSdmTally,
				electoralBoardHashesPayloadService);
		when(signatureKeystoreServiceSdmTally.verifySignature(any(), any(), any(), any())).thenReturn(true);
	}

	@Test
	void verifyElectoralBoardMembersPasswordsHappyPath() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(ELECTORAL_BOARD_HASHES_PAYLOAD);
		when(boardPasswordHashService.verifyPassword(ELECTORAL_BOARD_PASSWORDS.get(0),
				ELECTORAL_BOARD_HASHES_PAYLOAD.getElectoralBoardHashes().get(0))).thenReturn(true);
		when(boardPasswordHashService.verifyPassword(ELECTORAL_BOARD_PASSWORDS.get(1),
				ELECTORAL_BOARD_HASHES_PAYLOAD.getElectoralBoardHashes().get(1))).thenReturn(true);

		assertTrue(electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 0, ELECTORAL_BOARD_PASSWORDS.get(0)));
		assertTrue(electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 1, ELECTORAL_BOARD_PASSWORDS.get(1)));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsInvalidPassword() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(ELECTORAL_BOARD_HASHES_PAYLOAD);
		when(boardPasswordHashService.verifyPassword("Not_EB1_password".toCharArray(),
				ELECTORAL_BOARD_HASHES_PAYLOAD.getElectoralBoardHashes().get(0))).thenReturn(false);
		assertFalse(electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 0, "Not_EB1_password".toCharArray()));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsWithNullParam() {
		assertThrows(NullPointerException.class,
				() -> electoralBoardTallyService.verifyElectoralBoardMemberPassword(null, 0, ELECTORAL_BOARD_1_PASSWORD));
		assertThrows(NullPointerException.class, () -> electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 0, null));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsInvalidParam() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(ELECTORAL_BOARD_HASHES_PAYLOAD);

		assertThrows(IllegalArgumentException.class,
				() -> electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, -1, ELECTORAL_BOARD_1_PASSWORD));
		assertThrows(IllegalArgumentException.class,
				() -> electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 5, ELECTORAL_BOARD_1_PASSWORD));
	}
}
