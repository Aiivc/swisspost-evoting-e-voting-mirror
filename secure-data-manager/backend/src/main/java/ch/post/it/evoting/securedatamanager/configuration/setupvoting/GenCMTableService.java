/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.stringToByteArray;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.primitives.Bytes;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricCiphertext;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricService;
import ch.post.it.evoting.cryptoprimitives.utils.KDFService;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;

/**
 * Implements the GenCMTable algorithm.
 */
@Service
public class GenCMTableService {

	static final int OMEGA = MAXIMUM_NUMBER_OF_VOTING_OPTIONS;
	static final int CHOICE_RETURN_CODES_LENGTH = 4;
	static final int VOTE_CAST_RETURN_CODE_LENGTH = 8;
	static final int BASE64_ENCODE_HASH_OUTPUT_LENGTH = 44;

	private static final int KEY_DERIVATION_BYTE_LENGTH = 32;

	private final KDFService kdfService;
	private final HashService hashService;
	private final BallotService ballotService;
	private final RandomService randomService;
	private final ElGamalService elGamalService;
	private final SymmetricService symmetricService;

	public GenCMTableService(final KDFService kdfService,
			@Qualifier("cryptoPrimitivesHashService")
			final HashService hashService,
			final BallotService ballotService,
			final RandomService randomService,
			final ElGamalService elGamalService,
			final SymmetricService symmetricService) {
		this.kdfService = kdfService;
		this.hashService = hashService;
		this.ballotService = ballotService;
		this.randomService = randomService;
		this.elGamalService = elGamalService;
		this.symmetricService = symmetricService;
	}

