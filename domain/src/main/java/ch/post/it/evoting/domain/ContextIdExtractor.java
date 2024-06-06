/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.Arrays;

import ch.post.it.evoting.domain.configuration.SetupComponentPublicKeysResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.SetupComponentLVCCAllowListPayload;
import ch.post.it.evoting.domain.tally.GetMixnetInitialCiphertextsRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineResponsePayload;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCRequestPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.domain.voting.sendvote.CombinedControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentLCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.evotinglibraries.domain.tally.ControlComponentBallotBoxPayload;

/**
 * Utility class that constructs context ids for each different payload used in messages exchanged between the voting-server and the
 * control-components.
 */
public class ContextIdExtractor {

	private ContextIdExtractor() {
		// Intentionally left blank.
	}

	/**
	 * Extracts the context id for the {@link ElectionEventContextPayload}.
	 *
	 * @param electionEventContextPayload the payload from which to extract the context id.
	 * @return the corresponding context id.
	 */
	public static String extract(final ElectionEventContextPayload electionEventContextPayload) {
		checkNotNull(electionEventContextPayload);
		return electionEventContextPayload.getElectionEventContext().electionEventId();
	}

	/**
	 * Extracts the context id for the {@link SetupComponentVerificationDataPayload}.
	 *
	 * @param setupComponentVerificationDataPayload the payload from which to extract the context id.
	 * @return the corresponding context id.
	 */
	public static String extract(final SetupComponentVerificationDataPayload setupComponentVerificationDataPayload) {
		checkNotNull(setupComponentVerificationDataPayload);

		final String electionEventId = setupComponentVerificationDataPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentVerificationDataPayload.getVerificationCardSetId();
		final int chunkId = setupComponentVerificationDataPayload.getChunkId();

		return String.join("-", electionEventId, verificationCardSetId, String.valueOf(chunkId));
	}

	/**
	 * Extracts the context id for the {@link SetupComponentLVCCAllowListPayload}.
	 *
	 * @param setupComponentLVCCAllowListPayload the payload from which to extract the context id.
	 * @return the corresponding context id.
	 */
	public static String extract(final SetupComponentLVCCAllowListPayload setupComponentLVCCAllowListPayload) {
		checkNotNull(setupComponentLVCCAllowListPayload);

		final String electionEventId = setupComponentLVCCAllowListPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentLVCCAllowListPayload.getVerificationCardSetId();

		return String.join("-", Arrays.asList(electionEventId, verificationCardSetId));
	}

	/**
	 * Extracts the context id for the {@link LongVoteCastReturnCodesAllowListResponsePayload}.
	 *
	 * @param longVoteCastReturnCodesAllowListResponsePayload the payload from which to extract the context id.
	 * @return the corresponding context id.
	 */
	public static String extract(final LongVoteCastReturnCodesAllowListResponsePayload longVoteCastReturnCodesAllowListResponsePayload) {
		checkNotNull(longVoteCastReturnCodesAllowListResponsePayload);

		final String electionEventId = longVoteCastReturnCodesAllowListResponsePayload.electionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesAllowListResponsePayload.verificationCardSetId();

		return String.join("-", Arrays.asList(electionEventId, verificationCardSetId));
	}

	public static String extract(final VotingServerEncryptedVotePayload votingServerEncryptedVotePayload) {
		checkNotNull(votingServerEncryptedVotePayload);
		final String electionEventId = votingServerEncryptedVotePayload.getEncryptedVerifiableVote().contextIds().electionEventId();
		final String verificationCardSetId = votingServerEncryptedVotePayload.getEncryptedVerifiableVote().contextIds().verificationCardSetId();
		final String verificationCardId = votingServerEncryptedVotePayload.getEncryptedVerifiableVote().contextIds().verificationCardId();

		return String.join("-", electionEventId, verificationCardSetId, verificationCardId);
	}

	public static String extract(final ControlComponentPartialDecryptPayload controlComponentPartialDecryptPayload) {
		checkNotNull(controlComponentPartialDecryptPayload);

		final String electionEventId = controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().contextIds().electionEventId();
		final String verificationCardSetId = controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().contextIds()
				.verificationCardSetId();
		final String verificationCardId = controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().contextIds().verificationCardId();

		return String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
	}

	public static String extract(final CombinedControlComponentPartialDecryptPayload combinedControlComponentPartialDecryptPayload) {
		checkNotNull(combinedControlComponentPartialDecryptPayload);
		checkState(!combinedControlComponentPartialDecryptPayload.controlComponentPartialDecryptPayloads().isEmpty(),
				"the combinedControlComponentPartialDecrypt does not contains any controlComponentPartialDecryptPayloads");

		final ContextIds contextIds = combinedControlComponentPartialDecryptPayload.controlComponentPartialDecryptPayloads().get(0)
				.getPartiallyDecryptedEncryptedPCC().contextIds();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		return String.join("-", electionEventId, verificationCardSetId, verificationCardId);
	}

	public static String extract(final ControlComponentLCCSharePayload controlComponentLCCSharePayload) {
		checkNotNull(controlComponentLCCSharePayload);

		final String electionEventId = controlComponentLCCSharePayload.getLongChoiceReturnCodesShare().electionEventId();
		final String verificationCardSetId = controlComponentLCCSharePayload.getLongChoiceReturnCodesShare().verificationCardSetId();
		final String verificationCardId = controlComponentLCCSharePayload.getLongChoiceReturnCodesShare().verificationCardId();

		return String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
	}

