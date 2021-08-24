/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.account.service.impl;

import static java.text.MessageFormat.format;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import org.apache.commons.codec.binary.Hex;

import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * Application to derive password for default users.
 */
public class DerivePasswordApplication {

	private DerivePasswordApplication() {
	}

	/**
	 * The main method. Accepts two arguments:
	 * <ul>
	 * <li>password - the password in plain text</li>
	 * <li>salt - the Base64 encoded salt</li>
	 * </ul>
	 * Prints base64 encoded derived password to the standard output.
	 * <p>
	 * Implementation follows the algorithm used in {@link UserServiceImpl}.
	 *
	 * @param args the arguments
	 * @throws GeneralCryptoLibException failed to derive password
	 * @throws GeneralSecurityException  failed to derive password.
	 */
	public static void main(final String[] args) throws GeneralCryptoLibException, NoSuchAlgorithmException {
		if (args.length != 2) {
			throw new IllegalArgumentException(format("Invalid arguments: ''{0}''.", Arrays.toString(args)));
		}
		String password = args[0];
		String salt = args[1];

		byte[] bytes = password.getBytes(StandardCharsets.UTF_8);
		byte[] digest = MessageDigest.getInstance("MD5").digest(bytes);
		String hex = Hex.encodeHexString(digest);
		System.out.println(new PKBDFProxy().createPBKDF(hex, salt));
	}
}
