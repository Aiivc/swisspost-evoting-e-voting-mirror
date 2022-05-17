/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.votingserver.voteverification.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.byteArrayToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.inject.Inject;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricService;
import ch.post.it.evoting.cryptoprimitives.utils.KDFService;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;

/**
 * Implements the ExtractVCC algorithm.
 */
public class ExtractVCCService {

	public static final int NUMBER_OF_CONTROL_COMPONENTS = 4;
	private static final int KEY_DERIVATION_BYTES_LENGTH = 32;

	private final HashService hashService;
	private final SymmetricService symmetricService;

	@Inject
	public ExtractVCCService(final HashService hashService, final SymmetricService symmetricService) {
		this.hashService = hashService;
		this.symmetricService = symmetricService;
	}

	/**
	 * Extracts the short Vote Cast Return Code VCC<sub>id</sub> from the Return Codes Mapping table CMtable. Moreover, stores the tuple
	 * (vc<sub>id</sub>, E1<sub>id</sub>) in the list of confirmed votes L<sub>confirmedVotes</sub>.
	 *
	 * @param context the {@link ExtractVCCContext} containing necessary group and ids. Must be non-null.
	 * @param input   the {@link ExtractVCCInput} containing all needed inputs. Must be non-null.
	 * @return the short Vote Cast Return Code VCC<sub>id</sub>.
	 * @throws NullPointerException      if any of the fields is null.
	 * @throws IllegalArgumentException  if the context and input do not have the same group.
	 * @throws ResourceNotFoundException if the corresponding short Choice Return Codes cannot be found.
	 */
	@SuppressWarnings("java:S117")
	public ExtractVCCOutput extractVCC(final ExtractVCCContext context, final ExtractVCCInput input) throws ResourceNotFoundException {
		checkNotNull(context);
		checkNotNull(input);

		// Cross group check.
		checkArgument(context.getEncryptionGroup().equals(input.getGroup()), "The context and input must have the same group.");

		// Variables.
		final GqGroup gqGroup = context.getEncryptionGroup();
		final GqElement identity = GqElement.GqElementFactory.fromValue(BigInteger.ONE, gqGroup);
		final String ee = context.getElectionEventId();
		final String vc_id = input.getVerificationCardId();
		final SortedMap<String, String> CMtable = new TreeMap<>(input.getReturnCodesMappingTable());

		// Operations.
		final GqElement pVCC_id = input.getLongVoteCastReturnCodeShares().stream().reduce(identity, GqElement::multiply);

		final byte[] lVCC_id = hashService.recursiveHash(pVCC_id, HashableString.from(vc_id), HashableString.from(ee));

		final String key = Base64.getEncoder().encodeToString(hashService.recursiveHash(HashableByteArray.from(lVCC_id)));

		if (!CMtable.containsKey(key)) {
			throw new ResourceNotFoundException(
					String.format("Encrypted short Vote Cast Return Code not found in CMtable. [electionEventId: %s, verificationCardId: %s]",
							context.getElectionEventId(), input.getVerificationCardId()));

		} else {
			final String ctVCC_id_i_encoded = CMtable.get(key);

			final byte[] ctVCC_id_combined = Base64.getDecoder().decode(ctVCC_id_i_encoded);

			final int length = ctVCC_id_combined.length;

			final int split = length - symmetricService.getNonceLength();

			final byte[] ctVCC_id_ciphertext = Arrays.copyOfRange(ctVCC_id_combined, 0, split);

			final byte[] ctVCC_id_nonce = Arrays.copyOfRange(ctVCC_id_combined, split, length);

			final byte[] skvcc_id = KDFService.getInstance().KDF(lVCC_id, ImmutableList.of(), KEY_DERIVATION_BYTES_LENGTH);

			final byte[] VCC_id_plaintext = symmetricService.getPlaintextSymmetric(skvcc_id, ctVCC_id_ciphertext, ctVCC_id_nonce,
					Collections.emptyList());

			final String VCC_id = byteArrayToString(VCC_id_plaintext);

			return new ExtractVCCOutput(VCC_id);
		}
	}

}
