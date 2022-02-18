/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.util;

import java.math.BigInteger;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;

/**
 * A helper class that is used when preparing the requests to generate the MixDec and Choice codes keys.
 */
@Component
public class KeyGenerationRequestCreationUtils {

	// TODO probably these should be made configurable
	public static final int NUM_MONTHS_AFTER_ELECTION_END_FOR_TO_KEYS_TO_REMAIN_VALID = 6;

	public static final ZoneId ZONE_ID = ZoneId.systemDefault();

	public ElGamalEncryptionParameters getElGamalEncryptionParameters(final EncryptionParameters encryptionParameters) {

		final BigInteger p = new BigInteger(encryptionParameters.getEncryptionParameterP());
		final BigInteger q = new BigInteger(encryptionParameters.getEncryptionParameterQ());
		final BigInteger g = new BigInteger(encryptionParameters.getEncryptionParameterG());
		final ElGamalEncryptionParameters elGamalEncryptionParameters;
		try {
			elGamalEncryptionParameters = new ElGamalEncryptionParameters(p, q, g);
		} catch (final GeneralCryptoLibException e) {
			throw new CryptoLibException("Failed to obtain encryption parameters which preparing request for generation of keys", e);
		}
		return elGamalEncryptionParameters;
	}

	/**
	 * Create a ZonedDateTime based on the received date, and using the configured time zone. Returns the created ZonedDateTime serialized as a
	 * string.
	 *
	 * @param date the date to be used to create the ZoneDatedTime.
	 * @return the created ZoneDatedTime as a string.
	 */
	public String getDateFrom(final Date date) {

		return getZonedDateTimeAsString(getZonedDateTime(date));
	}

	/**
	 * Create a ZonedDateTime based on the received date, a configured period of time, and the configured time zone.
	 * <p>
	 * The return date will be: the received date + the configured period of time.
	 * <p>
	 * Returns the created ZonedDateTime serialized as a string.
	 *
	 * @param date the date to be used to create the ZoneDatedTime.
	 * @return the created ZoneDatedTime as a string.
	 */
	public String getDateTo(final Date date) {

		return getZonedDateTimeAsString(getZonedDateTimeWithAddedPeriod(date));
	}

	private String getZonedDateTimeAsString(final ZonedDateTime zonedDateTime) {

		// TODO: we are simply replying on the toString implementation, we could specify an exact
		// format to avoid suffering from any changes in the toString implementation
		return zonedDateTime.toString();
	}

	private ZonedDateTime getZonedDateTime(final Date date) {
		return ZonedDateTime.ofInstant(date.toInstant(), ZONE_ID);
	}

	private ZonedDateTime getZonedDateTimeWithAddedPeriod(final Date electionEventDateTo) {

		return getZonedDateTime(electionEventDateTo).plusMonths(NUM_MONTHS_AFTER_ELECTION_END_FOR_TO_KEYS_TO_REMAIN_VALID);
	}
}
