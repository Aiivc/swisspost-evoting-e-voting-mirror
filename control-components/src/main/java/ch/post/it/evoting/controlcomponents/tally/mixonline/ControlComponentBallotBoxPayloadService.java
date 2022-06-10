/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.EncryptedVerifiableVoteService;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

/**
 * Provides functionalities to retrieve the ControlComponentBallotBoxPayload of a ballot box.
 */
@Service
public class ControlComponentBallotBoxPayloadService {

	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;

	public ControlComponentBallotBoxPayloadService(final EncryptedVerifiableVoteService encryptedVerifiableVoteService) {
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
	}

	/**
	 * Gets the {@link ControlComponentBallotBoxPayload} of the given election event and ballot box.
	 *
	 * @param electionEventId                       ee, the identifier of the election event. Must be a valid UUID.
	 * @param ballotBoxId                           bb, the identifier of the ballot box. Must be a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne        delta_hat, the number of allowed write-ins plus one. Must be strictly positive.
	 * @param controlComponentsListOfConfirmedVotes L<sub>confirmedVotes,j</sub>, the control component's list of confirmed votes. Must be non-null.
	 * @param electionPublicKey                     EL<sub>pk</sub>, the election public key. Must be non-null.
	 * @return a ControlComponentBallotBoxPayload
	 */
	@SuppressWarnings("java:S117")
	public ControlComponentBallotBoxPayload getControlComponentBallotBoxPayload(final String electionEventId, final String ballotBoxId,
			final int numberOfAllowedWriteInsPlusOne, final List<String> controlComponentsListOfConfirmedVotes,
			final ElGamalMultiRecipientPublicKey electionPublicKey) {

		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);
		checkArgument(numberOfAllowedWriteInsPlusOne >= 1, "The number of allowed write-ins + 1 must be at least 1.");
		final int delta_hat = numberOfAllowedWriteInsPlusOne;
		final int delta = electionPublicKey.size();
		checkArgument(delta_hat <= delta, "The election public key must have at least as many elements as the number of allowed write-ins + 1.");

		final List<String> L_confirmedVotes_j = checkNotNull(controlComponentsListOfConfirmedVotes);
		final int N_C = L_confirmedVotes_j.size();
		final ElGamalMultiRecipientPublicKey EL_pk = checkNotNull(electionPublicKey);
		final GqGroup gqGroup = EL_pk.getGroup();

		// Operation
		final Stream<String> L_orderedVotes_j = order(L_confirmedVotes_j);
		final List<ElGamalMultiRecipientCiphertext> c_init_j = L_orderedVotes_j
				.map(encryptedVerifiableVoteService::getEncryptedVote)
				.collect(Collectors.toCollection(ArrayList::new));

		if (N_C < 2) {
			final ElGamalMultiRecipientMessage oneMessage = ElGamalMultiRecipientMessage.ones(gqGroup, delta_hat);
			final ZqElement oneExponent = ZqElement.create(1, ZqGroup.sameOrderAs(gqGroup));
			final ElGamalMultiRecipientCiphertext E_trivial = ElGamalMultiRecipientCiphertext.getCiphertext(oneMessage, oneExponent, EL_pk);
			c_init_j.add(E_trivial);
			c_init_j.add(E_trivial);
		}

		return new ControlComponentBallotBoxPayload(ee, bb, gqGroup, List.copyOf(c_init_j), EL_pk);
	}

	private Stream<String> order(final List<String> listOfConfirmedVotes) {
		return listOfConfirmedVotes.stream().sorted();
	}

}
