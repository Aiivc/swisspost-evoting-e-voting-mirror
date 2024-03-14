/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
export interface SettingsApi {
	getSettingsList: () => Settings[];
	saveSettings: (settings: Settings) => void;
}

declare global {
	interface Window {
		SettingsApi: SettingsApi;
	}
}

export interface Settings {
	id: number;
	alias: string;
	mode: string;
	onlineHost: string;
	twoWaySSLLocation: string;
	twoWaySSLPwdLocation: string;
	workspaceFolder: string;
	outputFolder: string;
	exportPwd: string;
	verifierDatasetPwd: string;
	databasePwd: string;
	choiceCodeGenerationChunkSize: number;
	directTrustLocation: string;
	directTrustPwdLocation: string;
}