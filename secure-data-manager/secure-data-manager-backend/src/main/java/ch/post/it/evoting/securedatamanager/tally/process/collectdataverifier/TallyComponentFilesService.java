/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import static com.google.common.base.Preconditions.checkState;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet.toImmutableSet;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.setup.Constants.VERIFICATION_CARD_SET_PREFIX;

import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBox;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;

@Service
@ConditionalOnProperty("role.isTally")
public class TallyComponentFilesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TallyComponentFilesService.class);

	private final BallotBoxService ballotBoxService;
	private final EvotingConfigService evotingConfigService;
	private final TallyComponentVotesService tallyComponentVotesService;
	private final TallyComponentEch0222Service tallyComponentEch0222Service;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final SignatureKeystore<Alias> signatureKeystoreService;

	public TallyComponentFilesService(
			final BallotBoxService ballotBoxService,
			final EvotingConfigService evotingConfigService,
			final TallyComponentVotesService tallyComponentVotesService,
			final TallyComponentEch0222Service tallyComponentEch0222Service,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final SignatureKeystore<Alias> signatureKeystoreService) {
		this.ballotBoxService = ballotBoxService;
		this.evotingConfigService = evotingConfigService;
		this.tallyComponentVotesService = tallyComponentVotesService;
		this.tallyComponentEch0222Service = tallyComponentEch0222Service;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	/**
	 * Generates and persists the tally files.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException             if the election event id is null.
	 * @throws FailedValidationException        if the election event id is not a valid UUID.
	 * @throws IllegalStateException            if
	 *                                          <ul>
	 *                                           <li>the election event context payload is not signed.</li>
	 *                                           <li>the signature of the election event context payload could not be verified.</li>
	 *                                           <li>a ballot box is not consistent with the signed election event context.</li>
	 *                                           <li>a ballot box of the signed election event context is not decrypted.</li>
	 *                                          </ul>
	 * @throws InvalidPayloadSignatureException if the signature of the election event context payload is invalid.
	 */
	public void generate(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Generating tally files... [electionEventId: {}]", electionEventId);

		final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationToTallyComponentVotesPayloadMap =
				getAuthorizationToTallyComponentVotesPayloadMap(electionEventId);

		tallyComponentEch0222Service.generate(electionEventId, authorizationToTallyComponentVotesPayloadMap);

		LOGGER.info("Tally files successfully generated. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Copy the generated tally files to the output path.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public void copyToOutput(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Copying tally files... [electionEventId: {}]", electionEventId);

		tallyComponentEch0222Service.copyToOutput(electionEventId);

		LOGGER.info("Tally files successfully copied. [electionEventId: {}]", electionEventId);
	}

	/**
	 * @return the map of configuration authorizations to corresponding tally component votes payload for all ballot boxes of the signature-verified
	 * election event context, each of which must be decrypted. The mapping is done through the field
	 * {@link AuthorizationType#getAuthorizationIdentification()}, which is recovered from that same signed payload. The ballot box description and
	 * status, which come from the unsigned database dump, are only cross-checked against the signed data.
	 */
	private ImmutableMap<AuthorizationType, TallyComponentVotesPayload> getAuthorizationToTallyComponentVotesPayloadMap(final String electionEventId) {

		final Configuration configuration = evotingConfigService.load();
		final ImmutableList<AuthorizationType> allAuthorizations = ImmutableList.from(configuration.getAuthorizations().getAuthorization());

		final ElectionEventContext electionEventContext = loadElectionEventContextPayload(electionEventId).getElectionEventContext();

		final ImmutableList<BallotBox> decryptedBallotBoxes = ballotBoxService.getBallotBoxes(electionEventId).stream()
				.filter(ballotBox -> BallotBoxStatus.DECRYPTED.name().equals(ballotBox.status()))
				.collect(toImmutableList());

		checkAllSignedBallotBoxesAreDecrypted(electionEventId, electionEventContext, decryptedBallotBoxes);

		record TallyComponentVotesTuple(AuthorizationType authorization, TallyComponentVotesPayload tallyComponentVotesPayload) {
		}

		return decryptedBallotBoxes.stream()
				.parallel()
				.map(ballotBox -> {
					final String ballotBoxId = ballotBox.id();

					final VerificationCardSetContext verificationCardSetContext = electionEventContext.verificationCardSetContexts().stream()
							.filter(context -> context.getBallotBoxId().equals(ballotBoxId))
							.collect(MoreCollectors.onlyElement());

					// The authorization identification is carried by the signed verification card set alias, prefixed.
					final String verificationCardSetAlias = verificationCardSetContext.getVerificationCardSetAlias();
					checkState(verificationCardSetAlias.startsWith(VERIFICATION_CARD_SET_PREFIX),
							"The verification card set alias does not start with the expected prefix. [electionEventId: %s, ballotBoxId: %s, verificationCardSetAlias: %s, expectedPrefix: %s]",
							electionEventId, ballotBoxId, verificationCardSetAlias, VERIFICATION_CARD_SET_PREFIX);
					final String authorizationIdentification = verificationCardSetAlias.substring(VERIFICATION_CARD_SET_PREFIX.length());

					final AuthorizationType authorization = allAuthorizations.stream().parallel()
							.filter(authorizationType -> authorizationType.getAuthorizationIdentification().equals(authorizationIdentification))
							.collect(MoreCollectors.onlyElement());

					checkState(authorization.getAuthorizationName().equals(verificationCardSetContext.getVerificationCardSetDescription()),
							"The authorization name does not match the verification card set description of the signed election event context. [electionEventId: %s, ballotBoxId: %s, authorizationName: %s, verificationCardSetDescription: %s]",
							electionEventId, ballotBoxId, authorization.getAuthorizationName(),
							verificationCardSetContext.getVerificationCardSetDescription());

					checkState(verificationCardSetContext.getVerificationCardSetDescription().equals(ballotBox.description()),
							"The ballot box description does not match the signed verification card set description. [electionEventId: %s, ballotBoxId: %s, ballotBoxDescription: %s, verificationCardSetDescription: %s]",
							electionEventId, ballotBoxId, ballotBox.description(),
							verificationCardSetContext.getVerificationCardSetDescription());

					return new TallyComponentVotesTuple(authorization, tallyComponentVotesService.load(electionEventId, ballotBoxId));
				})
				.collect(toImmutableMap(TallyComponentVotesTuple::authorization, TallyComponentVotesTuple::tallyComponentVotesPayload));
	}

	/**
	 * Checks that every ballot box of the signature-verified election event context is decrypted. The ballot box status comes from the unsigned
	 * database dump, so without this check an attacker could silently drop a counting circle from the eCH-0222 file by downgrading its status.
	 */
	private void checkAllSignedBallotBoxesAreDecrypted(final String electionEventId, final ElectionEventContext electionEventContext,
			final ImmutableList<BallotBox> decryptedBallotBoxes) {

		final ImmutableSet<String> decryptedBallotBoxIds = decryptedBallotBoxes.stream()
				.map(BallotBox::id)
				.collect(toImmutableSet());

		final ImmutableList<String> missingBallotBoxIds = electionEventContext.verificationCardSetContexts().stream()
				.map(VerificationCardSetContext::getBallotBoxId)
				.filter(ballotBoxId -> !decryptedBallotBoxIds.contains(ballotBoxId))
				.sorted()
				.collect(toImmutableList());

		checkState(missingBallotBoxIds.isEmpty(),
				"Some ballot boxes of the signed election event context are not decrypted. [electionEventId: %s, missingBallotBoxIds: %s]",
				electionEventId, missingBallotBoxIds);
	}

	private ElectionEventContextPayload loadElectionEventContextPayload(final String electionEventId) {
		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);

		final CryptoPrimitivesSignature signature = electionEventContextPayload.getSignature();

		checkState(signature != null, "The signature of the election event context payload is null. [electionEventId: %s]", electionEventId);

		final Hashable additionalContextData = ChannelSecurityContextData.electionEventContext(electionEventId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload,
					additionalContextData, signature.signatureContents());
		} catch (final SignatureException _) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the election event context. [electionEventId: %s]", electionEventId));
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(ElectionEventContextPayload.class,
					String.format("[electionEventId: %s]", electionEventId));
		}
		return electionEventContextPayload;
	}

}
