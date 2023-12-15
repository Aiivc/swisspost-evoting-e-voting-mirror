/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.stringToInteger;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BCK_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SVK_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.StartVotingKeyAlphabet;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;

/**
 * Implements the GenVerDat algorithm described in the cryptographic protocol.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class GenVerDatAlgorithm {

	private final ElGamal elGamal;
	private final Hash hash;
	private final Random random;
	private final Base64 base64;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	public GenVerDatAlgorithm(
			final ElGamal elGamal,
			final Hash hash,
			final Random random,
			final Base64 base64,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.elGamal = elGamal;
		this.hash = hash;
		this.random = random;
		this.base64 = base64;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
	}

	/**
	 * Initialize the control components' computation of the return codes.
	 *
	 * @param electionEventId    ee, the election event id. Must be non-null and a valid UUID.
	 * @param setupPublicKey     pk<sub>setup</sub>, the setup public key. Must be non-null.
	 * @param eligibleVoters     N<sub>E</sub>, the number of eligible voters. Must be strictly greater than 0.
	 * @param primesMappingTable pTable, the primes mapping table. Must be non-null.
	 * @return the generated verification data as a {@link GenVerDatOutput}.
	 * @throws NullPointerException     if any non-nullable input is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>{@code eligibleVoters} is not strictly greater than 0.</li>
	 *                                      <li>The number of voting options is greater than the secret key length.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public GenVerDatOutput genVerDat(final String electionEventId, final ElGamalMultiRecipientPublicKey setupPublicKey, final int eligibleVoters,
			final PrimesMappingTable primesMappingTable) {
		checkNotNull(setupPublicKey);
		checkNotNull(primesMappingTable);
		checkArgument(eligibleVoters > 0, "The number of eligible voters must be strictly greater than 0.");

		checkArgument(setupPublicKey.getGroup().equals(primesMappingTable.getEncryptionGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = setupPublicKey.getGroup();
		final String ee = validateUUID(electionEventId);
		final ElGamalMultiRecipientPublicKey pk_setup = setupPublicKey;
		final int l_BCK = BCK_LENGTH;
		final int l_ID = ID_LENGTH;
		final int l_SVK = SVK_LENGTH;
		final Alphabet A_base16 = Base16Alphabet.getInstance();
		final Alphabet A_SVK = StartVotingKeyAlphabet.getInstance();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(p_q_g);

		// Input.
		final int N_E = eligibleVoters;
		final PrimesMappingTable pTable = primesMappingTable;

		// Require.
		final int n = pTable.size();
		final int n_max = pk_setup.size();
		checkArgument(n <= n_max, "The number of voting options must be smaller than or equal to the setup public key length. [n: %s, n_max: %s]", n,
				n_max);

		// Output variables.
		record VerificationData(String vc_id,
								String SVK_id,
								ElGamalMultiRecipientKeyPair keyPair_id,
								List<String> L_pCC_id,
								String BCK_id,
								ElGamalMultiRecipientCiphertext c_pCC_id,
								ElGamalMultiRecipientCiphertext c_ck_id) {
		}

		// Algorithm.
		final GroupVector<PrimeGqElement, GqGroup> p_tilde = primesMappingTableAlgorithms.getEncodedVotingOptions(primesMappingTable, List.of());
		final List<String> tau = primesMappingTableAlgorithms.getCorrectnessInformation(primesMappingTable, List.of());

		final List<VerificationData> verificationData = IntStream.range(0, N_E).parallel()
				.mapToObj(id -> {
					final String vc_id = random.genRandomString(l_ID, A_base16);
					final String SVK_id = random.genRandomString(l_SVK, A_SVK);
					final ElGamalMultiRecipientKeyPair K_id_k_id = ElGamalMultiRecipientKeyPair.genKeyPair(p_q_g, 1, random);

					// Compute hpCC_id.
					final List<GqElement> hpCC_id_elements = new ArrayList<>();
					final ZqElement k_id = K_id_k_id.getPrivateKey().get(0);
					final List<String> L_pCC_id = new ArrayList<>();
					for (int k = 0; k < n; k++) {
						final PrimeGqElement p_k_tilde = p_tilde.get(k);
						final GqElement pCC_id_k = p_k_tilde.exponentiate(k_id);
						final GqElement hpCC_id_k = hash.hashAndSquare(pCC_id_k.getValue(), p_q_g);
						final String ci = tau.get(k);
						final byte[] lpCC_id_k = hash.recursiveHash(hpCC_id_k, HashableString.from(vc_id), HashableString.from(ee),
								HashableString.from(ci));
						L_pCC_id.add(base64.base64Encode(lpCC_id_k));

						hpCC_id_elements.add(hpCC_id_k);
					}
					final ElGamalMultiRecipientMessage hpCC_id = new ElGamalMultiRecipientMessage(GroupVector.from(hpCC_id_elements));

					// Compute c_pCC_id.
					final ZqElement hpCC_id_exponent = ZqElement.create(random.genRandomInteger(p_q_g.getQ()), zqGroup);
					final ElGamalMultiRecipientCiphertext c_pCC_id = elGamal.getCiphertext(hpCC_id, hpCC_id_exponent, pk_setup);

					// Generate BCK_id.
					String BCK_id;

					do {
						BCK_id = random.genUniqueDecimalStrings(l_BCK, 1).get(0);
					} while (stringToInteger(BCK_id).equals(BigInteger.ZERO));

					// Compute c_ck_id.
					final GqElement hBCK_id = hash.hashAndSquare(stringToInteger(BCK_id), p_q_g);
					final GqElement CK_id = hBCK_id.exponentiate(k_id);

					final ElGamalMultiRecipientMessage hCK_id = new ElGamalMultiRecipientMessage(
							GroupVector.of(hash.hashAndSquare(CK_id.getValue(), p_q_g)));

					final ZqElement hCKExponent = ZqElement.create(random.genRandomInteger(p_q_g.getQ()), zqGroup);
					final ElGamalMultiRecipientCiphertext c_ck_id = elGamal.getCiphertext(hCK_id, hCKExponent, pk_setup);

					return new VerificationData(vc_id, SVK_id, K_id_k_id, L_pCC_id, BCK_id, c_pCC_id, c_ck_id);
				})
				.toList();

		List<String> L_pCC = verificationData.stream().flatMap(v -> v.L_pCC_id.stream()).toList();
		L_pCC = order(new ArrayList<>(L_pCC));

		// Outputs.
		final List<String> vc = verificationData.stream().map(VerificationData::vc_id).toList();
		final List<String> SVK = verificationData.stream().map(VerificationData::SVK_id).toList();
		final List<String> BCK = verificationData.stream().map(VerificationData::BCK_id).toList();
		final List<ElGamalMultiRecipientCiphertext> c_pCC = verificationData.stream().map(VerificationData::c_pCC_id)
				.toList();
		final List<ElGamalMultiRecipientCiphertext> c_ck = verificationData.stream().map(VerificationData::c_ck_id)
				.toList();

		// The object regroups the public and secret keys of the verification card key pair
		final List<ElGamalMultiRecipientKeyPair> verificationCardKeyPairs = verificationData.stream().map(VerificationData::keyPair_id).toList();

		return new GenVerDatOutput.Builder()
				.setVerificationCardIds(vc)
				.setStartVotingKeys(SVK)
				.setVerificationCardKeyPairs(verificationCardKeyPairs)
				.setPartialChoiceReturnCodesAllowList(L_pCC)
				.setBallotCastingKeys(BCK)
				.setEncryptedHashedPartialChoiceReturnCodes(GroupVector.from(c_pCC))
				.setEncryptedHashedConfirmationKeys(GroupVector.from(c_ck))
				.build();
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

}

