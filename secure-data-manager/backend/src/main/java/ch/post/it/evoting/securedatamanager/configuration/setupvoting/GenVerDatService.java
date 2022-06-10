/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.stringToInteger;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegerOperationsService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.domain.configuration.PrimesMappingTable;
import ch.post.it.evoting.domain.configuration.PrimesMappingTableEntry;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.commons.VerificationCardSet;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;
import ch.post.it.evoting.securedatamanager.services.application.service.BaseVotingCardSetService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;

/**
 * Implements the GenVerDat algorithm described in the cryptographic protocol.
 */
@Service
public class GenVerDatService extends BaseVotingCardSetService {

	private final HashService hashService;
	private final BallotService ballotService;
	private final Random random;
	private final BallotBoxRepository ballotBoxRepository;

	public GenVerDatService(
			@Qualifier("cryptoPrimitivesHashService")
			final HashService hashService,
			final BallotService ballotService,
			final Random random,
			final BallotBoxRepository ballotBoxRepository) {
		this.hashService = hashService;
		this.ballotService = ballotService;
		this.random = random;
		this.ballotBoxRepository = ballotBoxRepository;
	}

	/**
	 * Initialize the control components' computation of the return codes.
	 *
	 * @param eligibleVoters       N<sub>E</sub>, the number of eligible voters. Must be strictly greater than 0.
	 * @param encodedVotingOptions p&#771;, the encoded voting options as prime numbers. Must be non-null.
	 * @param actualVotingOptions  v&#771;, the actual voting options. Must be non-null.
	 * @param verificationCardSet  the corresponding verification card set. Must be non-null.
	 * @param setupPublicKey       pk<sub>setup</sub>, the setup public key. Must be non-null.
	 * @return the generated verification data as a {@link GenVerDatOutput}.
	 * @throws NullPointerException     if any non-nullable input is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>{@code encodedVotingOptions} or {@code actualVotingOptions} contains any null element.</li>
	 *                                      <li>{@code encodedVotingOptions} and {@code actualVotingOptions} do not have the same size.</li>
	 *                                      <li>{@code encodedVotingOptions} contains any non-prime element.</li>
	 *                                      <li>{@code encodedVotingOptions} contains the group generator as element.</li>
	 *                                      <li>{@code eligibleVoters} is not strictly greater than 0.</li>
	 *                                      <li>The number of voting options is greater than the secret key length.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public GenVerDatOutput genVerDat(final int eligibleVoters, final GroupVector<GqElement, GqGroup> encodedVotingOptions,
			final List<String> actualVotingOptions, final VerificationCardSet verificationCardSet,
			final ElGamalMultiRecipientPublicKey setupPublicKey) {

		final int N_E = eligibleVoters;
		checkNotNull(encodedVotingOptions);
		checkNotNull(actualVotingOptions);
		checkArgument(encodedVotingOptions.stream().allMatch(Objects::nonNull), "The encoded voting options must contains only non-null elements.");
		checkArgument(actualVotingOptions.stream().allMatch(Objects::nonNull), "The actual voting options must contains only non-null elements.");
		final List<GqElement> p_tilde = List.copyOf(encodedVotingOptions);
		final List<String> v_tilde = List.copyOf(actualVotingOptions);
		final ElGamalMultiRecipientPublicKey pk_setup = checkNotNull(setupPublicKey);
		final GqGroup gqGroup = setupPublicKey.getGroup();
		final String ee = checkNotNull(verificationCardSet).electionEventId();
		final int l_ID = Constants.BASE16_ID_LENGTH;
		final int l_SVK = 24;
		final int n = p_tilde.size();
		final int omega = pk_setup.size();

		checkArgument(eligibleVoters > 0, "The number of eligible voters must be strictly greater than 0.");

		checkArgument(n == v_tilde.size(),
				"The encoded voting options and the actual voting options must have the same size [p_tilde_size: %s, v_tilde_size: %s]", n,
				v_tilde.size());

		checkArgument(p_tilde.stream().map(GqElement::getValue).allMatch(BigIntegerOperationsService::isSmallPrime),
				"The encoded voting options must contain only prime elements.");

		checkArgument(!p_tilde.contains(gqGroup.getGenerator()), "The encoded voting options must not contain the group generator.");

		// Require.
		checkArgument(n <= omega, "The number of voting options must be smaller than or equal to the setup secret key length.");

		final ZqGroup zqGroup = ZqGroup.sameOrderAs(gqGroup);
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(getBallot(verificationCardSet));

		// Output variables.
		final List<String> vc = new ArrayList<>();
		final List<String> SVK = new ArrayList<>();
		final List<ElGamalMultiRecipientKeyPair> verificationCardKeyPairs = new ArrayList<>();
		final List<String> BCK = new ArrayList<>();
		final List<ElGamalMultiRecipientCiphertext> c_pCC = new ArrayList<>();
		final List<ElGamalMultiRecipientCiphertext> c_ck = new ArrayList<>();

		// Algorithm.
		List<String> L_pCC = new ArrayList<>();
		for (int i = 0; i < N_E; i++) {
			final String vc_id = random.genRandomBase16String(l_ID).toLowerCase();
			final ElGamalMultiRecipientKeyPair verificationCardKeyPair = ElGamalMultiRecipientKeyPair.genKeyPair(gqGroup, 1, random);
			final String SVK_id = random.genRandomBase32String(l_SVK).toLowerCase();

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
			final ZqElement hpCC_id_exponent = ZqElement.create(random.genRandomInteger(gqGroup.getQ()), zqGroup);
			final ElGamalMultiRecipientCiphertext c_pCC_id = ElGamalMultiRecipientCiphertext.getCiphertext(hpCC_id, hpCC_id_exponent, pk_setup);

			// Generate BCK_id.
			final int l_BCK = 9;
			String BCK_id;

			do {
				BCK_id = random.genUniqueDecimalStrings(l_BCK, 1).get(0);
			} while (stringToInteger(BCK_id).equals(BigInteger.ZERO));

			// Compute c_ck_id.
			final GqElement hBCK_id = hashService.hashAndSquare(stringToInteger(BCK_id), gqGroup);
			final GqElement CK_id = hBCK_id.exponentiate(k_id);

			final ElGamalMultiRecipientMessage hCK_id = new ElGamalMultiRecipientMessage(
					Collections.singletonList(hashService.hashAndSquare(CK_id.getValue(), gqGroup)));

			final ZqElement hCKExponent = ZqElement.create(random.genRandomInteger(gqGroup.getQ()), zqGroup);
			final ElGamalMultiRecipientCiphertext c_ck_id = ElGamalMultiRecipientCiphertext.getCiphertext(hCK_id, hCKExponent, pk_setup);

			// Outputs.
			vc.add(vc_id);
			SVK.add(SVK_id);
			verificationCardKeyPairs.add(verificationCardKeyPair);
			BCK.add(BCK_id);
			c_pCC.add(c_pCC_id);
			c_ck.add(c_ck_id);
		}
		L_pCC = order(L_pCC);
		final List<PrimesMappingTableEntry> primesMappingTableEntries = IntStream.rangeClosed(0, n - 1)
				.mapToObj(i -> new PrimesMappingTableEntry(v_tilde.get(i), p_tilde.get(i)))
				.toList();

		return new GenVerDatOutput.Builder()
				.setVerificationCardIds(vc)
				.setStartVotingKeys(SVK)
				.setVerificationCardKeyPairs(verificationCardKeyPairs)
				.setPartialChoiceReturnCodesAllowList(L_pCC)
				.setBallotCastingKeys(BCK)
				.setEncryptedHashedPartialChoiceReturnCodes(GroupVector.from(c_pCC))
				.setEncryptedHashedConfirmationKeys(GroupVector.from(c_ck))
				.setPTable(PrimesMappingTable.from(primesMappingTableEntries))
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

	private Ballot getBallot(final VerificationCardSet precomputeContext) {
		final String ballotId = ballotBoxRepository.getBallotId(precomputeContext.ballotBoxId());
		return ballotService.getBallot(precomputeContext.electionEventId(), ballotId);
	}

}

