/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.voting.confirmvote;

import static ch.post.it.evoting.controlcomponents.returncodes.service.CreateLVCCShareService.CreateLVCCShareOutput;

import java.security.KeyManagementException;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ControlComponentContext;
import ch.post.it.evoting.controlcomponents.returncodes.domain.LongVoteCastReturnCodesShareExponentiationProof;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesMessage;
import ch.post.it.evoting.controlcomponents.returncodes.domain.ReturnCodesMessageFactory;
import ch.post.it.evoting.controlcomponents.returncodes.service.CreateLVCCShareService;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.domain.cryptoadapters.CryptoAdapters;
import ch.post.it.evoting.domain.returncodes.ConfirmationKey;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.LongVoteCastReturnCodesShare;

@Service
public class LVCCShareService {

	private static final org.apache.logging.log4j.Logger SECURE_LOGGER = LogManager.getLogger("SecureLog");

	private final KeysManager keysManager;
	private final CreateLVCCShareService createLVCCShareService;
	private final ReturnCodesMessageFactory returnCodesMessageFactory;

	@Value("${nodeID}")
	private int nodeId;

	public LVCCShareService(
			final KeysManager keysManager,
			final CreateLVCCShareService createLVCCShareService,
			final ReturnCodesMessageFactory returnCodesMessageFactory) {
		this.keysManager = keysManager;
		this.createLVCCShareService = createLVCCShareService;
		this.returnCodesMessageFactory = returnCodesMessageFactory;
	}

	LongVoteCastReturnCodesShare computeLVCCShares(final ConfirmationKey confirmationKey, final String requestId) throws KeyManagementException {

		final ContextIds contextIds = confirmationKey.getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		final ElGamalPrivateKey ccrjReturnCodesGenerationSecretKey = keysManager.getCcrjReturnCodesGenerationSecretKey(electionEventId,
				verificationCardSetId);
		final ZqElement secretKey = CryptoAdapters.convert(ccrjReturnCodesGenerationSecretKey.getKeys().get(0));

		final ControlComponentContext context = new ControlComponentContext(electionEventId, verificationCardSetId,
				String.valueOf(nodeId));

		// Long Vote Cast Return Code share computation.
		final CreateLVCCShareOutput createLVCCShareOutput = createLVCCShareService.createLVCCShare(confirmationKey.getElement(), secretKey,
				verificationCardId, electionEventId);

		// Create Secure log message.
		final LongVoteCastReturnCodesShareExponentiationProof exponentiationProof = new LongVoteCastReturnCodesShareExponentiationProof(
				contextIds.getVerificationCardId(), createLVCCShareOutput.getConfirmationAttempts(),
				createLVCCShareOutput.getHashedSquaredConfirmationKey(), createLVCCShareOutput.getLongVoteCastReturnCodeShare(),
				createLVCCShareOutput.getExponentiationProof());

		final ReturnCodesMessage returnCodesMessage = returnCodesMessageFactory
				.buildLongVoteCastReturnCodesShareExponentiationProofLogMessage(context, exponentiationProof);
		SECURE_LOGGER.info(returnCodesMessage);

		return new LongVoteCastReturnCodesShare(UUID.randomUUID(), electionEventId, verificationCardSetId, verificationCardId, requestId, nodeId,
				createLVCCShareOutput.getLongVoteCastReturnCodeShare(), createLVCCShareOutput.getVoterVoteCastReturnCodeGenerationPublicKey(),
				createLVCCShareOutput.getExponentiationProof());
	}

}