	/**
	 * Generates the Return Codes Mapping table CMtable that allows the voting server to retrieve the short Choice Return Codes and the short Vote
	 * Cast Return Code.
	 *
	 * @param context the {@link GenCMTableContext} containing necessary ids, keys and group. Non-null.
	 * @param input   the {@link GenCMTableInput} containing all needed inputs. Non-null.
	 * @return the Return Codes Mapping table, the short Choice Return Codes and the short Vote Cast Return Codes encapsulated in the {@link
	 * GenCMTableOutput}.
	 * @throws NullPointerException     if context or input parameters are null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The context and input do not have the same group.</li>
	 *                                      <li>There are less secret key elements than pre-Choice Return codes elements.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public GenCMTableOutput genCMTable(final GenCMTableContext context, final GenCMTableInput input) {

		checkNotNull(context);
		checkNotNull(input);

		// Cross group check.
		checkArgument(context.getEncryptionGroup().equals(input.getGroup()), "The context and input must have the same group.");

		// Variables.
		final String ee = context.getElectionEventId();
		final ElGamalMultiRecipientPrivateKey sk_setup = context.getSetupSecretKey();
		final int L_CC = CHOICE_RETURN_CODES_LENGTH;
		final int L_VCC = VOTE_CAST_RETURN_CODE_LENGTH;

		final List<String> vc = input.getVerificationCardIds();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pC = input.getEncryptedPreChoiceReturnCodes();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pVCC = input.getEncryptedPreVoteCastReturnCodes();

		final int N_E = input.getEncryptedPreChoiceReturnCodes().size();
		final int n = input.getEncryptedPreChoiceReturnCodes().get(0).size();
		final List<List<String>> CC = new ArrayList<>();
		final List<String> VCC = new ArrayList<>();
		final int omega = sk_setup.size();

		// Require n ≤ ω.
		checkArgument(n <= omega, "There cannot be more encrypted pre-Choice Return codes elements than secret key elements.");

		final CombinedCorrectnessInformation combinedCorrectnessInformation = getCombinedCorrectnessInformation(context.electionEventId,
				context.ballotId);

		// Operation.
		final Map<String, String> CMtable = new HashMap<>();

		for (int id = 0; id < N_E; id++) {

			final List<String> CC_id = randomService.genUniqueDecimalStrings(L_CC, n);
			final ElGamalMultiRecipientMessage pC_id = elGamalService.getMessage(c_pC.get(id), sk_setup);

			final String vc_id = vc.get(id);

			for (int k = 0; k < n; k++) {
				final GqElement pC_id_k = pC_id.get(k);
				final byte[] lCC_id_k = hashService.recursiveHash(pC_id_k, HashableString.from(vc_id), HashableString.from(ee),
						HashableString.from(combinedCorrectnessInformation.getCorrectnessIdForVotingOptionIndex(k)));

				final byte[] skcc_id_k = kdfService.KDF(lCC_id_k, ImmutableList.of(), KEY_DERIVATION_BYTE_LENGTH);

				final SymmetricCiphertext ctCC_id_k = symmetricService.genCiphertextSymmetric(skcc_id_k, stringToByteArray(CC_id.get(k)),
						Collections.emptyList());

				final String lCC_id_k_HB64 = Base64.getEncoder().encodeToString(hashService.recursiveHash(HashableByteArray.from(lCC_id_k)));
				final String ctCC_id_k_B64 = Base64.getEncoder().encodeToString(Bytes.concat(ctCC_id_k.getCiphertext(), ctCC_id_k.getNonce()));
				CMtable.put(lCC_id_k_HB64, ctCC_id_k_B64);
			}

			final ElGamalMultiRecipientMessage pVCC_id = elGamalService.getMessage(c_pVCC.get(id), sk_setup);

			final byte[] lVCC_id = hashService.recursiveHash(pVCC_id, HashableString.from(vc_id), HashableString.from(ee));

			final String VCC_id = randomService.genUniqueDecimalStrings(L_VCC, 1).get(0);

			final byte[] skvcc_id = kdfService.KDF(lVCC_id, ImmutableList.of(), KEY_DERIVATION_BYTE_LENGTH);

			final SymmetricCiphertext ctVCC_id = symmetricService.genCiphertextSymmetric(skvcc_id, stringToByteArray(VCC_id),
					Collections.emptyList());

			final String lVCC_id_HB64 = Base64.getEncoder().encodeToString(hashService.recursiveHash(HashableByteArray.from(lVCC_id)));
			final String ctVCC_id_B64 = Base64.getEncoder().encodeToString(Bytes.concat(ctVCC_id.getCiphertext(), ctVCC_id.getNonce()));
			CMtable.put(lVCC_id_HB64, ctVCC_id_B64);

			CC.add(CC_id);
			VCC.add(VCC_id);
		}

		// Order(CMtable, 1). The TreeMap reorders the entries by their key to ensure that the original order of insertion is completely lost.
		final Map<String, String> ordered_CMtable = new TreeMap<>(CMtable);

		return new GenCMTableOutput(ordered_CMtable, CC, VCC);
	}

	private CombinedCorrectnessInformation getCombinedCorrectnessInformation(final String electionEventId, final String ballotId) {
		final Ballot ballot = ballotService.getBallot(electionEventId, ballotId);
		return new CombinedCorrectnessInformation(ballot);
	}

	/**
	 * Regroups the context values needed by the GenCMTable algorithm.
	 */
	public static class GenCMTableContext {
		private final GqGroup encryptionGroup;
		private final String electionEventId;
		private final String ballotId;
		private final String verificationCardSetId;
		private final ElGamalMultiRecipientPrivateKey setupSecretKey;

		/**
		 * @throws NullPointerException      if any of the fields is null.
		 * @throws IllegalArgumentException  if
		 *                                   <ul>
		 *                                       <li>The {@code encryptionGroup} and {@code setupSecretKey} do not have the same group order.</li>
		 *                                       <li>The {@code setupSecretKey} does not have omega elements.</li>
		 *                                   </ul>
		 * @throws FailedValidationException if the {@code electionEventId}, {@code ballotId} and {@code votingCardSetId} do not comply with the UUID
		 *                                   format.
		 */
		public GenCMTableContext(final GqGroup encryptionGroup, final String electionEventId, final String ballotId,
				final String verificationCardSetId,
				final ElGamalMultiRecipientPrivateKey setupSecretKey) {
			checkNotNull(encryptionGroup);
			validateUUID(electionEventId);
			validateUUID(ballotId);
			validateUUID(verificationCardSetId);
			checkNotNull(setupSecretKey);

			checkArgument(encryptionGroup.hasSameOrderAs(setupSecretKey.getGroup()),
					"The secret key must have the same group order than the encryption group.");

			checkArgument(setupSecretKey.size() == OMEGA, "The secret key must have omega elements.");

			this.encryptionGroup = encryptionGroup;
			this.electionEventId = electionEventId;
			this.ballotId = ballotId;
			this.verificationCardSetId = verificationCardSetId;
			this.setupSecretKey = setupSecretKey;
		}

