/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.votingserver.voteverification.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.byteArrayToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;

import javax.inject.Inject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricService;
import ch.post.it.evoting.cryptoprimitives.utils.KDFService;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.persistence.BallotRepository;

/**
 * Implements the ExtractCRC algorithm.
 */
public class ExtractCRCService {

	public static final int CHOICE_RETURN_CODES_LENGTH = 4;
	public static final int NUMBER_OF_CONTROL_COMPONENTS = 4;

	private static final int KEY_DERIVATION_BYTES_LENGTH = 32;

	private final HashService hashService;
	private final BallotRepository ballotRepository;
	private final SymmetricService symmetricService;

	@Inject
	public ExtractCRCService(final HashService hashService, final BallotRepository ballotRepository, final SymmetricService symmetricService) {
		this.hashService = hashService;
		this.ballotRepository = ballotRepository;
		this.symmetricService = symmetricService;
	}

	/**
	 * Extracts the short Choice Return Codes CC<sub>id</sub> from the Return Codes Mapping table CMtable.
	 *
	 * @param context the {@link ExtractCRCContext} containing necessary group and ids. Must be non-null.
	 * @param input   the {@link ExtractCRCInput} containing all needed inputs. Must be non-null.
	 * @return the short Choice Return Codes CC<sub>id</sub>.
	 * @throws NullPointerException      if any of the fields is null.
	 * @throws IllegalArgumentException  if the context and input do not have the same group.
	 * @throws ResourceNotFoundException if
	 *                                   <ul>
	 *                                       <li>the corresponding ballot is not found.</li>
	 *                                       <li>the corresponding key is not found in the CMTable.</li>
	 *                                   </ul>
	 * @throws JsonProcessingException   if the corresponding ballot cannot be parsed.
	 */
	@SuppressWarnings("java:S117")
	public ExtractCRCOutput extractCRC(final ExtractCRCContext context, final ExtractCRCInput input) throws ResourceNotFoundException {
		checkNotNull(context);
		checkNotNull(input);

		// Cross group check.
		checkArgument(context.getEncryptionGroup().equals(input.getGroup()), "The context and input must have the same group.");

		// Variables.
		final int psi = input.getLongChoiceReturnCodeShares().get(0).size();
		final GqGroup gqGroup = context.getEncryptionGroup();
		final GqElement identity = GqElement.GqElementFactory.fromValue(BigInteger.ONE, gqGroup);
		final String ee = context.getElectionEventId();
		final String vc_id = input.getVerificationCardId();
		final TreeMap<String, String> CMtable = new TreeMap<>(input.getReturnCodesMappingTable());

		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(getBallot(context));

		// Operations.
		final List<String> CC_id = new ArrayList<>();

		for (int i = 0; i < psi; i++) {

			final int final_i = i;
			final GqElement pC_id_i = input.getLongChoiceReturnCodeShares().stream().map(lCC_j_id -> lCC_j_id.get(final_i))
					.reduce(identity, GqElement::multiply);

			final byte[] lCC_id_i = hashService.recursiveHash(pC_id_i, HashableString.from(vc_id), HashableString.from(ee),
					HashableString.from(combinedCorrectnessInformation.getCorrectnessIdForSelectionIndex(i)));

			final String key = Base64.getEncoder().encodeToString(hashService.recursiveHash(HashableByteArray.from(lCC_id_i)));

			if (!CMtable.containsKey(key)) {
				throw new ResourceNotFoundException(
						String.format(
								"Encrypted short Choice Return Code not found in CMtable. [electionEventId: %s, verificationCardId: %s, index: %s]",
								context.getElectionEventId(), input.getVerificationCardId(), i));

			} else {
				final String ctCC_id_i_encoded = CMtable.get(key);

				final byte[] ctCC_id_i_combined = Base64.getDecoder().decode(ctCC_id_i_encoded);

				final int length = ctCC_id_i_combined.length;

				final int split = length - symmetricService.getNonceLength();

				final byte[] ctCC_id_i_ciphertext = Arrays.copyOfRange(ctCC_id_i_combined, 0, split);

				final byte[] ctCC_id_i_nonce = Arrays.copyOfRange(ctCC_id_i_combined, split, length);

				final byte[] skcc_id_i = KDFService.getInstance().KDF(lCC_id_i, ImmutableList.of(), KEY_DERIVATION_BYTES_LENGTH);

				final byte[] CC_id_i_plaintext = symmetricService.getPlaintextSymmetric(skcc_id_i, ctCC_id_i_ciphertext, ctCC_id_i_nonce,
						Collections.emptyList());

				final String CC_id_i = byteArrayToString(CC_id_i_plaintext);
				CC_id.add(CC_id_i);
			}
		}

		return new ExtractCRCOutput(CC_id, psi);
	}

	private Ballot getBallot(final ExtractCRCContext context) throws ResourceNotFoundException {
		return ballotRepository.findByTenantIdAndElectionEventIdAndBallotId(context.getTenantId(), context.getElectionEventId(),
				context.getBallotId());
	}

}
