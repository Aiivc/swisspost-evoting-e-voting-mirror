/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import static ch.post.it.evoting.cryptolib.commons.validations.Validate.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.stringToInteger;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.bouncycastle.cms.CMSException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.cryptolib.returncode.VoterCodesService;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ReturnCodeGenerationInput;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ReturnCodeGenerationRequestPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.domain.cryptoadapters.CryptoAdapters;
import ch.post.it.evoting.domain.election.EncryptionParameters;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.commons.CryptolibPayloadSignatureService;
import ch.post.it.evoting.securedatamanager.commons.VerificationCardSet;
import ch.post.it.evoting.securedatamanager.config.commons.utils.EncryptionParametersLoader;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.PayloadStorageException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.ReturnCodeGenerationRequestPayloadFileSystemRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;

/**
 * Service that deals with the pre-computation of voting card sets.
 * <p>
 * It implements the GenVerDat algorithm described in the cryptographic protocol.
 */
@Service
public class GenerateVerificationData extends BaseVotingCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(GenerateVerificationData.class);

	private final CryptoPrimitives cryptoPrimitives;
	private final IdleStatusService idleStatusService;
	private final BallotBoxRepository ballotBoxRepository;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final VoterCodesService voterCodesService;
	private final CryptolibPayloadSignatureService payloadSignatureService;
	private final ReturnCodeGenerationRequestPayloadFileSystemRepository returnCodeGenerationRequestPayloadRepository;
	private final AdminBoardService adminBoardService;
	private final BallotService ballotService;
	private final EncryptionParametersLoader encryptionParametersLoader;
	private final HashService hashService;

	@Value("${tenantID}")
	private String tenantId;

	@Value("${choiceCodeGenerationChunkSize:100}")
	private int chunkSize;

	private ElGamalMultiRecipientPublicKey setupPublicKey;

	@Autowired
	public GenerateVerificationData(final CryptoPrimitives cryptoPrimitives, final IdleStatusService idleStatusService,
			final BallotBoxRepository ballotBoxRepository, final ConfigurationEntityStatusService configurationEntityStatusService,
			final VoterCodesService voterCodesService, final CryptolibPayloadSignatureService payloadSignatureService,
			final ReturnCodeGenerationRequestPayloadFileSystemRepository returnCodeGenerationRequestPayloadRepository,
			final AdminBoardService adminBoardService, final BallotService ballotService, final EncryptionParametersLoader encryptionParametersLoader,
			@Qualifier("cryptoPrimitivesHashService")
			final HashService hashService) {

		this.cryptoPrimitives = cryptoPrimitives;
		this.idleStatusService = idleStatusService;
		this.ballotBoxRepository = ballotBoxRepository;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.voterCodesService = voterCodesService;
		this.payloadSignatureService = payloadSignatureService;
		this.returnCodeGenerationRequestPayloadRepository = returnCodeGenerationRequestPayloadRepository;
		this.adminBoardService = adminBoardService;
		this.ballotService = ballotService;
		this.encryptionParametersLoader = encryptionParametersLoader;
		this.hashService = hashService;
	}

	/**
	 * Pre-compute a voting card set.
	 *
	 * @throws InvalidStatusTransitionException If the original status does not allow pre-computing
	 * @throws GeneralCryptoLibException        If an error occurs while processing operations with the cryptolib.
	 * @throws PayloadStorageException          If an error occurs while storing the payload.
	 * @throws PayloadSignatureException        If an error occurs while signing the payload.
	 */
	public void precompute(final String votingCardSetId, final String electionEventId, final String administrationBoardPrivateKeyPEM,
			final String adminBoardId)
			throws ResourceNotFoundException, InvalidStatusTransitionException, GeneralCryptoLibException, PayloadStorageException,
			PayloadSignatureException {

		validateUUID(votingCardSetId);
		validateUUID(electionEventId);

		if (!idleStatusService.getIdLock(votingCardSetId)) {
			return;
		}

		// Construct the matching verification card set context.
		final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);
		final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);

		final VerificationCardSet precomputeContext = new VerificationCardSet(electionEventId, ballotBoxId, votingCardSetId, verificationCardSetId,
				adminBoardId
		);

		try {
			performPrecompute(precomputeContext, administrationBoardPrivateKeyPEM);
		} finally {
			idleStatusService.freeIdLock(votingCardSetId);
		}
	}

	private void performPrecompute(final VerificationCardSet precomputeContext, final String administrationBoardPrivateKeyPEM)
			throws ResourceNotFoundException, InvalidStatusTransitionException, PayloadStorageException, PayloadSignatureException {

		LOGGER.info("Starting pre-computation of voting card set {}...", precomputeContext.getVotingCardSetId());

		final Status fromStatus = Status.LOCKED;
		final Status toStatus = Status.PRECOMPUTED;

		checkVotingCardSetStatusTransition(precomputeContext.getElectionEventId(), precomputeContext.getVotingCardSetId(), fromStatus, toStatus);

		final int numberOfVotingCardsToGenerate = votingCardSetRepository
				.getNumberOfVotingCards(precomputeContext.getElectionEventId(), precomputeContext.getVotingCardSetId());

		LOGGER.info("Generating {} voting cards for votingCardSetId {}...", numberOfVotingCardsToGenerate, precomputeContext.getVotingCardSetId());

		// Get the setup public key.
		setupPublicKey = getSetupPublicKey(precomputeContext);
		final GqGroup electionGqGroup = setupPublicKey.getGroup();

		returnCodeGenerationRequestPayloadRepository.remove(precomputeContext.getElectionEventId(), precomputeContext.getVerificationCardSetId());

		// Retrieve the prime numbers representing the voting options.
		final List<GqElement> encodedVotingOptions = getEncodedVotingOptionsForBallotBox(precomputeContext, electionGqGroup);

		// Build payloads to request the return code generation (choice return codes and vote cast return code) from the control components.

		// Build full-sized chunks (i.e. with `chunkSize` elements)
		final int fullChunkCount = numberOfVotingCardsToGenerate / chunkSize;
		for (int i = 0; i < fullChunkCount; i++) {
			// Generate verification data for the chunk.
			generateRequestPayload(precomputeContext, encodedVotingOptions, i, chunkSize, administrationBoardPrivateKeyPEM);
		}

		// Build an eventual last chunk with the remaining elements.
		final int lastChunkSize = numberOfVotingCardsToGenerate % chunkSize;
		if (lastChunkSize > 0) {
			generateRequestPayload(precomputeContext, encodedVotingOptions, fullChunkCount, lastChunkSize, administrationBoardPrivateKeyPEM);
		}

		LOGGER.info("Generation of {} voting cards for votingCardSetId {} successful.", numberOfVotingCardsToGenerate,
				precomputeContext.getVotingCardSetId());

		// Update the voting card set status to 'pre-computed'.
		configurationEntityStatusService.update(toStatus.name(), precomputeContext.getVotingCardSetId(), votingCardSetRepository);
	}

	/**
	 * Generates the verification data with genVerData and creates the ReturnCodeGenerationRequestPayload.
	 */
	private void generateRequestPayload(final VerificationCardSet precomputeContext, final List<GqElement> encodedVotingOptions, final int chunkId,
			final int chunkSize, final String administrationBoardPrivateKeyPEM)
			throws PayloadSignatureException, PayloadStorageException {

		// Generate verification data. Since we chunk the payloads, we are not directly working with the number of eligible voters (N_E),
		// but rather with the chunk size as input of the algorithm.
		LOGGER.debug("Generating verification data for verificationCardSet {} and chunk {}...", precomputeContext.getVerificationCardSetId(),
				chunkId);
		final GenVerDatOutput genVerDatOutput = genVerDat(chunkSize, encodedVotingOptions, precomputeContext);

		// Persist casting keys and verification card key pairs.
		persistBallotCastingKeys(precomputeContext, genVerDatOutput);
		persistVerificationCardKeyPairs(precomputeContext, genVerDatOutput);

		LOGGER.debug("Generation of verification data for verificationCardSet {} and chunk {} successful. Creating payload...",
				precomputeContext.getVerificationCardSetId(),
				chunkId);

		// Create the payload.
		final ReturnCodeGenerationRequestPayload payload = createRequestPayload(precomputeContext, chunkId, genVerDatOutput,
				administrationBoardPrivateKeyPEM);

		// Store the payload.
		returnCodeGenerationRequestPayloadRepository.store(payload);
	}

	private ReturnCodeGenerationRequestPayload createRequestPayload(final VerificationCardSet precomputeContext, final int chunkId,
			final GenVerDatOutput genVerDatOutput, final String administrationBoardPrivateKeyPEM) throws PayloadSignatureException {

		// Create payload.
		final List<ReturnCodeGenerationInput> returnCodeGenerationInputList = new ArrayList<>();
		for (int j = 0; j < genVerDatOutput.size(); j++) {
			final String verificationCardId = genVerDatOutput.getVerificationCardIds().get(j);
			final ElGamalMultiRecipientCiphertext encryptedHashedConfirmationKey = genVerDatOutput.getEncryptedHashedConfirmationKeys().get(j);
			final ElGamalMultiRecipientCiphertext encryptedHashedPartialChoiceReturnCodes = genVerDatOutput.getEncryptedHashedPartialChoiceReturnCodes()
					.get(j);
			final ElGamalMultiRecipientPublicKey verificationCardPublicKey = genVerDatOutput.getVerificationCardKeyPairs().get(j).getPublicKey();

			returnCodeGenerationInputList
					.add(new ReturnCodeGenerationInput(verificationCardId, encryptedHashedConfirmationKey, encryptedHashedPartialChoiceReturnCodes,
							verificationCardPublicKey));
		}
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(getBallot(precomputeContext));
		final ReturnCodeGenerationRequestPayload payload = new ReturnCodeGenerationRequestPayload(tenantId, precomputeContext.getElectionEventId(),
				precomputeContext.getVerificationCardSetId(), genVerDatOutput.getPartialChoiceReturnCodesAllowList(), chunkId,
				genVerDatOutput.getGroup(), returnCodeGenerationInputList, combinedCorrectnessInformation);

		// Sign the payload.
		LOGGER.debug("Signing payload for verificationCardSet {} and chunkId {}...", precomputeContext.getVerificationCardSetId(), chunkId);
		try {
			signPayload(precomputeContext, payload, administrationBoardPrivateKeyPEM);
		} catch (final CertificateManagementException | PayloadSignatureException e) {
			throw new PayloadSignatureException(e);
		}

		LOGGER.debug("Payload successfully created and signed for verificationCardSet {} and chunkId {}.",
				precomputeContext.getVerificationCardSetId(), chunkId);

		return payload;
	}

	/**
	 * Signs a return code generation request payload.
	 *
	 * @param precomputeContext the request context.
	 * @param payload           the payload to sign.
	 * @throws PayloadSignatureException      If an error occurs while getting the admin board's signing key.
	 * @throws CertificateManagementException If an error occurs while getting the admin board's certificate chain.
	 */
	private void signPayload(final VerificationCardSet precomputeContext, final ReturnCodeGenerationRequestPayload payload,
			final String administrationBoardPrivateKeyPEM)
			throws PayloadSignatureException, CertificateManagementException {
		// Get the admin board's signing key.
		final PrivateKey signingKey;
		try {
			signingKey = PemUtils.privateKeyFromPem(administrationBoardPrivateKeyPEM);
		} catch (final GeneralCryptoLibException e) {
			throw new PayloadSignatureException(e);
		}

		// Get the admin board's certificate chain.
		final X509Certificate[] certificateChain = adminBoardService.getCertificateChain(precomputeContext.getAdminBoardId());

		// Hash and sign the payload.
		final byte[] payloadHash = hashService.recursiveHash(payload);
		final CryptoPrimitivesPayloadSignature signature = payloadSignatureService.sign(payloadHash, signingKey, certificateChain);
		payload.setSignature(signature);
	}

	/**
	 * Initialize the control components' computation of the return codes.
	 *
	 * @param eligibleVoters       N<sub>E</sub>, the number of eligible voters. Must be strictly greater than 0.
	 * @param encodedVotingOptions p&#771;, the encoded voting options as prime numbers. Must no contain any null.
	 * @param verificationCardSet  the corresponding verification card set.
	 * @return the generated verification data as a {@link GenVerDatOutput}.
	 * @throws NullPointerException     if {@code encodedVotingOptions} is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>{@code encodedVotingOptions} contains any null</li>
	 *                                      <li>{@code eligibleVoters} is not strictly greater than 0</li>
	 *                                      <li>The number of voting options is greater than the secret key length</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	private GenVerDatOutput genVerDat(final int eligibleVoters, final List<GqElement> encodedVotingOptions,
			final VerificationCardSet verificationCardSet) {
		checkNotNull(encodedVotingOptions);
		checkNotNull(verificationCardSet);
		checkArgument(eligibleVoters > 0, "The number of eligible voters must be strictly greater than 0.");
		checkArgument(encodedVotingOptions.stream().allMatch(Objects::nonNull), "The encoded voting options must not contain any null elements.");

		final int N_E = eligibleVoters;
		final String ee = verificationCardSet.getElectionEventId();
		final int l_ID = Constants.BASE16_ID_LENGTH;
		final ImmutableList<GqElement> p_tilde = ImmutableList.copyOf(encodedVotingOptions);
		final ElGamalMultiRecipientPublicKey pk_setup = setupPublicKey;
		final int n = p_tilde.size();
		final int omega = pk_setup.size();
		checkArgument(n <= omega, "The number of voting options must be smaller than or equal to the setup secret key length.");

		final GqGroup gqGroup = pk_setup.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(gqGroup);
		final RandomService randomService = new RandomService();
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(getBallot(verificationCardSet));

		// Output variables.
		final List<String> vc = new ArrayList<>();
		final List<ElGamalMultiRecipientKeyPair> verificationCardKeyPairs = new ArrayList<>();
		final List<String> BCK = new ArrayList<>();
		final List<ElGamalMultiRecipientCiphertext> c_pCC = new ArrayList<>();
		final List<ElGamalMultiRecipientCiphertext> c_ck = new ArrayList<>();

		// Algorithm.
		List<String> L_pCC = new ArrayList<>();
		for (int i = 0; i < N_E; i++) {
			final String vc_id = cryptoPrimitives.genRandomBase16String(l_ID).toLowerCase();
			final ElGamalMultiRecipientKeyPair verificationCardKeyPair = ElGamalMultiRecipientKeyPair.genKeyPair(gqGroup, 1, randomService);

			// Compute hpCC_id.
			final List<GqElement> hpCC_id_elements = new ArrayList<>();
			final ZqElement k_id = verificationCardKeyPair.getPrivateKey().get(0);
			for (int k = 0; k < n; k++) {
				final GqElement p_k = p_tilde.get(k);
				final GqElement pCC_id_k = p_k.exponentiate(k_id);
				final GqElement hpCC_id_k = hashService.hashAndSquare(pCC_id_k.getValue(), gqGroup);
				final String ci = combinedCorrectnessInformation.getCorrectnessIdForVotingOptionIndex(k);
				final byte[] lpCC_id_k = hashService.recursiveHash(hpCC_id_k, HashableString.from(vc_id), HashableString.from(ee),
						HashableString.from(ci));
				L_pCC.add(Base64.getEncoder().encodeToString(lpCC_id_k));

				hpCC_id_elements.add(hpCC_id_k);
			}
			final ElGamalMultiRecipientMessage hpCC_id = new ElGamalMultiRecipientMessage(hpCC_id_elements);

			// Compute c_pCC_id.
			final ZqElement hpCC_id_exponent = ZqElement.create(cryptoPrimitives.genRandomInteger(gqGroup.getQ()), zqGroup);
			final ElGamalMultiRecipientCiphertext c_pCC_id = ElGamalMultiRecipientCiphertext.getCiphertext(hpCC_id, hpCC_id_exponent, pk_setup);

			// Generate BCK_id.
			final String BCK_id = voterCodesService.generateBallotCastingKey();

			// Compute c_ck_id.
			final GqElement hBCK_id = hashService.hashAndSquare(stringToInteger(BCK_id), gqGroup);
			final GqElement CK_id = hBCK_id.exponentiate(k_id);

			final ElGamalMultiRecipientMessage hCK_id = new ElGamalMultiRecipientMessage(
					Collections.singletonList(hashService.hashAndSquare(CK_id.getValue(), gqGroup)));

			final ZqElement hCKExponent = ZqElement.create(cryptoPrimitives.genRandomInteger(gqGroup.getQ()), zqGroup);
			final ElGamalMultiRecipientCiphertext c_ck_id = ElGamalMultiRecipientCiphertext.getCiphertext(hCK_id, hCKExponent, pk_setup);

			// Outputs.
			vc.add(vc_id);
			verificationCardKeyPairs.add(verificationCardKeyPair);
			BCK.add(BCK_id);
			c_pCC.add(c_pCC_id);
			c_ck.add(c_ck_id);
		}
		L_pCC = order(L_pCC);

		return new GenVerDatOutput(vc, verificationCardKeyPairs, L_pCC, BCK, GroupVector.from(c_pCC), GroupVector.from(c_ck));
	}

	/**
	 * Orders a list of strings lexicographically.
	 *
	 * @param toOrder the list to order.
	 * @return the lexicographically ordered list of strings.
	 */
	@VisibleForTesting
	protected List<String> order(final List<String> toOrder) {
		Collections.sort(toOrder);

		return toOrder;
	}

	private void persistVerificationCardKeyPairs(final VerificationCardSet precomputeContext, final GenVerDatOutput genVerDatOutput) {

		final Path verificationCardSetKeyPairsPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR)
				.resolve(precomputeContext.getElectionEventId())
				.resolve(Constants.CONFIG_DIR_NAME_OFFLINE).resolve(Constants.CONFIG_VERIFICATION_CARDS_KEY_PAIR_DIRECTORY)
				.resolve(precomputeContext.getVerificationCardSetId());
		try {
			Files.createDirectories(verificationCardSetKeyPairsPath);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to create all directories along the path %s.", verificationCardSetKeyPairsPath), e);
		}

		for (int i = 0; i < genVerDatOutput.size(); i++) {
			final String verificationCardId = genVerDatOutput.getVerificationCardIds().get(i);
			final ElGamalMultiRecipientKeyPair keyPair = genVerDatOutput.getVerificationCardKeyPairs().get(i);
			final ElGamalMultiRecipientPublicKey publicKey = keyPair.getPublicKey();
			final ElGamalMultiRecipientPrivateKey privateKey = keyPair.getPrivateKey();
			final GqGroup gqGroup = keyPair.getGroup();

			final String verificationCardSecretKey;
			final String verificationCardPublicKey;

			// Convert keys to cryptolib.
			final ElGamalPublicKey elGamalPublicKey = CryptoAdapters.convert(publicKey);
			final ElGamalPrivateKey elGamalPrivateKey = CryptoAdapters.convert(privateKey, gqGroup);
			try {
				verificationCardSecretKey = elGamalPrivateKey.toJson();
				verificationCardPublicKey = elGamalPublicKey.toJson();
			} catch (final GeneralCryptoLibException e) {
				throw new IllegalArgumentException("Failed to convert keys to json.", e);
			}

			final Path verificationCardKeyPairFilePath = verificationCardSetKeyPairsPath.resolve(verificationCardId + Constants.KEY);

			try {
				FileUtils.writeByteArrayToFile(verificationCardKeyPairFilePath.toFile(),
						(verificationCardSecretKey + System.lineSeparator() + verificationCardPublicKey).getBytes(StandardCharsets.UTF_8));
			} catch (final IOException e) {
				throw new IllegalStateException("Error saving verification cards key pairs", e);
			}
		}
	}

	@VisibleForTesting
	void persistBallotCastingKeys(final VerificationCardSet precomputeContext, final GenVerDatOutput genVerDatOutput) {
		LOGGER.info("Persisting the ballot casting keys for for the electionEventId {} and verificationCardSetId {}.",
				precomputeContext.getElectionEventId(),
				precomputeContext.getVerificationCardSetId());

		final Path ballotCastingKeysDirPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR).resolve(precomputeContext.getElectionEventId())
				.resolve(Constants.CONFIG_DIR_NAME_OFFLINE).resolve(Constants.CONFIG_BALLOT_CASTING_KEYS_DIRECTORY)
				.resolve(precomputeContext.getVerificationCardSetId());

		final File ballotCastingKeyPairsFile = ballotCastingKeysDirPath.toFile();

		if (!ballotCastingKeyPairsFile.exists() && !ballotCastingKeyPairsFile.mkdirs()) {
			throw new IllegalStateException(String.format(
					"An error occurred while creating the directory for saving the ballot casting keys for electionEventId %s and verificationCardSetId %s",
					precomputeContext.getElectionEventId(), precomputeContext.getVerificationCardSetId()));
		}

		for (int i = 0; i < genVerDatOutput.size(); i++) {
			final String verificationCardId = genVerDatOutput.getVerificationCardIds().get(i);
			final String BCK = genVerDatOutput.getBallotCastingKeys().get(i);
			try {
				Files.write(ballotCastingKeysDirPath.resolve(verificationCardId + Constants.KEY), BCK.getBytes(StandardCharsets.UTF_8));
			} catch (final IOException e) {
				throw new IllegalStateException(String.format(
						"An error occurred while saving ballot casting key for electionEventId %s, verificationCardSetId %s and verificationCardId %s.",
						precomputeContext.getElectionEventId(), precomputeContext.getVerificationCardSetId(), verificationCardId), e);
			}
		}
	}

	private Ballot getBallot(final VerificationCardSet precomputeContext) {
		final String ballotId = ballotBoxRepository.getBallotId(precomputeContext.getBallotBoxId());
		return ballotService.getBallot(precomputeContext.getElectionEventId(), ballotId);
	}

	/**
	 * Gets a ballot box's encoded voting options (prime numbers) as {@link GqElement}s.
	 *
	 * @param precomputeContext the request context.
	 * @param group             the election event group.
	 * @return a stream of encrypted representations
	 */
	private List<GqElement> getEncodedVotingOptionsForBallotBox(final VerificationCardSet precomputeContext, final GqGroup group) {
		return getBallot(precomputeContext).getEncodedVotingOptions().stream().map(value -> GqElementFactory.fromValue(value, group))
				.collect(Collectors.toList());
	}

	/**
	 * Read the setup secret key from the file system and derive the setup public key from it. To reconstruct the secret key, the encryption
	 * parameters are first read from the file system.
	 *
	 * @return the setup public key.
	 */
	private ElGamalMultiRecipientPublicKey getSetupPublicKey(final VerificationCardSet precomputeContext) {
		// Load the election encryption parameters from file system to retrieve the gqGroup.
		final EncryptionParameters encryptionParameters;
		final Path electionEventPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR, precomputeContext.getElectionEventId());
		try {
			encryptionParameters = encryptionParametersLoader.load(electionEventPath);
		} catch (final CertificateException | CMSException | GeneralCryptoLibException | IOException e) {
			throw new IllegalStateException(String.format("Failed to load the encryption parameters located at: %s", electionEventPath), e);
		}
		final BigInteger p = new BigInteger(encryptionParameters.getP(), 10);
		final BigInteger q = new BigInteger(encryptionParameters.getQ(), 10);
		final BigInteger g = new BigInteger(encryptionParameters.getG(), 10);
		final GqGroup gqGroup = new GqGroup(p, q, g);

		try {
			// Read the setup secret key from file system.
			final ElGamalMultiRecipientPrivateKey setupSecretKey = objectMapper.reader().withAttribute("group", gqGroup).readValue(pathResolver
					.resolve(Constants.CONFIG_FILES_BASE_DIR, precomputeContext.getElectionEventId(), Constants.CONFIG_DIR_NAME_OFFLINE,
							Constants.SETUP_SECRET_KEY_FILE_NAME).toFile(), ElGamalMultiRecipientPrivateKey.class);

			// Create key pair from the setup secret key and retrieve corresponding setup public key.
			return ElGamalMultiRecipientKeyPair.from(setupSecretKey, gqGroup.getGenerator()).getPublicKey();
		} catch (final IOException e) {
			throw new UncheckedIOException("Failed to deserialize setup secret key.", e);
		}
	}

	/**
	 * Holds the output of the genVerData algorithm.
	 */
	@SuppressWarnings("java:S115")
	static class GenVerDatOutput {

		private static final int l_HB64 = 44;

		private final int size;
		private final GqGroup gqGroup;

		private final List<String> verificationCardIds;
		private final List<ElGamalMultiRecipientKeyPair> verificationCardKeyPairs;
		private final List<String> partialChoiceReturnCodesAllowList;
		private final List<String> ballotCastingKeys;
		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes;
		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys;

		GenVerDatOutput(final List<String> verificationCardIds, final List<ElGamalMultiRecipientKeyPair> verificationCardKeyPairs,
				final List<String> partialChoiceReturnCodesAllowList, final List<String> ballotCastingKeys,
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes,
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys) {

			checkNotNull(verificationCardIds);
			checkNotNull(verificationCardKeyPairs);
			checkNotNull(partialChoiceReturnCodesAllowList);
			checkNotNull(ballotCastingKeys);
			checkNotNull(encryptedHashedConfirmationKeys);
			final List<String> verificationCardIdsCopy = ImmutableList.copyOf(verificationCardIds);
			final List<ElGamalMultiRecipientKeyPair> verificationCardKeyPairsCopy = ImmutableList.copyOf(verificationCardKeyPairs);
			final List<String> partialChoiceReturnCodesAllowListCopy = ImmutableList.copyOf(partialChoiceReturnCodesAllowList);
			final List<String> ballotCastingKeysCopy = ImmutableList.copyOf(ballotCastingKeys);

			checkArgument(!verificationCardIdsCopy.isEmpty(), "The output must not be empty.");

			this.size = verificationCardIdsCopy.size();
			checkArgument(size() == verificationCardKeyPairsCopy.size() && this.size == ballotCastingKeysCopy.size()
							&& this.size == encryptedHashedPartialChoiceReturnCodes.size() && this.size == encryptedHashedConfirmationKeys.size(),
					"All vectors must have the same size.");

			final int n = encryptedHashedPartialChoiceReturnCodes.getElementSize();
			checkArgument(partialChoiceReturnCodesAllowListCopy.size() == n * this.size,
					String.format("There must be %d elements in the allow list.", n * this.size));

			partialChoiceReturnCodesAllowListCopy.forEach(element -> checkArgument(element.length() == l_HB64,
					String.format("Elements in allowList must be of length %s.", l_HB64)));

			final GqGroup group = verificationCardKeyPairsCopy.get(0).getGroup();
			checkArgument(group.equals(encryptedHashedPartialChoiceReturnCodes.get(0).getGroup()) && group
					.equals(encryptedHashedConfirmationKeys.get(0).getGroup()), "All vectors must belong to the same group.");

			if (new HashSet<>(verificationCardIdsCopy).size() != this.size) {
				throw new IllegalStateException("The verificationCardId is duplicated.");
			}

			this.gqGroup = group;
			this.verificationCardIds = verificationCardIdsCopy;
			this.verificationCardKeyPairs = verificationCardKeyPairsCopy;
			this.partialChoiceReturnCodesAllowList = partialChoiceReturnCodesAllowListCopy;
			this.ballotCastingKeys = ballotCastingKeysCopy;
			this.encryptedHashedPartialChoiceReturnCodes = encryptedHashedPartialChoiceReturnCodes;
			this.encryptedHashedConfirmationKeys = encryptedHashedConfirmationKeys;
		}

		public List<String> getVerificationCardIds() {
			return verificationCardIds;
		}

		public List<ElGamalMultiRecipientKeyPair> getVerificationCardKeyPairs() {
			return verificationCardKeyPairs;
		}

		public List<String> getPartialChoiceReturnCodesAllowList() {
			return partialChoiceReturnCodesAllowList;
		}

		public List<String> getBallotCastingKeys() {
			return ballotCastingKeys;
		}

		public List<ElGamalMultiRecipientCiphertext> getEncryptedHashedPartialChoiceReturnCodes() {
			return encryptedHashedPartialChoiceReturnCodes;
		}

		public List<ElGamalMultiRecipientCiphertext> getEncryptedHashedConfirmationKeys() {
			return encryptedHashedConfirmationKeys;
		}

		private int size() {
			return this.size;
		}

		private GqGroup getGroup() {
			return this.gqGroup;
		}

	}

}

