/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {ConfigurationXml} from '@sdm/shared-util-types';
import {Observable} from 'rxjs';

@Injectable({
	providedIn: 'root',
})
export class PreConfigureService {
	private url = '/sdm-setup/pre-configure';

	constructor(private httpClient: HttpClient) {}
  
	getConfiguration(): Observable<ConfigurationXml> {
	  return this.httpClient.get<ConfigurationXml>(this.url);
	}
  
	preConfigureElectionEvent(seed: string): void {
	  this.httpClient.post(this.url, seed).subscribe();
	}
}
