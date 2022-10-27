/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.cryptoprimitives.domain.election.ElectionEventContext;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTable;
import ch.post.it.evoting.cryptoprimitives.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;
import ch.post.it.evoting.securedatamanager.ElectoralBoardHashesPayloadService;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.BallotConfigService;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.ElectionEventService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

@Service
@ConditionalOnProperty("role.isConfig")
public class ElectoralBoardPersistenceService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardPersistenceService.class);

	private final VotingCardSetRepository votingCardSetRepository;
	private final BallotBoxRepository ballotBoxRepository;
	private final BallotConfigService ballotConfigService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final ElectionEventService electionEventService;
	private final PrimesMappingTableService primesMappingTableService;
	private final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig;
	private final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService;

	public ElectoralBoardPersistenceService(
			final VotingCardSetRepository votingCardSetRepository,
			final BallotBoxRepository ballotBoxRepository,
			final BallotConfigService ballotConfigService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final ElectionEventService electionEventService,
			final PrimesMappingTableService primesMappingTableService,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig,
			final ElectoralBoardHashesPayloadService electoralBoardHashesPayloadService) {
		this.votingCardSetRepository = votingCardSetRepository;
		this.ballotBoxRepository = ballotBoxRepository;
		this.ballotConfigService = ballotConfigService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.electionEventService = electionEventService;
		this.primesMappingTableService = primesMappingTableService;
		this.signatureKeystoreServiceSdmConfig = signatureKeystoreServiceSdmConfig;
		this.electoralBoardHashesPayloadService = electoralBoardHashesPayloadService;
	}

	/**
	 * Persists the given inputs in the electoral board and election event context json files.
	 *
	 * @param electionEventId                      the election event id. Must be non-null and a valid UUID.
	 * @param controlComponentPublicKeys           the control component public keys. Must be non-null.
	 * @param choiceReturnCodesEncryptionPublicKey the choice return codes encryption public key. Must be non-null.
	 * @param electionPublicKey                    the election public key. Must be non-null.
	 * @param electoralBoardPublicKey              the electoral board public key. Must be non-null.
	 * @param electoralBoardSchnorrProofs          the electoral board schnorr proofs. Must be non-null.
	 * @param electoralBoardMembersHashes          the hashes of the electoral board members' passwords. Must be non-null.
	 * @throws FailedValidationException if the election event id is invalid.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws IllegalStateException     if any hash is empty.
	 */
	public void persist(final String electionEventId, final List<ControlComponentPublicKeys> controlComponentPublicKeys,
			final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey, final ElGamalMultiRecipientPublicKey electionPublicKey,
			final ElGamalMultiRecipientPublicKey electoralBoardPublicKey, GroupVector<SchnorrProof, ZqGroup> electoralBoardSchnorrProofs,
			final List<byte[]> electoralBoardMembersHashes) {

		validateUUID(electionEventId);
		checkNotNull(controlComponentPublicKeys);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
		checkNotNull(electionPublicKey);
		checkNotNull(electoralBoardPublicKey);
		checkNotNull(electoralBoardSchnorrProofs);
		final List<byte[]> immutableHashes = List.copyOf(checkNotNull(electoralBoardMembersHashes).stream().map(byte[]::clone).toList());
		immutableHashes.forEach(Preconditions::checkNotNull);
		immutableHashes.forEach(hash -> checkArgument(hash.length > 0));

		final ElectoralBoardHashesPayload electoralBoardHashesPayload = createElectoralBoardHashesPayload(electionEventId, immutableHashes);
		electoralBoardHashesPayloadService.save(electoralBoardHashesPayload);

		LOGGER.info("Electoral board hashes payload successfully persisted. [electionEventId: {}]", electionEventId);

		final List<VerificationCardSetContext> verificationCardSetContexts = buildVerificationCardSetContexts(electionEventId);

		final LocalDateTime startTime = electionEventService.getDateFrom(electionEventId);
		final LocalDateTime finishTime = electionEventService.getDateTo(electionEventId);

		final ElectionEventContext electionEventContext = new ElectionEventContext(electionEventId, verificationCardSetContexts,
				controlComponentPublicKeys, electoralBoardPublicKey, electoralBoardSchnorrProofs, electionPublicKey,
				choiceReturnCodesEncryptionPublicKey, startTime, finishTime);
		final ElectionEventContextPayload electionEventContextPayload = createElectionEventContextPayload(electionPublicKey.getGroup(),
				electionEventContext);
		electionEventContextPayloadService.save(electionEventContextPayload);

		LOGGER.info("Election event context payload successfully persisted. [electionEventId: {}]", electionEventId);
	}

	private ElectoralBoardHashesPayload createElectoralBoardHashesPayload(final String electionEventId, final List<byte[]> immutableHashes) {
		final ElectoralBoardHashesPayload electoralBoardHashesPayload = new ElectoralBoardHashesPayload(electionEventId, immutableHashes);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentElectoralBoardHashes(electionEventId);

		final CryptoPrimitivesSignature electoralBoardHashesPayloadSignature = getPayloadSignature(electoralBoardHashesPayload,
				additionalContextData);
		electoralBoardHashesPayload.setSignature(electoralBoardHashesPayloadSignature);
		return electoralBoardHashesPayload;
	}

	private ElectionEventContextPayload createElectionEventContextPayload(final GqGroup group, final ElectionEventContext electionEventContext) {
		final String electionEventId = electionEventContext.electionEventId();
		final ElectionEventContextPayload electionEventContextPayload = new ElectionEventContextPayload(group, electionEventContext);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentPublicKeys(electionEventId);

		final CryptoPrimitivesSignature electionEventContextPayloadSignature = getPayloadSignature(electionEventContextPayload,
				additionalContextData);
		electionEventContextPayload.setSignature(electionEventContextPayloadSignature);

		return electionEventContextPayload;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final SignedPayload payload, final Hashable additionalContextData) {
		try {
			final byte[] signature = signatureKeystoreServiceSdmConfig.generateSignature(payload, additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Failed to generate payload signature. [%s, %s]", payload.getClass().getName(), additionalContextData));
		}

	}

	private List<VerificationCardSetContext> buildVerificationCardSetContexts(final String electionEventId) {
		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIds(electionEventId);

		return votingCardSetIds.stream()
				.map(votingCardSetId -> {
					final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);
					final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);
					final String ballotId = ballotBoxRepository.getBallotId(ballotBoxId);
					final Ballot ballot = ballotConfigService.getBallot(electionEventId, ballotId);

					final boolean testBallotBox = ballotBoxRepository.isTestBallotBox(ballotBoxId);
					final int numberOfWriteInFields = new CombinedCorrectnessInformation(ballot).getTotalNumberOfWriteInOptions();
					final int gracePeriod = ballotBoxRepository.getGracePeriod(ballotBoxId);
					final PrimesMappingTable primesMappingTable = primesMappingTableService.load(electionEventId, verificationCardSetId);

					final int numberOfVotingCards;
					try {
						numberOfVotingCards = votingCardSetRepository.getNumberOfVotingCards(electionEventId, votingCardSetId);
					} catch (final ResourceNotFoundException e) {
						throw new IllegalStateException(
								String.format("Number of voting cards not found. [electionEventId: %s, votingCardSetId: %s]", electionEventId,
										votingCardSetId));
					}

					return new VerificationCardSetContext(verificationCardSetId, ballotBoxId, testBallotBox, numberOfWriteInFields,
							numberOfVotingCards, gracePeriod, primesMappingTable);
				})
				.toList();
	}

}
