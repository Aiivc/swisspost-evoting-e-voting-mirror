/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.AbstentionGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.VotingOptionType;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

@Service
@ConditionalOnProperty("role.isSetup")
public class GenCMTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(GenCMTableService.class);

	private final GenCMTableAlgorithm genCMTableAlgorithm;

	public GenCMTableService(final GenCMTableAlgorithm genCMTableAlgorithm) {
		this.genCMTableAlgorithm = genCMTableAlgorithm;
	}

	/**
	 * Invokes the GenCMTable algorithm.
	 *
	 * @param electionEventContextPayload    the election event context payload. Must be non-null.
	 * @param correctnessInformation         the list of correctness information. Must be non-null.
	 * @param verificationCardSetId          the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardIds            the list of verification card ids. Must be non-null and contain valid UUIDs.
	 * @param primesMappingTable             the primes mapping table. Must be non-null.
	 * @param chunkId                        the chunk id. Must be positive.
	 * @param setupSecretKey                 the setup secret key. Must be non-null.
	 * @param combineEncLongCodeSharesOutput the output of the algorithm {@link CombineEncLongCodeSharesAlgorithm}. Must be non-null.
	 */
	public GenCMTableOutput genCMTable(final ElectionEventContextPayload electionEventContextPayload,
			final ImmutableList<CorrectnessInformation> correctnessInformation, final String verificationCardSetId,
			final ImmutableList<String> verificationCardIds, final PrimesMappingTable primesMappingTable, final int chunkId,
			final ElGamalMultiRecipientPrivateKey setupSecretKey,
			final CombineEncLongCodeSharesOutput combineEncLongCodeSharesOutput) {
		checkNotNull(electionEventContextPayload);
		checkNotNull(correctnessInformation);
		validateUUID(verificationCardSetId);
		checkNotNull(verificationCardIds).forEach(Validations::validateUUID);
		checkNotNull(primesMappingTable);
		checkArgument(chunkId >= 0);
		checkNotNull(setupSecretKey);
		checkNotNull(combineEncLongCodeSharesOutput);

		final String electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		final int maximumNumberOfVotingOptions = electionEventContextPayload.getElectionEventContext().maximumNumberOfVotingOptions();
		final ImmutableList<PresentationGroup> presentationGroupsList = electionEventContextPayload.getElectionEventContext().presentationGroups();

		// Derive pg vector (elections → group index) from presentation groups positions.
		final ImmutableList<Integer> presentationGroups = presentationGroupsList.stream()
				.map(pg -> pg.position() - 1)
				.collect(toImmutableList());

		// Determine which presentation groups have abstention voting options in the pTable.
		final Set<Integer> presentGroupPositions = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::semanticInformation)
				.filter(si -> si.startsWith(VotingOptionType.ABSTENTION))
				.map(si -> Integer.parseInt(si.value().split("\\|", -1)[1].split("PRESENTATION_GROUP_POSITION-", -1)[1]))
				.collect(Collectors.toSet());

		// Derive ag vector: abstention allowed only when the group has abstention options in the pTable.
		final ZqGroup zq2 = new ZqGroup(BigInteger.TWO);
		final GroupVector<ZqElement, ZqGroup> abstentionGroups = presentationGroupsList.stream()
				.map(pg -> ZqElement.create(
						pg.abstentionAllowed() && presentGroupPositions.contains(pg.position()) ? BigInteger.ONE : BigInteger.ZERO, zq2))
				.collect(GroupVector.toGroupVector());

		checkArgument(encryptionGroup.hasSameOrderAs(setupSecretKey.getGroup()),
				"The encryption group of the election event context payload and the setup secret key must have the same order.");
		checkArgument(encryptionGroup.equals(combineEncLongCodeSharesOutput.getEncryptedPreChoiceReturnCodesVector().getGroup()),
				"The encryption group of the election event context payload and the CombineEncLongCodeShares algorithm output must be the same.");

		final GenCMTableContext genCMTableContext = new GenCMTableContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardIds(verificationCardIds)
				.setCorrectnessInformation(correctnessInformation)
				.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions)
				.setPresentationGroups(new PresentationGroupsVector(presentationGroups))
				.setAbstentionGroups(new AbstentionGroupsVector(abstentionGroups))
				.setPrimesMappingTable(primesMappingTable)
				.build();
		final GenCMTableInput genCMTableInput = new GenCMTableInput(
				setupSecretKey,
				combineEncLongCodeSharesOutput.getEncryptedPreChoiceReturnCodesVector(),
				combineEncLongCodeSharesOutput.getPreVoteCastReturnCodesVector());

		LOGGER.debug("Performing GenCMTable algorithm... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
				verificationCardSetId, chunkId);

		return genCMTableAlgorithm.genCMTable(genCMTableContext, genCMTableInput);
	}
}
