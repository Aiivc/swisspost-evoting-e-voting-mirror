/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.messaging;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.domain.ContextIdExtractor;
import ch.post.it.evoting.domain.configuration.SetupComponentPublicKeysResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.SetupComponentLVCCAllowListPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineResponsePayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCRequestPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.domain.voting.sendvote.CombinedControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentLCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting.EncryptedLongReturnCodeSharesService;
import ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting.KeyGenerationService;
import ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting.LongVoteCastReturnCodesAllowListService;
import ch.post.it.evoting.votingserver.orchestrator.tally.MixDecryptOnlineService;
import ch.post.it.evoting.votingserver.processor.SetupComponentPublicKeysService;
import ch.post.it.evoting.votingserver.processor.voting.confirmvote.VoteCastReturnCodeService;
import ch.post.it.evoting.votingserver.processor.voting.sendvote.ChoiceReturnCodesService;

@Configuration
public class MessageHandlerConfiguration {

	private final KeyGenerationService keyGenerationService;
	private final MixDecryptOnlineService mixDecryptOnlineService;
	private final ChoiceReturnCodesService choiceReturnCodesService;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService;
	private final LongVoteCastReturnCodesAllowListService longVoteCastReturnCodesAllowListService;
	private final VoteCastReturnCodeService voteCastReturnCodeService;

	public MessageHandlerConfiguration(
			final KeyGenerationService keyGenerationService,
			final MixDecryptOnlineService mixDecryptOnlineService,
			final ChoiceReturnCodesService choiceReturnCodesService,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService,
			final LongVoteCastReturnCodesAllowListService longVoteCastReturnCodesAllowListService,
			final VoteCastReturnCodeService voteCastReturnCodeService) {
		this.keyGenerationService = keyGenerationService;
		this.mixDecryptOnlineService = mixDecryptOnlineService;
		this.choiceReturnCodesService = choiceReturnCodesService;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.encryptedLongReturnCodeSharesService = encryptedLongReturnCodeSharesService;
		this.longVoteCastReturnCodesAllowListService = longVoteCastReturnCodesAllowListService;
		this.voteCastReturnCodeService = voteCastReturnCodeService;
	}

	@Bean
	public List<MessageHandler.Configuration<?, ?>> messageHandlerConfigurations() {
		return List.of(
				keyGenerationConfiguration(),
				controlComponentMixDecOnline(),
				genEncLongCodeSharesConfiguration(),
				setupComponentLVCCAllowListConfiguration(),
				controlComponentLCCSharePayloadConfiguration(),
				controlComponentPartialDecryptPayloadConfiguration(),
				setupComponentPublicKeysResponsePayloadConfiguration(),
				controlComponenthlVCCPayloadConfiguration(),
				controlComponentlVCCSharePayloadConfiguration()
		);
	}

