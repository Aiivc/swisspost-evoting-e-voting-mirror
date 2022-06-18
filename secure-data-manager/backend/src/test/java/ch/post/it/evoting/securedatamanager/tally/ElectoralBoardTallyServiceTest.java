/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.SignatureException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;
import ch.post.it.evoting.securedatamanager.ElectoralBoardHashesPayloadService;

@ExtendWith(MockitoExtension.class)
class ElectoralBoardTallyServiceTest {

	public static final int PARALLELISM = 1;
	public static final int MEMORY = 1 << 14;
	private static final String ELECTION_EVENT_ID = "0b149cfdaad04b04b990c3b1d4ca7639";
	private static final char[] ELECTORAL_BOARD_1_PASSWORD = "Password_EB1_2".toCharArray();
	private static final char[] ELECTORAL_BOARD_2_PASSWORD = "Password_EB2_2".toCharArray();
	private static final ImmutableList<char[]> ELECTORAL_BOARD_PASSWORDS = ImmutableList.of(ELECTORAL_BOARD_1_PASSWORD, ELECTORAL_BOARD_2_PASSWORD);
	private static final ImmutableList<String> ELECTORAL_BOARD_HASHES = ImmutableList.of(
			"JGFyZ29uMmlkJHY9MTkkbT0xNjM4NCx0PTIscD0xJC80ZWZXWWRzYzZUS1gvZndRODlrdWckRGczd1g1ZEUzZ2Q1UGY3cXV0VlNockpCMHdjeTQxM0RJL3J2OG4zWUJHTQ==",
			"JGFyZ29uMmlkJHY9MTkkbT0xNjM4NCx0PTIscD0xJERuaDBkYVRQd1dTOWJMVjRyYU5DbVEkcGZnUmJ6MWR2RU1XdE50YnRTbHl1Zjk3RUwyeWpncHRpaThPZ2hJTkgrTQ==");
	private static final CryptoPrimitivesSignature ELECTORAL_BOARD_HASHES_SIGNATURE = new CryptoPrimitivesSignature(new byte[] { 1, 2 });
	private static final ElectoralBoardHashesPayload ELECTORAL_BOARD_HASHES_PAYLOAD = new ElectoralBoardHashesPayload(ELECTION_EVENT_ID,
			ELECTORAL_BOARD_HASHES, ELECTORAL_BOARD_HASHES_SIGNATURE);
	private static final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService = mock(ElectoralBoardHashesPayloadService.class);
	@SuppressWarnings("unchecked")
	private static final SignatureKeystore<Alias> signatureKeystoreServiceSdmTally = mock(SignatureKeystore.class);
	private static ElectoralBoardTallyService electoralBoardTallyService;

	@BeforeAll
	static void setUp() throws SignatureException {

		// We override the default Argon2 parameters for memory-constrained test environments
		Argon2PasswordEncoder argon2PasswordEncoder = new Argon2PasswordEncoder(16, 32, PARALLELISM, MEMORY, 2);

		electoralBoardTallyService = new ElectoralBoardTallyService(electoralBoardHashesPayloadService, signatureKeystoreServiceSdmTally,
				argon2PasswordEncoder);
		when(signatureKeystoreServiceSdmTally.verifySignature(any(), any(), any(), any())).thenReturn(true);
	}

	@Test
	void verifyElectoralBoardMembersPasswordsHappyPath() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(ELECTORAL_BOARD_HASHES_PAYLOAD);

		assertTrue(electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 0, ELECTORAL_BOARD_PASSWORDS.get(0)));
		assertTrue(electoralBoardTallyService.verifyElectoralBoardMemberPassword(ELECTION_EVENT_ID, 1, ELECTORAL_BOARD_PASSWORDS.get(1)));
	}

	@Test
	void verifyElectoralBoardMembersPasswordsInvalidPassword() {
		when(electoralBoardHashesPayloadService.load(ELECTION_EVENT_ID)).thenReturn(ELECTORAL_BOARD_HASHES_PAYLOAD);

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
