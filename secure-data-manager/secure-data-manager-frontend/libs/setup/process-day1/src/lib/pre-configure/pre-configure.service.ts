/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ConfigurationXml } from '@sdm/shared-util-types';
import { mergeMap, Observable } from 'rxjs';
import {environment} from "@sdm/shared-ui-config";

@Injectable({
  providedIn: 'root',
})
export class PreConfigureService {
	private url = `${environment.backendPath}/sdm-setup/pre-configure`;

  constructor(private httpClient: HttpClient) {}

  upload(configurationFile: File): Observable<ConfigurationXml> {
    const formData = new FormData();
    formData.append('file', configurationFile);

    return this.httpClient
      .post(`${this.url}/upload`, formData)
      .pipe(mergeMap(() => this.getConfiguration()));
  }

  getConfiguration(): Observable<ConfigurationXml> {
    return this.httpClient.get<ConfigurationXml>(this.url);
  }

  preConfigureElectionEvent(seed: string): void {
    this.httpClient.post(this.url, seed).subscribe();
  }
}