	private MessageHandler.Configuration<ControlComponenthlVCCRequestPayload, ControlComponentlVCCSharePayload> controlComponentlVCCSharePayloadConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH,
				ControlComponenthlVCCRequestPayload.class,
				ContextIdExtractor::extract,
				true,
				ControlComponentlVCCSharePayload.class,
				voteCastReturnCodeService::extractMessageData,
				voteCastReturnCodeService::onControlComponentlVCCSharePayloadResponse,
				voteCastReturnCodeService::deserializeControlComponentLVCCSharePayload,
				true);
	}

	private MessageHandler.Configuration<VotingServerConfirmPayload, ControlComponenthlVCCPayload> controlComponenthlVCCPayloadConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH,
				VotingServerConfirmPayload.class,
				ContextIdExtractor::extract,
				true,
				ControlComponenthlVCCPayload.class,
				voteCastReturnCodeService::extractMessageData,
				voteCastReturnCodeService::onControlComponenthlVCCPayload,
				voteCastReturnCodeService::deserializeControlComponenthlVCCPayload,
				true);
	}

	private MessageHandler.Configuration<SetupComponentPublicKeysPayload, SetupComponentPublicKeysResponsePayload> setupComponentPublicKeysResponsePayloadConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.CONFIGURATION_SETUP_COMPONENT_PUBLIC_KEYS,
				SetupComponentPublicKeysPayload.class,
				ContextIdExtractor::extract,
				true,
				SetupComponentPublicKeysResponsePayload.class,
				setupComponentPublicKeysService::extractMessageData,
				setupComponentPublicKeysService::onResponse,
				setupComponentPublicKeysService::deserialize,
				true);
	}

	private MessageHandler.Configuration<CombinedControlComponentPartialDecryptPayload, ControlComponentLCCSharePayload> controlComponentLCCSharePayloadConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.VOTING_RETURN_CODES_CREATE_LCC_SHARE,
				CombinedControlComponentPartialDecryptPayload.class,
				ContextIdExtractor::extract,
				true,
				ControlComponentLCCSharePayload.class,
				choiceReturnCodesService::getMessageData,
				choiceReturnCodesService::onLongChoiceReturnCodesSharesResponse,
				choiceReturnCodesService::deserializeLCCSharePayload,
				true);
	}

	private MessageHandler.Configuration<VotingServerEncryptedVotePayload, ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloadConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC,
				VotingServerEncryptedVotePayload.class,
				ContextIdExtractor::extract,
				true,
				ControlComponentPartialDecryptPayload.class,
				choiceReturnCodesService::getMessageData,
				choiceReturnCodesService::onPartiallyDecryptPccResponse,
				choiceReturnCodesService::deserializePartialDecryptPayload,
				true);
	}

	private MessageHandler.Configuration<ElectionEventContextPayload, ControlComponentPublicKeysPayload> keyGenerationConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.CONFIGURATION_RETURN_CODES_GEN_KEYS_CCR,
				ElectionEventContextPayload.class,
				ContextIdExtractor::extract,
				true,
				ControlComponentPublicKeysPayload.class,
				keyGenerationService::extractMessageData,
				keyGenerationService::onResponse,
				keyGenerationService::deserialize,
				true);
	}

	private MessageHandler.Configuration<MixDecryptOnlineRequestPayload, MixDecryptOnlineResponsePayload> controlComponentMixDecOnline() {
		return new MessageHandler.Configuration<>(
				Context.MIXING_TALLY_MIX_DEC_ONLINE,
				MixDecryptOnlineRequestPayload.class,
				ContextIdExtractor::extract,
				false,
				MixDecryptOnlineResponsePayload.class,
				mixDecryptOnlineService::extractMessageData,
				mixDecryptOnlineService::onResponse,
				mixDecryptOnlineService::deserialize,
				false);
	}

	private MessageHandler.Configuration<SetupComponentVerificationDataPayload, ControlComponentCodeSharesPayload> genEncLongCodeSharesConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.CONFIGURATION_RETURN_CODES_GEN_ENC_LONG_CODE_SHARES,
				SetupComponentVerificationDataPayload.class,
				ContextIdExtractor::extract,
				true,
				ControlComponentCodeSharesPayload.class,
				encryptedLongReturnCodeSharesService::extractMessageData,
				encryptedLongReturnCodeSharesService::onResponse,
				encryptedLongReturnCodeSharesService::deserialize,
				false);
	}

	private MessageHandler.Configuration<SetupComponentLVCCAllowListPayload, LongVoteCastReturnCodesAllowListResponsePayload> setupComponentLVCCAllowListConfiguration() {
		return new MessageHandler.Configuration<>(
				Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST,
				SetupComponentLVCCAllowListPayload.class,
				ContextIdExtractor::extract,
				true,
				LongVoteCastReturnCodesAllowListResponsePayload.class,
				longVoteCastReturnCodesAllowListService::extractMessageData,
				longVoteCastReturnCodesAllowListService::onResponse,
				longVoteCastReturnCodesAllowListService::deserializePayload,
				true);
	}
}
