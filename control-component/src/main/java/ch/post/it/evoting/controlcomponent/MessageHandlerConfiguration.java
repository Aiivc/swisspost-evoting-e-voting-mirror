/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ch.post.it.evoting.controlcomponent.commandmessaging.Context;
import ch.post.it.evoting.controlcomponent.process.configuration.generatecckeys.GenerateCcKeysProcessor;
import ch.post.it.evoting.controlcomponent.process.configuration.generateenclongcodeshares.GenerateEncryptedLongReturnCodeSharesProcessor;
import ch.post.it.evoting.controlcomponent.process.configuration.upload.UploadLongVoteCastReturnCodesAllowListProcessor;
import ch.post.it.evoting.controlcomponent.process.configuration.upload.UploadSetupComponentPublicKeysProcessor;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.GetMixnetInitialCiphertextsProcessor;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixDecryptProcessor;
import ch.post.it.evoting.controlcomponent.process.voting.confirmvote.LongVoteCastReturnCodesShareHashProcessor;
import ch.post.it.evoting.controlcomponent.process.voting.confirmvote.LongVoteCastReturnCodesShareVerifyProcessor;
import ch.post.it.evoting.controlcomponent.process.voting.sendvote.LongChoiceReturnCodesShareProcessor;
import ch.post.it.evoting.controlcomponent.process.voting.sendvote.PartialDecryptProcessor;
import ch.post.it.evoting.domain.ContextIdExtractor;
import ch.post.it.evoting.domain.configuration.SetupComponentPublicKeysResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.SetupComponentLVCCAllowListPayload;
import ch.post.it.evoting.domain.tally.GetMixnetInitialCiphertextsRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineResponsePayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCRequestPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.domain.voting.sendvote.CombinedControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentlCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;

@Configuration
public class MessageHandlerConfiguration {

	private final LongChoiceReturnCodesShareProcessor longChoiceReturnCodesShareProcessor;
	private final GenerateCcKeysProcessor generateCcKeysProcessor;
	private final PartialDecryptProcessor partialDecryptProcessor;
	private final MixDecryptProcessor mixDecryptProcessor;
	private final GenerateEncryptedLongReturnCodeSharesProcessor generateEncryptedLongReturnCodeSharesProcessor;
	private final UploadSetupComponentPublicKeysProcessor uploadSetupComponentPublicKeysProcessor;
	private final GetMixnetInitialCiphertextsProcessor getMixnetInitialCiphertextsProcessor;
	private final UploadLongVoteCastReturnCodesAllowListProcessor uploadLongVoteCastReturnCodesAllowListProcessor;
	private final LongVoteCastReturnCodesShareHashProcessor longVoteCastReturnCodesShareHashProcessor;
	private final LongVoteCastReturnCodesShareVerifyProcessor longVoteCastReturnCodesShareVerifyProcessor;

	public MessageHandlerConfiguration(
			final LongChoiceReturnCodesShareProcessor longChoiceReturnCodesShareProcessor,
			final GenerateCcKeysProcessor generateCcKeysProcessor,
			final PartialDecryptProcessor partialDecryptProcessor,
			final MixDecryptProcessor mixDecryptProcessor,
			final GenerateEncryptedLongReturnCodeSharesProcessor generateEncryptedLongReturnCodeSharesProcessor,
			final UploadSetupComponentPublicKeysProcessor uploadSetupComponentPublicKeysProcessor,
			final GetMixnetInitialCiphertextsProcessor getMixnetInitialCiphertextsProcessor,
			final UploadLongVoteCastReturnCodesAllowListProcessor uploadLongVoteCastReturnCodesAllowListProcessor,
			final LongVoteCastReturnCodesShareHashProcessor longVoteCastReturnCodesShareHashProcessor,
			final LongVoteCastReturnCodesShareVerifyProcessor longVoteCastReturnCodesShareVerifyProcessor) {
		this.longChoiceReturnCodesShareProcessor = longChoiceReturnCodesShareProcessor;
		this.generateCcKeysProcessor = generateCcKeysProcessor;
		this.partialDecryptProcessor = partialDecryptProcessor;
		this.mixDecryptProcessor = mixDecryptProcessor;
		this.generateEncryptedLongReturnCodeSharesProcessor = generateEncryptedLongReturnCodeSharesProcessor;
		this.uploadSetupComponentPublicKeysProcessor = uploadSetupComponentPublicKeysProcessor;
		this.getMixnetInitialCiphertextsProcessor = getMixnetInitialCiphertextsProcessor;
		this.uploadLongVoteCastReturnCodesAllowListProcessor = uploadLongVoteCastReturnCodesAllowListProcessor;
		this.longVoteCastReturnCodesShareHashProcessor = longVoteCastReturnCodesShareHashProcessor;
		this.longVoteCastReturnCodesShareVerifyProcessor = longVoteCastReturnCodesShareVerifyProcessor;
	}

