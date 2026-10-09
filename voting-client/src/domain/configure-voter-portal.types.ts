/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/**
 * @property {string} electionEventId - the election event id.
 * @property {string} config - the voter portal config json.
 * @property {string} favicon - the voter portal favicon.
 * @property {string} logo - the voter portal logo.
 * @property {number} votingServerTime - the voting server time.
 */
export interface ConfigureVoterPortalResponsePayload {
	electionEventId: string;
	config: string;
	favicon: string;
	logo: string;
	votingServerTime: number;
}

/**
 * Shape of the decoded Voter Portal configuration object returned by the worker.
 * Only the fields accessed by OnlineVotingApi are listed here;
 * the full config is passed through to the Voter Portal as-is.
 */
export interface VoterPortalConfig {
	electionEventId: string;
	extendedAuthenticationFactorType: string;
	eGovTokenRedirectUrl?: string;
	[key: string]: unknown;
}
