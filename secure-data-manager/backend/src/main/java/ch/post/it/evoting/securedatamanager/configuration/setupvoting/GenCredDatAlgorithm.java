/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableString.from;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToByteArray;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Base64;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;
import com.google.common.primitives.Bytes;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricService;

/**
 * Implements the GenCredDat algorithm described in the cryptographic protocol.
 */
@Service
public class GenCredDatAlgorithm {

	private final HashService hashService;
	private final SymmetricService symmetricService;

	public GenCredDatAlgorithm(final HashService hashService, final SymmetricService symmetricService) {
		this.hashService = hashService;
		this.symmetricService = symmetricService;
	}

	/**
	 * Services for the generation of the voter’s credential data.
	 *
	 * @param context the context data.
	 * @param input   the input data.
	 * @return the generated verification card key stores data as a {@link GenVerDatOutput}.
	 * @throws NullPointerException if {@code GenCredDatContext} of {@code GenCredDatInput} is null.
	 */
	@SuppressWarnings("java:S117")
	public GenCredDatOutput genCredDat(final GenCredDatContext context, final GenCredDatInput input) {
		checkNotNull(context);
		checkNotNull(input);

		checkArgument(context.group().hasSameOrderAs(input.verificationCardSecretKeys().getGroup()),
				"The context and input must have the same GqGroup.");

		final int N_E = input.verificationCardIds().size();

		final String ee = context.electionEventId();
		final String vcs = context.verificationCardSetId();
		final GqGroup group = context.group();
		final BigInteger p = group.getP();
		final BigInteger q = group.getQ();
		final BigInteger g = group.getGenerator().getValue();

		final ElGamalMultiRecipientPublicKey EL_pk = context.electionPublicKey();
		final List<String> v_tilde = context.actualVotingOptions();
		final ElGamalMultiRecipientPublicKey pk_CCR = context.choiceReturnCodesEncryptionPublicKey();
		final GroupVector<GqElement, GqGroup> p_tilde = context.encodedVotingOptions();

		final List<String> vc = input.verificationCardIds();
		final GroupVector<ZqElement, ZqGroup> k = input.verificationCardSecretKeys();
		final List<String> SVK = input.startVotingKeys();

		// Algorithm.

		final HashableList h_aux = Streams.concat(
				Stream.of(from("Context"), HashableBigInteger.from(p), HashableBigInteger.from(q), HashableBigInteger.from(g), from(ee), from(vcs)),
				Stream.of(from("ELpk")), EL_pk.toHashableForm().stream(),
				Stream.of(from("pkCCR")), pk_CCR.toHashableForm().stream(),
				Stream.of(from("EncodedVotingOptions")), p_tilde.toHashableForm().stream(),
				Stream.of(from("VotingOptions")), v_tilde.stream().map(HashableString::from)
		).collect(HashableList.toHashableList());

		final String i_aux = Base64.getEncoder().encodeToString(hashService.recursiveHash(h_aux));

		final List<String> VCks = IntStream.range(0, N_E)
				.boxed()
				.flatMap(id ->
						Stream.of(id)
								.map(__ -> hashService.recursiveHash(
										HashableList.of(from("VerificationCardKeystore"), from(ee), from(vcs), from(vc.get(id)), from(SVK.get(id)))))
								.map(KSkey_id -> symmetricService.genCiphertextSymmetric(KSkey_id, integerToByteArray(k.get(id).getValue()),
										List.of(i_aux)))
								.map(VCks_id -> Base64.getEncoder().encodeToString(Bytes.concat(VCks_id.getCiphertext(), VCks_id.getNonce())))
				).toList();

		return new GenCredDatOutput(VCks);
	}
}