	@Bean
	@SuppressWarnings("java:S1452") // The usage of generic wildcard types is the chosen design in this particular case.
	public List<MessageHandler.Configuration<?, ?>> messageConsumerConfigurations() {
		return List.of(
				mixDecryptConfiguration(),
				generateCcKeysConfiguration(),
				partialDecryptConfiguration(),
				longChoiceReturnCodesShareConfiguration(),
				getMixnetInitialCiphertextsConfiguration(),
				uploadSetupComponentPublicKeysConfiguration(),
				longVoteCastReturnCodesShareHashConfiguration(),
				longVoteCastReturnCodesShareVerifyConfiguration(),
				generateEncryptedLongReturnCodeSharesConfiguration(),
				uploadLongVoteCastReturnCodesAllowListConfiguration()
		);
	}

	private MessageHandler.Configuration<ControlComponenthlVCCRequestPayload, ControlComponentlVCCSharePayload> longVoteCastReturnCodesShareVerifyConfiguration() {
		return new MessageHandler.Configuration<>(
				ControlComponenthlVCCRequestPayload.class,
				longVoteCastReturnCodesShareVerifyProcessor::verifyPayloadSignature,
				Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH,
				longVoteCastReturnCodesShareVerifyProcessor::onRequest,
				ContextIdExtractor::extract,
				longVoteCastReturnCodesShareVerifyProcessor::deserializeRequest,
				ControlComponentlVCCSharePayload.class,
				longVoteCastReturnCodesShareVerifyProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<VotingServerConfirmPayload, ControlComponenthlVCCSharePayload> longVoteCastReturnCodesShareHashConfiguration() {
		return new MessageHandler.Configuration<>(
				VotingServerConfirmPayload.class,
				longVoteCastReturnCodesShareHashProcessor::verifyPayloadSignature,
				Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH,
				longVoteCastReturnCodesShareHashProcessor::onRequest,
				ContextIdExtractor::extract,
				longVoteCastReturnCodesShareHashProcessor::deserializeRequest,
				ControlComponenthlVCCSharePayload.class,
				longVoteCastReturnCodesShareHashProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<SetupComponentPublicKeysPayload, SetupComponentPublicKeysResponsePayload> uploadSetupComponentPublicKeysConfiguration() {
		return new MessageHandler.Configuration<>(
				SetupComponentPublicKeysPayload.class,
				uploadSetupComponentPublicKeysProcessor::verifyPayloadSignature,
				Context.CONFIGURATION_SETUP_COMPONENT_PUBLIC_KEYS,
				uploadSetupComponentPublicKeysProcessor::onRequest,
				ContextIdExtractor::extract,
				uploadSetupComponentPublicKeysProcessor::deserializeRequest,
				SetupComponentPublicKeysResponsePayload.class,
				uploadSetupComponentPublicKeysProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<CombinedControlComponentPartialDecryptPayload, ControlComponentlCCSharePayload> longChoiceReturnCodesShareConfiguration() {
		return new MessageHandler.Configuration<>(
				CombinedControlComponentPartialDecryptPayload.class,
				longChoiceReturnCodesShareProcessor::verifyPayload,
				Context.VOTING_RETURN_CODES_CREATE_LCC_SHARE,
				longChoiceReturnCodesShareProcessor::onRequest,
				ContextIdExtractor::extract,
				longChoiceReturnCodesShareProcessor::deserializeRequest,
				ControlComponentlCCSharePayload.class,
				longChoiceReturnCodesShareProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<VotingServerEncryptedVotePayload, ControlComponentPartialDecryptPayload> partialDecryptConfiguration() {
		return new MessageHandler.Configuration<>(
				VotingServerEncryptedVotePayload.class,
				partialDecryptProcessor::verifyPayload,
				Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC,
				partialDecryptProcessor::onRequest,
				ContextIdExtractor::extract,
				partialDecryptProcessor::deserializeRequest,
				ControlComponentPartialDecryptPayload.class,
				partialDecryptProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<MixDecryptOnlineRequestPayload, MixDecryptOnlineResponsePayload> mixDecryptConfiguration() {
		return new MessageHandler.Configuration<>(
				MixDecryptOnlineRequestPayload.class,
				mixDecryptProcessor::verifySignature,
				Context.MIXING_TALLY_MIX_DEC_ONLINE,
				mixDecryptProcessor::preValidateRequest,
				mixDecryptProcessor::onRequest,
				ContextIdExtractor::extract,
				mixDecryptProcessor::deserializeRequest,
				MixDecryptOnlineResponsePayload.class,
				mixDecryptProcessor::serializeResponse,
				mixDecryptProcessor.getTransactionTimeout());
	}

	private MessageHandler.Configuration<ElectionEventContextPayload, ControlComponentPublicKeysPayload> generateCcKeysConfiguration() {
		return new MessageHandler.Configuration<>(
				ElectionEventContextPayload.class,
				generateCcKeysProcessor::verifyPayloadSignature,
				Context.CONFIGURATION_RETURN_CODES_GEN_KEYS_CCR,
				generateCcKeysProcessor::onRequest,
				ContextIdExtractor::extract,
				generateCcKeysProcessor::deserializeRequest,
				ControlComponentPublicKeysPayload.class,
				generateCcKeysProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<SetupComponentVerificationDataPayload, ControlComponentCodeSharesPayload> generateEncryptedLongReturnCodeSharesConfiguration() {
		return new MessageHandler.Configuration<>(
				SetupComponentVerificationDataPayload.class,
				generateEncryptedLongReturnCodeSharesProcessor::validateSignature,
				Context.CONFIGURATION_RETURN_CODES_GEN_ENC_LONG_CODE_SHARES,
				generateEncryptedLongReturnCodeSharesProcessor::onRequest,
				ContextIdExtractor::extract,
				generateEncryptedLongReturnCodeSharesProcessor::deserializeRequest,
				ControlComponentCodeSharesPayload.class,
				generateEncryptedLongReturnCodeSharesProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<SetupComponentLVCCAllowListPayload, LongVoteCastReturnCodesAllowListResponsePayload> uploadLongVoteCastReturnCodesAllowListConfiguration() {
		return new MessageHandler.Configuration<>(
				SetupComponentLVCCAllowListPayload.class,
				uploadLongVoteCastReturnCodesAllowListProcessor::verifyPayloadSignature,
				Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST,
				uploadLongVoteCastReturnCodesAllowListProcessor::onRequest,
				ContextIdExtractor::extract,
				uploadLongVoteCastReturnCodesAllowListProcessor::deserializeRequest,
				LongVoteCastReturnCodesAllowListResponsePayload.class,
				uploadLongVoteCastReturnCodesAllowListProcessor::serializeResponse);
	}

	private MessageHandler.Configuration<GetMixnetInitialCiphertextsRequestPayload, ControlComponentVotesHashPayload> getMixnetInitialCiphertextsConfiguration() {
		return new MessageHandler.Configuration<>(
				GetMixnetInitialCiphertextsRequestPayload.class,
				getMixnetInitialCiphertextsProcessor::verifyRequestSignature,
				Context.MIXING_TALLY_GET_MIXNET_INITIAL_CIPHERTEXTS,
				getMixnetInitialCiphertextsProcessor::onRequest,
				ContextIdExtractor::extract,
				getMixnetInitialCiphertextsProcessor::deserializeRequest,
				ControlComponentVotesHashPayload.class,
				getMixnetInitialCiphertextsProcessor::serializeResponse);
	}

}