	public static String extract(final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload) {
		checkNotNull(setupComponentPublicKeysPayload);

		return setupComponentPublicKeysPayload.getElectionEventId();
	}

	public static String extract(final SetupComponentPublicKeysResponsePayload setupComponentPublicKeysResponsePayload) {
		return setupComponentPublicKeysResponsePayload.electionEventId();
	}

	public static String extract(final GetMixnetInitialCiphertextsRequestPayload getMixnetInitialCiphertextsRequestPayload) {
		checkNotNull(getMixnetInitialCiphertextsRequestPayload);

		final String electionEventId = getMixnetInitialCiphertextsRequestPayload.electionEventId();
		final String ballotBoxId = getMixnetInitialCiphertextsRequestPayload.ballotBoxId();

		return String.join("-", electionEventId, ballotBoxId);
	}

	public static String extract(final ControlComponentVotesHashPayload controlComponentVotesHashPayload) {
		checkNotNull(controlComponentVotesHashPayload);

		final String electionEventId = controlComponentVotesHashPayload.getElectionEventId();
		final String ballotBoxId = controlComponentVotesHashPayload.getBallotBoxId();

		return String.join("-", electionEventId, ballotBoxId);
	}

	/**
	 * Extracts the context id for the {@link MixDecryptOnlineRequestPayload}.
	 *
	 * @param mixDecryptOnlineRequestPayload the payload from which to extract the context id.
	 * @return the corresponding context id.
	 */
	public static String extract(final MixDecryptOnlineRequestPayload mixDecryptOnlineRequestPayload) {
		checkNotNull(mixDecryptOnlineRequestPayload);

		final String electionEventId = mixDecryptOnlineRequestPayload.electionEventId();
		final String ballotBoxId = mixDecryptOnlineRequestPayload.ballotBoxId();

		return String.join("-", electionEventId, ballotBoxId);
	}

	public static String extract(final VotingServerConfirmPayload votingServerConfirmPayload) {
		checkNotNull(votingServerConfirmPayload);

		final ContextIds contextIds = votingServerConfirmPayload.getConfirmationKey().contextIds();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final String unsuccessfulConfirmationAttemptCount = String.valueOf(votingServerConfirmPayload.getUnsuccessfulConfirmationAttemptCount());

		return String.join("-", electionEventId, verificationCardSetId, verificationCardId, unsuccessfulConfirmationAttemptCount);
	}

	public static String extract(final ControlComponenthlVCCRequestPayload controlComponenthlVCCRequestPayload) {
		checkNotNull(controlComponenthlVCCRequestPayload);

		final ControlComponenthlVCCPayload controlComponenthlVCCPayload = controlComponenthlVCCRequestPayload.controlComponenthlVCCPayloads().get(0);
		final ConfirmationKey confirmationKey = controlComponenthlVCCPayload.getConfirmationKey();
		final String unsuccessfulConfirmationAttemptCount = String.valueOf(controlComponenthlVCCPayload.getUnsuccessfulConfirmationAttemptCount());
		final ContextIds contextIds = confirmationKey.contextIds();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		return String.join("-", electionEventId, verificationCardSetId, verificationCardId, unsuccessfulConfirmationAttemptCount);
	}

	public static String extract(final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload) {
		checkNotNull(controlComponentlVCCSharePayload);

		final String electionEventId = controlComponentlVCCSharePayload.getElectionEventId();
		final String verificationCardSetId = controlComponentlVCCSharePayload.getVerificationCardSetId();
		final String verificationCardId = controlComponentlVCCSharePayload.getVerificationCardId();

		return String.join("-", electionEventId, verificationCardSetId, verificationCardId);
	}

	public static String extract(final ControlComponentPublicKeysPayload controlComponentPublicKeysPayload) {
		checkNotNull(controlComponentPublicKeysPayload);

		return controlComponentPublicKeysPayload.getElectionEventId();
	}

	public static String extract(final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload) {
		checkNotNull(controlComponentCodeSharesPayload);

		final String electionEventId = controlComponentCodeSharesPayload.getElectionEventId();
		final String verificationCardSetId = controlComponentCodeSharesPayload.getVerificationCardSetId();
		final int chunkId = controlComponentCodeSharesPayload.getChunkId();

		return String.join("-", electionEventId, verificationCardSetId, String.valueOf(chunkId));
	}

	public static String extract(final MixDecryptOnlineResponsePayload mixDecryptOnlineResponsePayload) {
		checkNotNull(mixDecryptOnlineResponsePayload);

		final ControlComponentBallotBoxPayload controlComponentBallotBoxPayload = mixDecryptOnlineResponsePayload.controlComponentBallotBoxPayload();
		final String electionEventId = controlComponentBallotBoxPayload.getElectionEventId();
		final String ballotBoxId = controlComponentBallotBoxPayload.getBallotBoxId();

		return String.join("-", electionEventId, ballotBoxId);
	}

	public static String extract(final ControlComponenthlVCCPayload controlComponenthlVCCPayload) {
		checkNotNull(controlComponenthlVCCPayload);

		final ContextIds contextIds = controlComponenthlVCCPayload.getConfirmationKey().contextIds();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final String hashLongVoteCastCodeShare = controlComponenthlVCCPayload.getHashLongVoteCastCodeShare();
		final String unsuccessfulConfirmationAttemptCount = String.valueOf(controlComponenthlVCCPayload.getUnsuccessfulConfirmationAttemptCount());

		return String.join("-", electionEventId, verificationCardSetId, verificationCardId, hashLongVoteCastCodeShare,
				unsuccessfulConfirmationAttemptCount);
	}
}

