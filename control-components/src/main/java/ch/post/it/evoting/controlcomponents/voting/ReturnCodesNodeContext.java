/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

public record ReturnCodesNodeContext(int nodeId, String electionEventId, String verificationCardSetId, GqGroup encryptionGroup) {

	public ReturnCodesNodeContext {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(encryptionGroup);
	}

}
