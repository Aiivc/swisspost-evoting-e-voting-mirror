/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;

public class ElectionSetupUtils {

	private static final Random random = RandomFactory.createRandom();
	private final static int maxSize = 1;

	public static ElectionEventContext genElectionEventContext(final String electionEventId, final GqGroup gqGroup,
			final int numberOfVerificationCardSets, final int numberOfVerificationCards) {

		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
				gqGroup, 2);

		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> {
					final String verificationCardSetId = random.genRandomBase16String(32);
					final String verificationCardSetAlias = verificationCardSetId + "_alias";
					final String verificationCardSetDescription = verificationCardSetId + "_description";
					final String ballotBoxId = random.genRandomBase16String(32);
					final LocalDateTime ballotBoxStartTime = LocalDateTime.now();
					final LocalDateTime ballotBoxFinishTime = ballotBoxStartTime.plusDays(1);

					final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(
							List.of(new PrimesMappingTableEntry("actualVotingOption", smallPrimeGroupMembers.get(0), "semantic",
											"correctnessInformation"),
									new PrimesMappingTableEntry("actualVotingOption2", smallPrimeGroupMembers.get(1), "semantic2",
											"correctnessInformation2")
							));

					final List<String> ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0));

					final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
							gqGroup, 1);

					return new VerificationCardSetContext.Builder()
							.setVerificationCardSetId(verificationCardSetId)
							.setVerificationCardSetAlias(verificationCardSetAlias)
							.setVerificationCardSetDescription(verificationCardSetDescription)
							.setBallotBoxId(ballotBoxId)
							.setBallotBoxStartTime(ballotBoxStartTime)
							.setBallotBoxFinishTime(ballotBoxFinishTime)
							.setTestBallotBox(true)
							.setNumberOfVotingCards(numberOfVerificationCards)
							.setGracePeriod(900)
							.setPrimesMappingTable(primesMappingTable)
							.setCiSelections(ciSelections)
							.setListOfWriteInOptions(listOfWriteInOptions).build();
				})
				.toList();

		final String electionEventAlias = electionEventId + "_alias";
		final String electionEventDescription = electionEventId + "_description";
		final LocalDateTime startTime = LocalDateTime.now().minusMinutes(15);
		final LocalDateTime finishTime = startTime.plusWeeks(1);

		return new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
				finishTime);
	}

	public static EncryptedVerifiableVote genEncryptedVerifiableVote(final ContextIds contextIds, final GqGroup gqGroup) {
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);

		final int numberOfWriteInsPlusOne = 1;
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final GqGroup encryptionGroup = encryptedVote.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final BigInteger exponentValue = RandomFactory.createRandom().genRandomInteger(encryptionGroup.getQ());
		final ZqElement exponent = ZqElement.create(exponentValue, zqGroup);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = encryptedVote.getCiphertextExponentiation(exponent);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);

		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);

		return new EncryptedVerifiableVote(contextIds, encryptedVote, encryptedPartialChoiceReturnCodes, exponentiatedEncryptedVote,
				exponentiationProof, plaintextEqualityProof);
	}

	public static PartiallyDecryptedEncryptedPCC genPartiallyDecryptedEncryptedPCC(final ContextIds contextIds, final int nodeId,
			final GqGroup gqGroup) {
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final GroupVector<GqElement, GqGroup> exponentiatedGammas = gqGroupGenerator.genRandomGqElementVector(1);
		return new PartiallyDecryptedEncryptedPCC(contextIds, nodeId, exponentiatedGammas, GroupVector.of(exponentiationProof));
	}
}
