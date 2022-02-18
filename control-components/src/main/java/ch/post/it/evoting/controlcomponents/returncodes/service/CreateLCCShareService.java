/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.service;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.returncodes.domain.AllowListEntity;
import ch.post.it.evoting.controlcomponents.returncodes.domain.AllowListEntityPrimaryKey;
import ch.post.it.evoting.controlcomponents.returncodes.domain.AllowListRepository;
import ch.post.it.evoting.controlcomponents.returncodes.domain.CombinedCorrectnessInformationExtended;
import ch.post.it.evoting.controlcomponents.returncodes.domain.CombinedCorrectnessInformationExtendedRepository;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ComputedVerificationCard;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ComputedVerificationCardRepository;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesNodeContext;
import ch.post.it.evoting.controlcomponents.returncodes.domain.primarykey.CombinedCorrectnessInformationExtendedPrimaryKey;
import ch.post.it.evoting.controlcomponents.returncodes.domain.primarykey.ComputedVerificationCardPrimaryKey;
import ch.post.it.evoting.controlcomponents.returncodes.service.exception.KeyDerivationException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.Exponent;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.domain.cryptoadapters.CryptoAdapters;

/**
 * Implements the CreateLCCShare_j algorithm.
 */
@Service
public class CreateLCCShareService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CreateLCCShareService.class);

	private final HashService hashService;
	private final AllowListRepository allowListRepository;
	private final ZeroKnowledgeProof zeroKnowledgeProofService;
	private final ComputedVerificationCardRepository computedVerificationCardRepository;
	private final CombinedCorrectnessInformationExtendedRepository combinedCorrectnessInformationExtendedRepository;
	private final VoterReturnCodeGenerationKeyDerivationService voterReturnCodeGenerationKeyDerivationService;

	public CreateLCCShareService(
			final HashService hashService,
			final AllowListRepository allowListRepository,
			final ZeroKnowledgeProof zeroKnowledgeProofService,
			final ComputedVerificationCardRepository computedVerificationCardRepository,
			final CombinedCorrectnessInformationExtendedRepository combinedCorrectnessInformationExtendedRepository,
			final VoterReturnCodeGenerationKeyDerivationService voterReturnCodeGenerationKeyDerivationService) {

		this.hashService = hashService;
		this.allowListRepository = allowListRepository;
		this.zeroKnowledgeProofService = zeroKnowledgeProofService;
		this.computedVerificationCardRepository = computedVerificationCardRepository;
		this.combinedCorrectnessInformationExtendedRepository = combinedCorrectnessInformationExtendedRepository;
		this.voterReturnCodeGenerationKeyDerivationService = voterReturnCodeGenerationKeyDerivationService;
	}

	/**
	 * Generates the long Choice Return Codes shares and proves correct exponentiation.
	 *
	 * @param partialChoiceReturnCodes           pCC<sub>id</sub> ∈ G<sub>q</sub><sup>&#x1D713;</sup>, a vector of partial choice return codes. Not
	 *                                           null.
	 * @param ccrjReturnCodesGenerationSecretKey k<sub>j</sub>' ∈ Z<sub>q</sub><sup>k</sup>, CCR<sub>j</sub> return codes generation secret key. Not
	 *                                           null.
	 * @param verificationCardId                 vc<sub>id</sub>, the verification card id. Not null.
	 * @param context                            the control component context, wrapping the election event id, verification card set id and control
	 *                                           component id. Not null.
	 * @return the hashed partial Choice Return Codes, the long Choice Return Code share, the Voter Choice Return Code Generation public key and the
	 * exponentiation proof encapsulated in a {@link CreateLCCShareOutput}.
	 * @throws NullPointerException     if any input parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The partial choice return codes and the CCR_J Return Codes Generation secret key do not have the same group order.</li>
	 *                                      <li>All partial choice return codes are not distinct.</li>
	 *                                      <li>The verification card is not in L_decPCC,j.</li>
	 *                                      <li>The verification card is in L_sentVotes,j</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public CreateLCCShareOutput createLCCShare(final GroupVector<GqElement, GqGroup> partialChoiceReturnCodes,
			final ZqElement ccrjReturnCodesGenerationSecretKey, final String verificationCardId, final ReturnCodesNodeContext context) {

		checkNotNull(partialChoiceReturnCodes);
		checkNotNull(ccrjReturnCodesGenerationSecretKey);
		checkNotNull(verificationCardId);
		checkNotNull(context);

		final String electionEventId = context.getElectionEventId();
		final String verificationCardSetId = context.getVerificationCardSetId();
		final int nodeId = context.getNodeId();

		// Cross group check.
		checkArgument(partialChoiceReturnCodes.getGroup().hasSameOrderAs(ccrjReturnCodesGenerationSecretKey.getGroup()),
				"The partial choice return codes and return codes generation secret key must have the same group order.");

		final CombinedCorrectnessInformationExtendedPrimaryKey combinedCorrectnessInformationExtendedPrimaryKey = new CombinedCorrectnessInformationExtendedPrimaryKey(
				electionEventId, verificationCardSetId);
		final Optional<CombinedCorrectnessInformationExtended> combinedCorrectnessInformationExtended = combinedCorrectnessInformationExtendedRepository.findById(
				combinedCorrectnessInformationExtendedPrimaryKey);

		checkState(combinedCorrectnessInformationExtended.isPresent(),
				"No combinedCorrectnessInformation found. [electionEventId: %s, verificationCardId: %s]", electionEventId, verificationCardId);
		final CombinedCorrectnessInformation combinedCorrectnessInformation = combinedCorrectnessInformationExtended.get()
				.getCombinedCorrectnessInformation();

		// Check correct number of partial choice return codes.
		final int psi = combinedCorrectnessInformation.getTotalNumberOfSelections();
		checkArgument(partialChoiceReturnCodes.size() == psi,
				String.format("The number of partial choice return codes (%s) must be equal to psi (%s).", partialChoiceReturnCodes.size(), psi));

		// Ensures that all partial Choice Return Codes are distinct.
		final boolean pCCDistinct = partialChoiceReturnCodes.stream()
				.allMatch(ConcurrentHashMap.newKeySet()::add);
		checkArgument(pCCDistinct, "All pCC must be distinct.");

		// Corresponds to vc_id ∈ L_decPCC,j.
		final ComputedVerificationCardPrimaryKey computedVerificationCardPrimaryKey = new ComputedVerificationCardPrimaryKey(electionEventId,
				verificationCardId);
		final Optional<ComputedVerificationCard> optionalComputedVerificationCard = computedVerificationCardRepository.findById(
				computedVerificationCardPrimaryKey);
		checkArgument(optionalComputedVerificationCard.isPresent(),
				String.format("The CCR_j did not decrypt the partial Choice Return Codes for verification card %s.", verificationCardId));

		// Corresponds to vc_id ∉ L_sentVotes,j.
		final ComputedVerificationCard computedVerificationCard = optionalComputedVerificationCard.get();
		checkArgument(!computedVerificationCard.isExponentiationComputed(),
				String.format("The CCR_j already generated the long Choice Return Code share in a previous attempt for verification card %s.",
						verificationCardId));

		// Variables.
		final String vc_id = verificationCardId;
		final ZqElement k_j_prime = ccrjReturnCodesGenerationSecretKey;
		final GqElement g = partialChoiceReturnCodes.getGroup().getGenerator();
		final String ee = electionEventId;
		final String vcs_id = verificationCardSetId;

		// Retrieve the partial Choice Return Codes allow list for the current election event id and verification card set id.
		final List<String> allowList = getAllowList(ee, vcs_id);

		// Operation.
		final ZqElement k_j_id = deriveKey(vc_id, k_j_prime);
		final GqElement K_j_id = g.exponentiate(k_j_id);

		final List<GqElement> hpCC_id_elements = new ArrayList<>();
		final List<GqElement> lCC_j_id_elements = new ArrayList<>();
		for (int i = 0; i < psi; i++) {
			final GqElement pCC_id_i = partialChoiceReturnCodes.get(i);
			final GqElement hpCC_id_i = hashService.hashAndSquare(pCC_id_i.getValue(), pCC_id_i.getGroup());
			final String ci = combinedCorrectnessInformation.getCorrectnessIdForSelectionIndex(i);
			final byte[] lpCC_id_id = hashService.recursiveHash(hpCC_id_i, HashableString.from(vc_id), HashableString.from(ee),
					HashableString.from(ci));
			if (!allowList.contains(Base64.getEncoder().encodeToString(lpCC_id_id))) {
				throw new IllegalArgumentException("The partial Choice Return Codes allow list does not contain the partial Choice Return Code.");
			} else {
				final GqElement lCC_j_id_i = hpCC_id_i.exponentiate(k_j_id);
				lCC_j_id_elements.add(lCC_j_id_i);
			}

			hpCC_id_elements.add(hpCC_id_i);
		}
		final GroupVector<GqElement, GqGroup> hpCC_id = GroupVector.from(hpCC_id_elements);
		final GroupVector<GqElement, GqGroup> lCC_j_id = GroupVector.from(lCC_j_id_elements);

		final List<String> i_aux = Arrays.asList(ee, vc_id, "CreateLCCShare", integerToString(nodeId));
		final GroupVector<GqElement, GqGroup> bases = hpCC_id.prepend(g);
		final GroupVector<GqElement, GqGroup> exponentiations = lCC_j_id.prepend(K_j_id);
		final ExponentiationProof pi_expLCC_j_id = zeroKnowledgeProofService.genExponentiationProof(bases, k_j_id, exponentiations, i_aux);

		// Corresponds to adding vc_id to L_sentVotes,j.
		computedVerificationCard.setExponentiationComputed(true);
		computedVerificationCardRepository.save(computedVerificationCard);

		return new CreateLCCShareOutput(hpCC_id, lCC_j_id, K_j_id, pi_expLCC_j_id);
	}

	private List<String> getAllowList(final String electionEventID, final String verificationCardSetID) {
		final AllowListEntityPrimaryKey allowListEntityPrimaryKey = new AllowListEntityPrimaryKey(electionEventID, verificationCardSetID);
		final Optional<AllowListEntity> allowListEntity = allowListRepository.findById(allowListEntityPrimaryKey);

		checkState(allowListEntity.isPresent(),
				"The partial Choice Return Codes allow list must exist for electionEventId and verificationCardSetId. [electionEventId: %s, verificationCardSetId: %s]",
				electionEventID, verificationCardSetID);

		return allowListEntity.get().getAllowList();
	}

	private ZqElement deriveKey(final String verificationCardId, final ZqElement ccrjReturnCodesGenerationSecretKey) {

		final Exponent exponent = CryptoAdapters.convert(ccrjReturnCodesGenerationSecretKey);
		final BigInteger q = ccrjReturnCodesGenerationSecretKey.getGroup().getQ();
		final Exponent voterChoiceReturnCodeGenerationSecretKey;

		try {
			voterChoiceReturnCodeGenerationSecretKey = voterReturnCodeGenerationKeyDerivationService
					.deriveVoterReturnCodeGenerationPrivateKey(exponent, verificationCardId, q);
			LOGGER.debug("Voter Choice Return Code Generation secret key successfully derived for verificationCardId {}", verificationCardId);
		} catch (GeneralCryptoLibException e) {
			LOGGER.error("The derivation of the private key has failed for verificationCardId {}", verificationCardId);
			throw new KeyDerivationException(verificationCardId);
		}

		return CryptoAdapters.convert(voterChoiceReturnCodeGenerationSecretKey);
	}

	/**
	 * Holds the output of the CreateLCCShare_j algorithm.
	 */
	public static class CreateLCCShareOutput {

		private final GroupVector<GqElement, GqGroup> hashedPartialChoiceReturnCodes;
		private final GroupVector<GqElement, GqGroup> longChoiceReturnCodeShare;
		private final GqElement voterChoiceReturnCodeGenerationPublicKey;
		private final ExponentiationProof exponentiationProof;

		CreateLCCShareOutput(final GroupVector<GqElement, GqGroup> hashedPartialChoiceReturnCodes,
				final GroupVector<GqElement, GqGroup> longChoiceReturnCodeShare, final GqElement voterChoiceReturnCodeGenerationPublicKey,
				final ExponentiationProof exponentiationProof) {

			checkNotNull(hashedPartialChoiceReturnCodes);
			checkNotNull(longChoiceReturnCodeShare);
			checkNotNull(voterChoiceReturnCodeGenerationPublicKey);
			checkNotNull(exponentiationProof);

			// Cross group checks.
			checkArgument(hashedPartialChoiceReturnCodes.getGroup().equals(longChoiceReturnCodeShare.getGroup()),
					"The hashed partial Choice Return Codes and the long Choice Return Code shares must have the same group.");
			checkArgument(longChoiceReturnCodeShare.getGroup().equals(voterChoiceReturnCodeGenerationPublicKey.getGroup()),
					"The long Choice Return Code shares and the voter Choice Return Code Generation public key must have the same group.");
			checkArgument(longChoiceReturnCodeShare.getGroup().hasSameOrderAs(exponentiationProof.getGroup()),
					"The long Choice Return Code shares and exponentiation proof must have the same group order.");

			this.hashedPartialChoiceReturnCodes = hashedPartialChoiceReturnCodes;
			this.longChoiceReturnCodeShare = longChoiceReturnCodeShare;
			this.voterChoiceReturnCodeGenerationPublicKey = voterChoiceReturnCodeGenerationPublicKey;
			this.exponentiationProof = exponentiationProof;
		}

		public GroupVector<GqElement, GqGroup> getHashedPartialChoiceReturnCodes() {
			return hashedPartialChoiceReturnCodes;
		}

		public GroupVector<GqElement, GqGroup> getLongChoiceReturnCodeShare() {
			return longChoiceReturnCodeShare;
		}

		public GqElement getVoterChoiceReturnCodeGenerationPublicKey() {
			return voterChoiceReturnCodeGenerationPublicKey;
		}

		public ExponentiationProof getExponentiationProof() {
			return exponentiationProof;
		}
	}

}
