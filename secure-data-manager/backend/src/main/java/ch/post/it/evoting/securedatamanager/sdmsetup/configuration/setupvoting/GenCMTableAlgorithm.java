/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_CAST_RETURN_CODE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.KEY_DERIVATION_BYTES_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_CHOICE_RETURN_CODE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_VOTE_CAST_RETURN_CODE_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.primitives.Bytes;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.symmetric.Symmetric;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricCiphertext;
import ch.post.it.evoting.cryptoprimitives.utils.Conversions;
import ch.post.it.evoting.cryptoprimitives.utils.KeyDerivation;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.CombinedCorrectnessInformation;

/**
 * Implements the GenCMTable algorithm.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class GenCMTableAlgorithm {

	static final int ENCODED_CHOICE_RETURN_CODE_LENGTH = BASE64_ENCODED_HASH_OUTPUT_LENGTH;
	static final int ENCODED_CAST_RETURN_CODE_LENGTH = BASE64_ENCODED_CAST_RETURN_CODE_LENGTH;

	private final KeyDerivation keyDerivation;
	private final Hash hash;
	private final BallotConfigService ballotConfigService;
	private final Random random;
	private final ElGamal elGamal;
	private final Symmetric symmetric;
	private final Base64 base64;

	public GenCMTableAlgorithm(final KeyDerivation keyDerivation,
			final Hash hash,
			final BallotConfigService ballotConfigService,
			final Random random,
			final ElGamal elGamal,
			final Symmetric symmetric,
			final Base64 base64) {
		this.keyDerivation = keyDerivation;
		this.hash = hash;
		this.ballotConfigService = ballotConfigService;
		this.random = random;
		this.elGamal = elGamal;
		this.symmetric = symmetric;
		this.base64 = base64;
	}

	/**
	 * Generates the Return Codes Mapping table CMtable that allows the voting server to retrieve the short Choice Return Codes and the short Vote
	 * Cast Return Code.
	 *
	 * @param context the {@link GenCMTableContext} containing necessary ids, keys and group. Non-null.
	 * @param input   the {@link GenCMTableInput} containing all needed inputs. Non-null.
	 * @return the Return Codes Mapping table, the short Choice Return Codes and the short Vote Cast Return Codes encapsulated in the
	 * {@link GenCMTableOutput}.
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
		final int L_CC = SHORT_CHOICE_RETURN_CODE_LENGTH;
		final int L_VCC = SHORT_VOTE_CAST_RETURN_CODE_LENGTH;

		final List<String> vc = input.getVerificationCardIds();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pC = input.getEncryptedPreChoiceReturnCodes();
		final GroupVector<GqElement, GqGroup> pVCC = input.getPreVoteCastReturnCodes();

		final int N_E = input.getEncryptedPreChoiceReturnCodes().size();
		final int n = input.getEncryptedPreChoiceReturnCodes().get(0).size();
		final int omega = sk_setup.size();

		// Require n ≤ ω.
		checkArgument(n <= omega, "There cannot be more encrypted pre-Choice Return codes elements than secret key elements.");

		final CombinedCorrectnessInformation combinedCorrectnessInformation = getCombinedCorrectnessInformation(context.getElectionEventId(),
				context.getBallotId());

		// Operation.
		final Map<String, String> CMtable = new ConcurrentHashMap<>();

		record ReturnCodes(List<String> CC_id, String VCC) {
		}

		final List<ReturnCodes> returnCodes = IntStream.range(0, N_E).parallel()
				.mapToObj(id -> {
					final List<String> CC_id = random.genUniqueDecimalStrings(L_CC, n);
					final ElGamalMultiRecipientMessage pC_id = elGamal.getMessage(c_pC.get(id), sk_setup);

					final String vc_id = vc.get(id);

					for (int k = 0; k < n; k++) {
						final GqElement pC_id_k = pC_id.get(k);
						final byte[] lCC_id_k = hash.recursiveHash(pC_id_k, HashableString.from(vc_id), HashableString.from(ee),
								HashableString.from(combinedCorrectnessInformation.getCorrectnessIdForVotingOptionIndex(k)));

						final byte[] skcc_id_k = keyDerivation.KDF(lCC_id_k, List.of(), KEY_DERIVATION_BYTES_LENGTH);

						final SymmetricCiphertext ctCC_id_k = symmetric.genCiphertextSymmetric(skcc_id_k, Conversions.stringToByteArray(CC_id.get(k)),
								Collections.emptyList());

						final String lCC_id_k_HB64 = base64.base64Encode(hash.recursiveHash(HashableByteArray.from(lCC_id_k)));
						final String ctCC_id_k_B64 = base64.base64Encode(Bytes.concat(ctCC_id_k.getCiphertext(), ctCC_id_k.getNonce()));
						CMtable.put(lCC_id_k_HB64, ctCC_id_k_B64);
					}

					final GqElement pVCC_id = pVCC.get(id);

					final byte[] lVCC_id = hash.recursiveHash(pVCC_id, HashableString.from(vc_id), HashableString.from(ee));

					final String VCC_id = random.genUniqueDecimalStrings(L_VCC, 1).get(0);

					final byte[] skvcc_id = keyDerivation.KDF(lVCC_id, List.of(), KEY_DERIVATION_BYTES_LENGTH);

					final SymmetricCiphertext ctVCC_id = symmetric.genCiphertextSymmetric(skvcc_id, Conversions.stringToByteArray(VCC_id),
							Collections.emptyList());

					final String lVCC_id_HB64 = base64.base64Encode(hash.recursiveHash(HashableByteArray.from(lVCC_id)));
					final String ctVCC_id_B64 = base64.base64Encode(Bytes.concat(ctVCC_id.getCiphertext(), ctVCC_id.getNonce()));
					CMtable.put(lVCC_id_HB64, ctVCC_id_B64);

					return new ReturnCodes(CC_id, VCC_id);
				})
				.toList();

		final List<List<String>> CC = returnCodes.stream().map(ReturnCodes::CC_id).toList();
		final List<String> VCC = returnCodes.stream().map(ReturnCodes::VCC).toList();

		// Order(CMtable, 1). The TreeMap reorders the entries by their key to ensure that the original order of insertion is completely lost.
		final SortedMap<String, String> ordered_CMtable = new TreeMap<>(CMtable);

		return new GenCMTableOutput.Builder()
				.setReturnCodesMappingTable(ordered_CMtable)
				.setShortChoiceReturnCodes(CC)
				.setShortVoteCastReturnCodes(VCC)
				.build();
	}

	private CombinedCorrectnessInformation getCombinedCorrectnessInformation(final String electionEventId, final String ballotId) {
		final Ballot ballot = ballotConfigService.getBallot(electionEventId, ballotId);
		return new CombinedCorrectnessInformation(ballot);
	}

}
