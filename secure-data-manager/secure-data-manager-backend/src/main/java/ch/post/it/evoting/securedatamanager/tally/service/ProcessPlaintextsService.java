/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.security.SignatureException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.TallyComponentShufflePayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline.ProcessPlaintextsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline.ProcessPlaintextsContext;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline.ProcessPlaintextsOutput;

/**
 * Handles the processing plaintexts step of the offline mixing.
 */
@Service
@ConditionalOnProperty("role.isTally")
public class ProcessPlaintextsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessPlaintextsService.class);

	private final ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final TallyComponentVotesService tallyComponentVotesService;
	private final EncryptionParametersTallyService encryptionParametersTallyService;

	public ProcessPlaintextsService(final ProcessPlaintextsAlgorithm processPlaintextsAlgorithm,
			@Qualifier("keystoreServiceSdmTally")
			final SignatureKeystore<Alias> signatureKeystoreService,
			final TallyComponentVotesService tallyComponentVotesService,
			final EncryptionParametersTallyService encryptionParametersTallyService) {
		this.processPlaintextsAlgorithm = processPlaintextsAlgorithm;
		this.signatureKeystoreService = signatureKeystoreService;
		this.tallyComponentVotesService = tallyComponentVotesService;
		this.encryptionParametersTallyService = encryptionParametersTallyService;
	}

	/**
	 * Factorizes each plaintext vote and saves the list of selected encoded voting options.
	 *
	 * @param electionEventId              the identifier of the election. Must be non-null and a valid UUID.
	 * @param ballotId                     the identifier of the ballot. Must be non-null and a valid UUID.
	 * @param ballotBoxId                  the identifier of the ballot box. Must be non-null and a valid UUID.
	 * @param tallyComponentShufflePayload the tally component shuffle payload. Must be non-null.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 */
	public void processPlaintexts(final String electionEventId, final String ballotId, final String ballotBoxId,
			final TallyComponentShufflePayload tallyComponentShufflePayload, final PrimesMappingTable primesMappingTable) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);
		checkNotNull(tallyComponentShufflePayload);
		checkNotNull(primesMappingTable);

		checkArgument(electionEventId.equals(tallyComponentShufflePayload.getElectionEventId()),
				"The tally component shuffle payload's election event ID must be the same as the given election event ID.");
		checkArgument(ballotBoxId.equals(tallyComponentShufflePayload.getBallotBoxId()),
				"The tally component shuffle payload's ballot box ID must be the same as the given election event ID.");
		checkArgument(tallyComponentShufflePayload.getEncryptionGroup().equals(primesMappingTable.getEncryptionGroup()),
				"The tally component shuffle payload and primes mapping table must have the same group.");

		final GqGroup encryptionGroup = encryptionParametersTallyService.loadEncryptionGroup(electionEventId);
		final ProcessPlaintextsContext context = new ProcessPlaintextsContext(encryptionGroup, electionEventId, ballotBoxId, primesMappingTable);
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes = tallyComponentShufflePayload.getVerifiablePlaintextDecryption()
				.getDecryptedVotes();

		final ProcessPlaintextsOutput processPlaintextsAlgorithmOutput = processPlaintextsAlgorithm.processPlaintexts(context, decryptedVotes);

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> encodedSelectedVotingOptions = processPlaintextsAlgorithmOutput.getSelectedEncodedVotingOptions();
		final List<List<String>> actualSelectedVotingOptions = processPlaintextsAlgorithmOutput.getSelectedDecodedVotingOptions();
		final List<List<String>> decodedWriteInVotes = processPlaintextsAlgorithmOutput.getSelectedDecodedWriteInVotes();

		final TallyComponentVotesPayload tallyComponentVotesPayload = createTallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId,
				decryptedVotes.getGroup(), encodedSelectedVotingOptions, actualSelectedVotingOptions, decodedWriteInVotes);
		tallyComponentVotesService.save(tallyComponentVotesPayload);
		LOGGER.info("Persisted tally component votes. [electionEventId: {}, ballotId: {}, ballotBoxId: {}]", electionEventId, ballotId, ballotBoxId);
	}

	private TallyComponentVotesPayload createTallyComponentVotesPayload(final String electionEventId, final String ballotId, final String ballotBoxId,
			final GqGroup encryptionGroup, final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> encodedSelectedVotingOptions,
			final List<List<String>> actualSelectedVotingOptions, final List<List<String>> decodedWriteInVotes) {

		final TallyComponentVotesPayload tallyComponentVotesPayload = new TallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId,
				encryptionGroup, encodedSelectedVotingOptions, actualSelectedVotingOptions, decodedWriteInVotes);

		final CryptoPrimitivesSignature signature = getPayloadSignature(tallyComponentVotesPayload);
		tallyComponentVotesPayload.setSignature(signature);

		return tallyComponentVotesPayload;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final TallyComponentVotesPayload payload) {
		final String electionEventId = payload.getElectionEventId();
		final String ballotBoxId = payload.getBallotBoxId();

		final Hashable additionalContextData = ChannelSecurityContextData.tallyComponentVotes(electionEventId, ballotBoxId);

		try {
			return new CryptoPrimitivesSignature(signatureKeystoreService.generateSignature(payload, additionalContextData));
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format(
							"Could not generate the tally component votes payload signature. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
							electionEventId, payload.getBallotId(), ballotBoxId));
		}
	}
}
