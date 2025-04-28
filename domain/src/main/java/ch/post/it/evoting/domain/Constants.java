/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain;

public final class Constants {

	// Voting Phase
	public static final int MAX_AUTHENTICATION_ATTEMPTS = 5;
	public static final int MAX_CONFIRMATION_ATTEMPTS = 5;

	// Dispute Resolver
	public static final String CONTROL_COMPONENT_EXTRACTED_ELECTION_EVENT_PAYLOAD_NAME_FORMAT = "controlComponentExtractedElectionEventPayload.%s.json";
	public static final String CONTROL_COMPONENT_EXTRACTED_CONFIRMED_VERIFICATION_CARDS_PAYLOAD_NAME_FORMAT = "controlComponentExtractedConfirmedVerificationCardsPayload.%s.json";

	private Constants() {
		// Avoid instantiation.
	}
}