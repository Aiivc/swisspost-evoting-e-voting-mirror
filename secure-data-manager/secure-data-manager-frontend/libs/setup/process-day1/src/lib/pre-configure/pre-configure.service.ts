/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ContestSummary } from '@sdm/shared-util-types';
import { filter, mergeMap, Observable, throwIfEmpty } from 'rxjs';
import { environment } from '@sdm/shared-ui-config';

@Injectable({
  providedIn: 'root',
})
export class PreConfigureService {
  private url = `${environment.backendPath}/sdm-setup/pre-configure`;

  constructor(private httpClient: HttpClient) {}

  upload(configurationFile: File): Observable<ContestSummary> {
    const formData = new FormData();
    formData.append('file', configurationFile);

    return this.httpClient.post<boolean>(`${this.url}/upload`, formData).pipe(
      filter((isUploadValid) => isUploadValid),
      throwIfEmpty(() => new Error()),
      mergeMap(() => this.getContestSummary()),
    );
  }

  getContestSummary(): Observable<ContestSummary> {
    return this.httpClient.get<ContestSummary>(this.url);
  }

  preConfigureElectionEvent(): void {
    this.httpClient.post(this.url, null).subscribe();
  }
}
