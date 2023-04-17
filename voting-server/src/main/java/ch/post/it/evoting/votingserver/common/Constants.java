/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.common;

/**
 * Class for holding constants used in the rest web services.
 */
public final class Constants {

	public static final String PARAMETER_VALUE_VERSION = "version";

	public static final String PARAMETER_VALUE_TENANT_ID = "tenantId";

	public static final String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	public static final String PARAMETER_VALUE_BALLOT_ID = "ballotId";

	public static final String PARAMETER_X_FORWARDED_FOR = "X-Forwarded-For";

	public static final String PARAMETER_VALUE_BALLOT_BOX_ID = "ballotBoxId";

	public static final String PARAMETER_VALUE_VERIFICATION_CARD_SET_ID = "verificationCardSetId";

	public static final String PARAMETER_VALUE_VERIFICATION_CARD_ID = "verificationCardId";

	public static final String PARAMETER_VALUE_CREDENTIAL_ID = "credentialId";

	public static final String VERIFICATION_CARD_ID = "verificationCardId";

	public static final String PARTIAL_VERIFICATION_CARD_ID = "partialVerificationCardId";

	public static final String PARAMETER_VALUE_CHUNK_ID = "chunkId";

	public static final String PARAMETER_VALUE_CHUNK_COUNT = "chunkCount";

	public static final String VOTING_CARD_ID = "votingCardId";

	// Avoid instantiation.
	private Constants() {
	}
}