		public GqGroup getEncryptionGroup() {
			return encryptionGroup;
		}

		public String getElectionEventId() {
			return electionEventId;
		}

		public String getBallotId() {
			return ballotId;
		}

		public String getVerificationCardSetId() {
			return verificationCardSetId;
		}

		public ElGamalMultiRecipientPrivateKey getSetupSecretKey() {
			return setupSecretKey;
		}
	}

	/**
	 * Regroups the inputs of the GenCMTable algorithm.
	 */
	public static class GenCMTableInput {
		private final ImmutableList<String> verificationCardIds;
		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes;
		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreVoteCastReturnCodes;

		/**
		 * @throws NullPointerException      if any of the fields is null or {@code verificationCardIds} contains any null value.
		 * @throws IllegalArgumentException  if
		 *                                   <ul>
		 *                                       <li>Any of the {@code verificationCardIds}, {@code encryptedPreChoiceReturnCodes} and {@code encryptedPreVoteCastReturnCodes} is empty.</li>
		 *                                       <li>The sizes of {@code verificationCardIds}, {@code encryptedPreChoiceReturnCodes} and {@code encryptedPreVoteCastReturnCodes} are not equal.</li>
		 *                                       <li>The GqGroup of {@code encryptedPreChoiceReturnCodes} and {@code encryptedPreVoteCastReturnCodes} are not equal.</li>
		 *                                   </ul>
		 * @throws FailedValidationException if the {@code verificationCardIds} values do not comply with the UUID format.
		 */
		public GenCMTableInput(final List<String> verificationCardIds,
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes,
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreVoteCastReturnCodes) {

			checkNotNull(verificationCardIds);
			checkNotNull(encryptedPreChoiceReturnCodes);
			checkNotNull(encryptedPreVoteCastReturnCodes);

			final ImmutableList<String> verificationCardIdsCopy = ImmutableList.copyOf(verificationCardIds);
			verificationCardIdsCopy.forEach(UUIDValidations::validateUUID);

			// Input size checks.
			final List<Integer> inputsSize = Arrays.asList(verificationCardIdsCopy.size(), encryptedPreChoiceReturnCodes.size(),
					encryptedPreVoteCastReturnCodes.size());
			checkArgument(inputsSize.stream().allMatch(size -> size > 0), "All inputs must not be empty.");
			checkArgument(allEqual(inputsSize.stream(), Function.identity()), "All inputs sizes must be the same.");

			// Cross group checks.
			checkArgument(encryptedPreChoiceReturnCodes.getGroup().equals(encryptedPreVoteCastReturnCodes.getGroup()),
					"All inputs must have the same Gq group.");

			// Ensure that all verificationCardIds are unique
			checkArgument(verificationCardIds.stream().distinct().count() == verificationCardIds.size(),
					"All verificationCardIds must be unique.");

			this.verificationCardIds = verificationCardIdsCopy;
			this.encryptedPreChoiceReturnCodes = encryptedPreChoiceReturnCodes;
			this.encryptedPreVoteCastReturnCodes = encryptedPreVoteCastReturnCodes;
		}

		public List<String> getVerificationCardIds() {
			return verificationCardIds;
		}

		public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedPreChoiceReturnCodes() {
			return encryptedPreChoiceReturnCodes;
		}

		public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedPreVoteCastReturnCodes() {
			return encryptedPreVoteCastReturnCodes;
		}

		public GqGroup getGroup() {
			return this.encryptedPreChoiceReturnCodes.getGroup();
		}
	}

	/**
	 * Regroups the outputs needed by the GenCMTable algorithm.
	 */
	@SuppressWarnings("java:S115")
	public static class GenCMTableOutput {
		private static final int l_HB64 = BASE64_ENCODE_HASH_OUTPUT_LENGTH;

		private final ImmutableMap<String, String> returnCodesMappingTable;
		private final ImmutableList<ImmutableList<String>> shortChoiceReturnCodes;
		private final ImmutableList<String> shortVoteCastReturnCodes;

