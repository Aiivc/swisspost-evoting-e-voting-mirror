/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.database;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MIN_PASSWORD_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.google.common.annotations.VisibleForTesting;
import com.orientechnologies.orient.core.db.ODatabaseType;
import com.orientechnologies.orient.core.db.OrientDB;
import com.orientechnologies.orient.core.db.OrientDBConfig;
import com.orientechnologies.orient.core.metadata.security.OSecurityResourceAll;
import com.orientechnologies.orient.core.metadata.security.OUser;

/**
 * Factory of {@link DatabaseManager} for a single local database.
 *
 * <p>
 * It is the caller's responsibility to ensure that there is only one factory per database url.
 * </p>
 *
 * <p>
 * This implementation is thread safe.
 * </p>
 */
@Component
public final class DatabaseManagerFactory implements AutoCloseable {

	private static final String DEFAULT_USERNAME = OUser.ADMIN;

	private final OrientDB orientDB;
	private final ODatabaseType databaseType;
	private final String password;

	/**
	 * Create a DatabaseManagerFactory.
	 *
	 * @param databaseType a non-null string value representing the database type. It can take values from {@link ODatabaseType}.
	 * @param databasePath the non-null path to the directory where database instances are stored. Can be empty.
	 * @param password     the non-null password for the admin user.
	 */
	public DatabaseManagerFactory(
			@Value("${database.type}")
			final String databaseType,
			@Value("${database.path}")
			final String databasePath,
			@Value("${database.password}")
			final String password) {
		checkNotNull(databaseType);
		checkNotNull(databasePath);
		checkNotNull(password);
		checkArgument(isPasswordValid(password));

		this.password = password;
		this.databaseType = ODatabaseType.valueOf(databaseType.toUpperCase(Locale.ENGLISH));
		this.orientDB = new OrientDB(databaseType + ":" + databasePath, OrientDBConfig.builder()
				.addGlobalUser(DEFAULT_USERNAME, this.password, OSecurityResourceAll.INSTANCE.getResourceString())
				.build());
	}

	@VisibleForTesting
	protected static boolean isPasswordValid(final String password) {
		final Predicate<String> isNotNull = s -> !Objects.isNull(s);
		final Predicate<String> isLongEnough = s -> s.length() >= MIN_PASSWORD_LENGTH;
		final Predicate<String> containsDigit = s -> s.chars().anyMatch(Character::isDigit);
		final Predicate<String> containsLowerCase = s -> s.chars().anyMatch(c -> Character.isAlphabetic(c) && Character.isLowerCase(c));
		final Predicate<String> containsUpperCase = s -> s.chars().anyMatch(c -> Character.isAlphabetic(c) && Character.isUpperCase(c));

		return isNotNull.and(isLongEnough).and(containsDigit).and(containsLowerCase).and(containsUpperCase).test(password);
	}

	/**
	 * Create a DatabaseManager for the given database.
	 *
	 * @param databaseName The name of the database to be managed.
	 * @return a DatabaseManager for the given database.
	 */
	public DatabaseManager newDatabaseManager(final String databaseName) {
		checkNotNull(databaseName);
		return new DatabaseManager(orientDB, databaseType, databaseName, DEFAULT_USERNAME, this.password);
	}

	/**
	 * Close the database connection. This will close all open databases.
	 */
	@Override
	public void close() {
		orientDB.close();
	}

}
