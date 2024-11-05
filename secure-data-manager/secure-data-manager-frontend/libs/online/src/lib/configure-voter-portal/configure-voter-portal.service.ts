/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {environment} from "@sdm/shared-ui-config";
import {Observable} from "rxjs";
import {VoterPortalSdmConfig} from "@sdm/shared-util-types";

@Injectable({
	providedIn: 'root',
})
export class ConfigureVoterPortalService {
	private url = `${environment.backendPath}/sdm-online/configure-voter-portal`;

	constructor(private httpClient: HttpClient) {
	}

	configureVoterPortal(voterPortalSdmConfig: VoterPortalSdmConfig): void {
		this.httpClient.post(this.url, voterPortalSdmConfig).subscribe();
	}

	getConfiguration(): Observable<VoterPortalSdmConfig> {
		return this.httpClient.get<VoterPortalSdmConfig>(this.url);
	}

	getVoterPortalUrl(): Observable<string> {
		return this.httpClient.get<string>(`${this.url}/voter-portal-url`);
	}
}