		/**
		 * @throws NullPointerException     if any of the fields is null.
		 * @throws IllegalArgumentException if
		 *                                  <ul>
		 *                                      <li>The size of {@code returnCodesMappingTable} is zero.</li>
		 *                                      <li>The size of {@code shortChoiceReturnCodes} is zero.</li>
		 *                                      <li>The size of any {@code shortChoiceReturnCodes} element is zero.</li>
		 *                                      <li>The size of {@code shortVoteCastReturnCodesCopy} is zero.</li>
		 *                                      <li>The Return Codes Mapping table key length is not {@value l_HB64}.</li>
		 *                                      <li>The short Choice Return Codes elements length is not {@value CHOICE_RETURN_CODES_LENGTH}.</li>
		 *                                      <li>The short Vote Cast Return elements length is not {@value VOTE_CAST_RETURN_CODE_LENGTH}.</li>
		 *                                      <li>The number of elements of {@code shortChoiceReturnCodes} and {@code shortVoteCastReturnCodes} are not equal.</li>
		 *                                      <li>The {@code returnCodesMappingTable} size is not equal to N_E * (n + 1).</li>
		 *                                  </ul>
		 */
		public GenCMTableOutput(final Map<String, String> returnCodesMappingTable, final List<List<String>> shortChoiceReturnCodes,
				final List<String> shortVoteCastReturnCodes) {

			checkNotNull(returnCodesMappingTable);
			checkNotNull(shortChoiceReturnCodes);
			checkNotNull(shortVoteCastReturnCodes);

			final ImmutableMap<String, String> returnCodesMappingTableCopy = ImmutableMap.copyOf(returnCodesMappingTable);
			final ImmutableList<ImmutableList<String>> shortChoiceReturnCodesCopy = shortChoiceReturnCodes.stream()
					.map(ImmutableList::copyOf)
					.collect(ImmutableList.toImmutableList());
			final ImmutableList<String> shortVoteCastReturnCodesCopy = ImmutableList.copyOf(shortVoteCastReturnCodes);

			// Not empty lists check
			checkArgument(returnCodesMappingTable.size() > 0, "Return Codes Mapping table must not be empty.");
			checkArgument(!shortChoiceReturnCodesCopy.isEmpty(), "Short Choice Return Codes must not be empty.");
			checkArgument(shortChoiceReturnCodesCopy.stream().map(List::size).allMatch(size -> size > 0),
					"Short Choice Return Codes must not contain empty lists.");
			checkArgument(!shortVoteCastReturnCodesCopy.isEmpty(), "Vote Cast Return Codes must not be empty.");

			// Values length check
			checkArgument(returnCodesMappingTableCopy.keySet().stream().allMatch(key -> key.length() == l_HB64),
					String.format("Return Codes Mapping table keys must have a length of %s.", l_HB64));
			checkArgument(
					shortChoiceReturnCodesCopy.stream().flatMap(Collection::stream).allMatch(cc -> cc.length() == CHOICE_RETURN_CODES_LENGTH),
					String.format("Short Choice Return Codes values must have a length of %s.", CHOICE_RETURN_CODES_LENGTH));
			checkArgument(shortVoteCastReturnCodesCopy.stream().allMatch(vcc -> vcc.length() == VOTE_CAST_RETURN_CODE_LENGTH),
					String.format("Short Vote Cast Return Codes values must have a length of %s.", VOTE_CAST_RETURN_CODE_LENGTH));

			// Elements size checks.
			checkArgument(shortChoiceReturnCodesCopy.size() == shortVoteCastReturnCodesCopy.size(),
					"Short Choice Return Codes and short Vote Cast Return Codes must have the same number of elements.");

			// Expected CMtable size : N_E * (n + 1)
			final int expectedReturnCodesMappingTableSize = shortChoiceReturnCodesCopy.size() * (shortChoiceReturnCodesCopy.get(0).size() + 1);
			checkArgument(returnCodesMappingTable.size() == expectedReturnCodesMappingTableSize,
					String.format("Return Codes Mapping table must have a size of %s.", expectedReturnCodesMappingTableSize));

			this.returnCodesMappingTable = returnCodesMappingTableCopy;
			this.shortChoiceReturnCodes = shortChoiceReturnCodesCopy;
			this.shortVoteCastReturnCodes = shortVoteCastReturnCodesCopy;
		}

		public Map<String, String> getReturnCodesMappingTable() {
			return returnCodesMappingTable;
		}

		public List<List<String>> getShortChoiceReturnCodes() {
			return new ArrayList<>(shortChoiceReturnCodes);
		}

		public List<String> getShortVoteCastReturnCodes() {
			return shortVoteCastReturnCodes;
		}
	}
}
