/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.MultiExponentiationArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ProductArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.SingleValueProductArgument;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.VerificationCardSetContext;

public class VerifyMixDecHelper {

	private static final int l_ID = 32;
	private static final CryptoPrimitives cryptoPrimitivesService = CryptoPrimitivesService.get();
	private static final ElGamalService elGamalService = new ElGamalService();

	private final GqGroup gqGroup;
	private final ElGamalGenerator elGamalGenerator;
	private final GqGroupGenerator gqGroupGenerator;
	private final ZqGroupGenerator zqGroupGenerator;

	public VerifyMixDecHelper(final GqGroup gqGroup) {
		this.gqGroup = gqGroup;
		this.elGamalGenerator = new ElGamalGenerator(gqGroup);
		this.gqGroupGenerator = new GqGroupGenerator(gqGroup);
		this.zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
	}

	public ElectionEventContext createElectionEventContext(final String electionEventId, final String ballotBoxId, final int l) {
		final String verificationCardSetId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		final VerificationCardSetContext verificationCardSetContext = new VerificationCardSetContext(verificationCardSetId, ballotBoxId, true, l - 1);
		final List<ControlComponentPublicKeys> combinedControlComponentPublicKeys = new ArrayList<>();

		IntStream.rangeClosed(1, 4)
				.forEach(nodeId -> combinedControlComponentPublicKeys.add(generateCombinedControlComponentPublicKeys(nodeId, l)));

		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = elGamalGenerator.genRandomPublicKey(l);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodePublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcrChoiceReturnCodesEncryptionPublicKey).collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey choiceReturnCodesPublicKey = elGamalService.combinePublicKeys(ccrChoiceReturnCodePublicKeys);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = Streams.concat(
				combinedControlComponentPublicKeys.stream()
						.map(ControlComponentPublicKeys::getCcmElectionPublicKey),
				Stream.of(electoralBoardPublicKey)).collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey electionPublicKey = elGamalService.combinePublicKeys(ccmElectionPublicKeys);

		final LocalDateTime startTime = LocalDateTime.now();
		final LocalDateTime finishTime = startTime.plusWeeks(1);

		return new ElectionEventContext(electionEventId, Collections.singletonList(verificationCardSetContext), combinedControlComponentPublicKeys,
				electoralBoardPublicKey, electionPublicKey, choiceReturnCodesPublicKey, startTime, finishTime);
	}

	ElectionEventContext createElectionEventContext(final String electionEventId, final int verificationCardSetContextNbr, final int l) {

		final List<VerificationCardSetContext> verificationCardSetContexts = Stream.generate(() -> {
					final String verificationCardSetId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
					final String ballotBoxId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
					return new VerificationCardSetContext(verificationCardSetId, ballotBoxId, true, 1);
				})
				.limit(5)
				.collect(Collectors.toList());

		final List<ControlComponentPublicKeys> combinedControlComponentPublicKeys = new ArrayList<>();

		IntStream.rangeClosed(1, 4)
				.forEach(nodeId -> combinedControlComponentPublicKeys.add(generateCombinedControlComponentPublicKeys(nodeId, l)));

		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = elGamalGenerator.genRandomPublicKey(l);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodePublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcrChoiceReturnCodesEncryptionPublicKey).collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey choiceReturnCodesPublicKey = elGamalService.combinePublicKeys(ccrChoiceReturnCodePublicKeys);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = Streams.concat(
				combinedControlComponentPublicKeys.stream()
						.map(ControlComponentPublicKeys::getCcmElectionPublicKey),
				Stream.of(electoralBoardPublicKey)).collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey electionPublicKey = elGamalService.combinePublicKeys(ccmElectionPublicKeys);

		final LocalDateTime startTime = LocalDateTime.now();
		final LocalDateTime finishTime = startTime.plusWeeks(1);

		return new ElectionEventContext(electionEventId, verificationCardSetContexts, combinedControlComponentPublicKeys, electoralBoardPublicKey,
				electionPublicKey, choiceReturnCodesPublicKey, startTime, finishTime);
	}

	public ShuffleArgument createShuffleArgument(final int N, final int l) {
		// N = m*n
		final GqElement randomGqElement = gqGroupGenerator.genMember();
		final ZqElement randomZqElement = zqGroupGenerator.genRandomZqElementMember();
		final GroupVector<ZqElement, ZqGroup> randomZqElementVector = zqGroupGenerator.genRandomZqElementVector(N);

		// SingleValueProductArgument.
		final SingleValueProductArgument singleValueProductArgument = new SingleValueProductArgument.Builder()
				.with_c_d(randomGqElement)
				.with_c_delta(randomGqElement)
				.with_c_Delta(randomGqElement)
				.with_a_tilde(randomZqElementVector)
				.with_b_tilde(randomZqElementVector)
				.with_r_tilde(randomZqElement)
				.with_s_tilde(randomZqElement)
				.build();

		// ProductArgument.
		final ProductArgument productArgument = new ProductArgument(singleValueProductArgument);

		// MultiExponentiationArgument
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> randomEVector = elGamalGenerator.genRandomCiphertextVector(2, l);
		final GroupVector<GqElement, GqGroup> randomCBVector = gqGroupGenerator.genRandomGqElementVector(2);
		final MultiExponentiationArgument multiExponentiationArgument = new MultiExponentiationArgument.Builder()
				.with_c_A_0(randomGqElement)
				.with_c_B(randomCBVector)
				.with_E(randomEVector)
				.with_a(randomZqElementVector)
				.with_r(randomZqElement)
				.with_b(randomZqElement)
				.with_s(randomZqElement)
				.with_tau(randomZqElement)
				.build();

		// ShuffleArgument.
		return new ShuffleArgument.Builder()
				.with_c_A(GroupVector.of(randomGqElement)) // m = 1
				.with_c_B(GroupVector.of(randomGqElement))
				.with_productArgument(productArgument)
				.with_multiExponentiationArgument(multiExponentiationArgument)
				.build();
	}

	private ControlComponentPublicKeys generateCombinedControlComponentPublicKeys(final int nodeId, final int l) {
		final ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey = elGamalGenerator.genRandomPublicKey(l);
		final ElGamalMultiRecipientPublicKey ccmElectionPublicKey = elGamalGenerator.genRandomPublicKey(l);

		final ZqGroup zqGroup = ZqGroup.sameOrderAs(gqGroup);
		final ZqElement e = ZqElement.create(2, zqGroup);
		final ZqElement z = ZqElement.create(2, zqGroup);
		final SchnorrProof schnorrProof = new SchnorrProof(e, z);
		final GroupVector<SchnorrProof, ZqGroup> schnorrProofs = Collections.nCopies(5, schnorrProof).stream().collect(GroupVector.toGroupVector());

		return new ControlComponentPublicKeys(nodeId, ccrChoiceReturnCodesEncryptionPublicKey, ccmElectionPublicKey, schnorrProofs);
	}

}
