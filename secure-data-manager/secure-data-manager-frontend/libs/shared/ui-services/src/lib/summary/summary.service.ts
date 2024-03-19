/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { Injectable } from '@angular/core';
import { environment } from '@sdm/shared-ui-config';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ContestSummary } from '@sdm/shared-util-types';

@Injectable({
  providedIn: 'root',
})
export class SummaryService {
  constructor(private httpClient: HttpClient) {}

  getSummary(): Observable<ContestSummary> {
    return this.httpClient.get<ContestSummary>(
      `${environment.backendPath}/sdm-shared/summary`,
    );
  }
}
