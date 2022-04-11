/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commands.keystore;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;
import java.util.Date;
import java.util.Locale;

import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;

/**
 * Encapsulates the data.
 */
public final class KeyStoreParametersContainer {

	private final String keyStoreName;
	private final Path outputPath;
	private final Date validFrom;
	private final Date validUntil;
	private final AuthorityInformation authorityInformation;
	private final int passwordLength;

	private KeyStoreParametersContainer(final String keyStoreName, final Path outputPath, final Date validFrom, final Date validUntil,
			final AuthorityInformation authorityInformation, final int passwordLength) {
		checkNotNull(keyStoreName);
		checkNotNull(outputPath);
		checkNotNull(validFrom);
		checkNotNull(validUntil);
		checkNotNull(authorityInformation);

		checkArgument(!keyStoreName.isEmpty(), "keyStoreName must not be empty.");
		checkArgument(validFrom.before(validUntil), "validFrom must be set before validuntil.");
		checkArgument(passwordLength > 0, "passwordLength must be greater than 0.");

		this.keyStoreName = keyStoreName.toLowerCase(Locale.ROOT);
		this.outputPath = outputPath;
		this.validFrom = validFrom;
		this.validUntil = validUntil;
		this.authorityInformation = authorityInformation;
		this.passwordLength = passwordLength;
	}

	public String getKeyStoreName() {
		return keyStoreName;
	}

	public Path getOutputPath() {
		return outputPath;
	}

	public Date getValidFrom() {
		return validFrom;
	}

	public Date getValidUntil() {
		return validUntil;
	}

	public AuthorityInformation getAuthorityInformation() {
		return authorityInformation;
	}

	public int getPasswordLength() {
		return passwordLength;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {
		private String keyStoreName;
		private Path outputPath;
		private Date validFrom;
		private Date validUntil;
		private AuthorityInformation authorityInformation;
		private int passwordLength;

		public Builder setKeyStoreName(String keyStoreName) {
			this.keyStoreName = keyStoreName;
			return this;
		}

		public Builder setOutputPath(Path outputPath) {
			this.outputPath = outputPath;
			return this;
		}

		public Builder setValidFrom(Date validFrom) {
			this.validFrom = validFrom;
			return this;
		}

		public Builder setValidUntil(Date validUntil) {
			this.validUntil = validUntil;
			return this;
		}

		public Builder setAuthorityInformation(AuthorityInformation authorityInformation) {
			this.authorityInformation = authorityInformation;
			return this;
		}

		public Builder setPasswordLength(int passwordLength) {
			this.passwordLength = passwordLength;
			return this;
		}

		public KeyStoreParametersContainer build() {
			return new KeyStoreParametersContainer(keyStoreName, outputPath, validFrom, validUntil, authorityInformation, passwordLength);
		}
	}
}
