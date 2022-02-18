/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.electioninformation.services.domain.model.content;

public class DynamicElectionInformationContentFactory {
	public ElectionInformationContentDynamic aNew(final String json) {
		return new ElectionInformationContentDynamic(json);
	}
}
