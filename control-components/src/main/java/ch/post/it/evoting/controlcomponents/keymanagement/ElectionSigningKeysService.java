/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import static com.google.common.base.Preconditions.checkNotNull;

import java.security.KeyManagementException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.Lock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.support.locks.LockRegistry;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;

@Service
public class ElectionSigningKeysService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionSigningKeysService.class);

	private final KeysManager keysManager;
	private final Generator generator;
	private final KeysRepository keysRepository;
	private final Cache cache;
	private final String controlComponentId;
	private final LockRegistry nodeLockRegistry;

	public ElectionSigningKeysService(final KeysManager keysManager, final Generator generator, final KeysRepository keysRepository,
			final Cache cache,
			@Value("${key.node.id}")
			final String controlComponentId,
			final LockRegistry nodeLockRegistry) {
		this.keysManager = keysManager;
		this.generator = generator;
		this.keysRepository = keysRepository;
		this.cache = cache;
		this.controlComponentId = controlComponentId;
		this.nodeLockRegistry = nodeLockRegistry;
	}

	/**
	 * Gets if present and valid, else creates, the election signing keys. This operation is synchronized at the db level, and hence is safe across
	 * multiple JVMs.
	 *
	 * @param electionEventId the election event Id for which to get or create the keys
	 * @param validFrom       the start date of validity of the key
	 * @param validTo         the end date of validity of the key
	 * @return the key
	 * @throws InterruptedException   if the thread was interrupted when acquiring the lock
	 * @throws KeyManagementException if there is a problem to get or create the key
	 * @throws TimeoutException       if the lock could not be acquired in the given time
	 */
	public ElectionSigningKeys getOrCreateElectionSigningKeys(final String electionEventId, final ZonedDateTime validFrom,
			final ZonedDateTime validTo)
			throws InterruptedException, KeyManagementException, TimeoutException {

		final Date from = Date.from(validFrom.toInstant());
		final Date to = Date.from(validTo.toInstant());

		//Node level lock across all instances
		final Lock lock = nodeLockRegistry.obtain(LockKey.ELECTION_KEY.getKey());

		if (lock.tryLock(5, TimeUnit.SECONDS)) {
			LOGGER.info("Acquired node {} lock", controlComponentId);

			ElectionSigningKeys electionSigningKeys;
			try {
				final Optional<ElectionSigningKeys> optionalElectionSigningKeys = getElectionSigningKeys(electionEventId);
				if (!optionalElectionSigningKeys.isPresent() || !isValidInPeriod(optionalElectionSigningKeys.get(), from, to)) {
					LOGGER.info("Election signing keys do not exist or is not valid.");

					//Create CC_ELECTION_SIGNING_KEYS database entry. X509 Key Pair
					electionSigningKeys = createElectionSigningKeys(electionEventId, validFrom, validTo);

					LOGGER.info("Created election signing key pair");
				} else {
					//Checked in previous statement
					electionSigningKeys = optionalElectionSigningKeys.get();
				}
			} finally {
				lock.unlock();
				LOGGER.info("Released node lock");
			}
			return electionSigningKeys;
		} else {
			throw new TimeoutException("Failed to acquire node lock");
		}
	}

	@VisibleForTesting
	ElectionSigningKeys createElectionSigningKeys(final String electionEventId, final ZonedDateTime validFrom, final ZonedDateTime validTo)
			throws KeyManagementException {

		checkNotNull(validFrom);
		checkNotNull(validTo);

		return createElectionSigningKeys(electionEventId, Date.from(validFrom.toInstant()), Date.from(validTo.toInstant()));
	}

	@VisibleForTesting
	ElectionSigningKeys createElectionSigningKeys(final String electionEventId, final Date validFrom, final Date validTo)
			throws KeyManagementException {
		checkNotNull(electionEventId);
		checkNotNull(validFrom);
		checkNotNull(validTo);

		keysManager.throwIfNodeKeysAbsent();

		final ElectionSigningKeys electionSigningkeys;
		try {
			electionSigningkeys = generator.generateElectionSigningKeys(electionEventId, validFrom, validTo, keysManager.getNodeKeys());
		} catch (final KeyManagementException e) {
			final String errorGeneratingSigningCertificate = String.format(
					"Error generating the Control Component Signing Certificate. [electionEventId=%s, controlComponentId=%s]", electionEventId,
					controlComponentId);

			LOGGER.error(errorGeneratingSigningCertificate);
			throw e;
		}

		final String signingCertificateGenerated = String.format(
				"Control Component Signing Certificate successfully generated. [electionEventId=%s, controlComponentId=%s]", electionEventId,
				controlComponentId);
		LOGGER.info(signingCertificateGenerated);

		keysRepository.saveElectionSigningKeys(electionEventId, electionSigningkeys);

		final String keyPairsGeneratedStored = String.format(
				"Key pair successfully generated and stored. [electionEventId=%s, controlComponentId=%s]", electionEventId, controlComponentId);
		LOGGER.info(keyPairsGeneratedStored);

		return electionSigningkeys;
	}

	@VisibleForTesting
	Optional<ElectionSigningKeys> getElectionSigningKeys(final String electionEventId) throws KeyManagementException {
		checkNotNull(electionEventId);

		keysManager.throwIfNodeKeysAbsent();

		final ElectionSigningKeys cachedElectionSigningKeys = cache.getElectionSigningKeys(electionEventId);
		if (cachedElectionSigningKeys == null) {
			final Optional<ElectionSigningKeys> electionSigningKeys = keysRepository.loadElectionSigningKeys(electionEventId);
			electionSigningKeys.ifPresent(signingKeys -> cache.putElectionSigningKeys(electionEventId, signingKeys));
			return electionSigningKeys;
		} else {
			return Optional.of(cachedElectionSigningKeys);
		}
	}

	public X509Certificate getElectionSigningCertificate(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId)
				.orElseThrow(() -> new KeyManagementException("Can not get election signing certificate as election signing keys are not present."))
				.certificate();
	}

	public X509Certificate[] getElectionSigningCertificateChain(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId)
				.orElseThrow(
						() -> new KeyManagementException("Can not get election signing certificate chain as election signing keys are not present."))
				.certificateChain();
	}

	public PrivateKey getElectionSigningPrivateKey(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId)
				.orElseThrow(() -> new KeyManagementException("Can not get election signing private key as election signing keys are not present."))
				.privateKey();
	}

	/* Wether the election signing key is valid during the whole time period defined by validFrom and validTo*/
	@VisibleForTesting
	boolean isValidInPeriod(final ElectionSigningKeys electionSigningKeys, final Date validFrom, final Date validTo) {
		final X509Certificate certificate = electionSigningKeys.certificate();
		return !certificate.getNotBefore().after(validFrom) && !certificate.getNotAfter().before(validTo);
	}
}
