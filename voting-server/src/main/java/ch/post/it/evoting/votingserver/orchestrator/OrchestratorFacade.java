/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.CombinedControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentLCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting.ElectionEventContextService;
import ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting.SetupComponentPublicKeysService;
import ch.post.it.evoting.votingserver.orchestrator.voting.confirmvote.LongVoteCastReturnCodesSharesService;
import ch.post.it.evoting.votingserver.orchestrator.voting.sendvote.ReturnCodesLCCShareContributionsService;
import ch.post.it.evoting.votingserver.orchestrator.voting.sendvote.ReturnCodesPartialDecryptContributionsService;

@Service
public class OrchestratorFacade {

	private final ElectionEventContextService electionEventContextService;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final LongVoteCastReturnCodesSharesService longVoteCastReturnCodesSharesService;
	private final ReturnCodesLCCShareContributionsService returnCodesLCCShareContributionsService;
	private final ReturnCodesPartialDecryptContributionsService returnCodesPartialDecryptContributionsService;

	public OrchestratorFacade(
			final ElectionEventContextService electionEventContextService,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final LongVoteCastReturnCodesSharesService longVoteCastReturnCodesSharesService,
			final ReturnCodesLCCShareContributionsService returnCodesLCCShareContributionsService,
			final ReturnCodesPartialDecryptContributionsService returnCodesPartialDecryptContributionsService) {
		this.electionEventContextService = electionEventContextService;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.longVoteCastReturnCodesSharesService = longVoteCastReturnCodesSharesService;
		this.returnCodesLCCShareContributionsService = returnCodesLCCShareContributionsService;
		this.returnCodesPartialDecryptContributionsService = returnCodesPartialDecryptContributionsService;
	}

	public List<ControlComponentlVCCSharePayload> getLongVoteCastReturnCodesContributions(final ContextIds contextIds,
			final GqElement confirmationKey) {
		checkNotNull(contextIds);
		checkNotNull(confirmationKey);

		return longVoteCastReturnCodesSharesService.getLongVoteCastReturnCodesContributions(contextIds, confirmationKey);
	}

	public List<ControlComponentPartialDecryptPayload> getChoiceReturnCodesPartialDecryptContributions(final ContextIds contextIds,
			final EncryptedVerifiableVote encryptedVerifiableVote) {
		checkNotNull(contextIds);
		checkNotNull(encryptedVerifiableVote);

		return returnCodesPartialDecryptContributionsService.getChoiceReturnCodesPartialDecryptContributions(contextIds, encryptedVerifiableVote);
	}

	public List<ControlComponentLCCSharePayload> getLongChoiceReturnCodesContributions(final String electionEventId,
			final String verificationCardSetId, final String verificationCardId,
			final CombinedControlComponentPartialDecryptPayload combinedControlComponentPartialDecryptPayload) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);
		checkNotNull(combinedControlComponentPartialDecryptPayload);

		return returnCodesLCCShareContributionsService.getLongChoiceReturnCodesContributions(electionEventId, verificationCardSetId,
				verificationCardId, combinedControlComponentPartialDecryptPayload);
	}

	public void uploadElectionEventContext(final String electionEventId, final ElectionEventContextPayload electionEventContextPayload) {
		validateUUID(electionEventId);
		checkNotNull(electionEventContextPayload);

		electionEventContextService.uploadElectionEventContextPayload(electionEventId, electionEventContextPayload);
	}

	public void uploadSetupComponentPublicKeys(final String electionEventId, final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload) {
		validateUUID(electionEventId);
		checkNotNull(setupComponentPublicKeysPayload);

		setupComponentPublicKeysService.uploadSetupComponentPublicKeys(electionEventId, setupComponentPublicKeysPayload);
	}

}
