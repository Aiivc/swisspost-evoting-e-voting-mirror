/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecryptEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToMixDecrypt;

/**
 * The Interface BallotBoxMixDecryptProxy.
 */
public interface BallotBoxMixDecryptProxy {

	MixDecryptEntitiesResponse mixDecryptBallotBoxes(String electionEventId, EntitiesToMixDecrypt entitiesToMixDecrypt);

}
