/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.domain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class ReturnCodesMessageFactory {

	private final ObjectMapper mapper;

	@Autowired
	public ReturnCodesMessageFactory(final ObjectMapper mapper) {
		this.mapper = mapper;
	}

	public ReturnCodesMessage buildLongChoiceReturnCodesShareExponentiationProofLogMessage(final ControlComponentContext context,
			final LongChoiceReturnCodesShareExponentiationProof exponentiationProof) {
		return new ReturnCodesMessage(mapper, new LongChoiceReturnCodesShareExponentiationProofLog(context, exponentiationProof));
	}

	public ReturnCodesMessage buildLongVoteCastReturnCodesShareExponentiationProofLogMessage(final ControlComponentContext context,
			final LongVoteCastReturnCodesShareExponentiationProof exponentiationProof) {

		return new ReturnCodesMessage(mapper, new LongVoteCastReturnCodesShareExponentiationProofLog(context, exponentiationProof));
	}

	public ReturnCodesMessage buildEncryptedConfirmationKeyExponentiationLogMessage(final ControlComponentContext context, final String verificationCardId) {
		return new ReturnCodesMessage(mapper, new EncryptedConfirmationKeyExponentiationLog(context, verificationCardId));
	}

	public ReturnCodesMessage buildEncryptedPartialChoiceReturnCodeExponentiationLogMessage(final ControlComponentContext context,
			final String verificationCardId) {
		return new ReturnCodesMessage(mapper, new EncryptedPartialChoiceReturnCodeExponentiationLog(context, verificationCardId));
	}

}
