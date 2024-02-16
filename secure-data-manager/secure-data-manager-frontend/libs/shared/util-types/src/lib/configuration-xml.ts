/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

export interface AdminBoard {
	adminBoardDescription: string;
	adminBoardIdentification: string;
	adminBoardName: string;
	adminBoardThresholdValue: number;
	adminBoardMembers: {
		adminBoardMemberName: string[]
	}
	contestDate: Date;
	descriptions: { [language: string]: string };
}

export interface Contest {
	contestIdentification: string;
	contestDate: Date;
	adminBoard: AdminBoard;
	evotingFromDate: Date;
	evotingToDate: Date;
	extendedAuthenticationKeys: {
		keyName: string[];
	}
}

export interface ConfigurationXml {
	contest: Contest;
	header: {
		voterTotal: number;
	}
}


