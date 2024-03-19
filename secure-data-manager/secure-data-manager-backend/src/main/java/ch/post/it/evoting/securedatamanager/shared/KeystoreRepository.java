/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.evotinglibraries.domain.ConversionUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@Repository
public class KeystoreRepository {

	private final String keystoreLocationConfig;
	private final String keystorePasswordLocationConfig;
	private final Alias configAlias;
	private final String keystoreLocationTally;
	private final String keystorePasswordLocationTally;
	private final Alias tallyAlias;

	public KeystoreRepository(
			@Value("${direct.trust.keystore.location.config}")
			final String keystoreLocationConfig,
			@Value("${direct.trust.keystore.password.location.config}")
			final String keystorePasswordLocationConfig,
			@Value("${direct.trust.keystore.location.tally}")
			final String keystoreLocationTally,
			@Value("${direct.trust.keystore.password.location.tally}")
			final String keystorePasswordLocationTally) {
		this.keystoreLocationConfig = keystoreLocationConfig;
		this.keystorePasswordLocationConfig = keystorePasswordLocationConfig;
		this.configAlias = Alias.SDM_CONFIG;
		this.keystoreLocationTally = keystoreLocationTally;
		this.keystorePasswordLocationTally = keystorePasswordLocationTally;
		this.tallyAlias = Alias.SDM_TALLY;
	}

	/**
	 * @return the input stream containing the config keystore.
	 * @throws IOException if an I/O error occurs during the creation of the input stream.
	 */
	public InputStream getConfigKeyStore() throws IOException {
		return Files.newInputStream(Paths.get(keystoreLocationConfig));
	}

	/**
	 * @return a new {@code char} array containing the config keystore password characters.
	 * @throws IOException if an I/O error occurs reading the config keystore password.
	 */
	public char[] getConfigKeystorePassword() throws IOException {
		final byte[] passwordBytes = Files.readAllBytes(Paths.get(keystorePasswordLocationConfig));
		final char[] passwordChars = ConversionUtils.byteArrayToCharArray(passwordBytes);
		Arrays.fill(passwordBytes, (byte) 0);

		return passwordChars;
	}

	/**
	 * @return the config keystore alias {@link Alias#SDM_CONFIG}.
	 */
	public Alias getConfigKeystoreAlias() {
		return configAlias;
	}

	/**
	 * @return the input stream containing the tally keystore.
	 * @throws IOException if an I/O error occurs during the creation of the input stream.
	 */
	public InputStream getTallyKeyStore() throws IOException {
		return Files.newInputStream(Paths.get(keystoreLocationTally));
	}

	/**
	 * @return a new {@code char} array containing the tally keystore password characters.
	 * @throws IOException if an I/O error occurs reading the tally keystore password.
	 */
	public char[] getTallyKeystorePassword() throws IOException {
		final byte[] passwordBytes = Files.readAllBytes(Paths.get(keystorePasswordLocationTally));
		final char[] passwordChars = ConversionUtils.byteArrayToCharArray(passwordBytes);
		Arrays.fill(passwordBytes, (byte) 0);

		return passwordChars;
	}

	/**
	 * @return the tally keystore alias {@link Alias#SDM_TALLY}.
	 */
	public Alias getTallyKeystoreAlias() {
		return tallyAlias;
	}
}
