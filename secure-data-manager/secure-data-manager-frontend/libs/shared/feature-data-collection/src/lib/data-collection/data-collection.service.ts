/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from "rxjs";
import {DatasetInfo} from "@sdm/shared-util-types";
import {environment} from '@sdm/shared-ui-config';

@Injectable({
  providedIn: 'root',
})
export class DataCollectionService {
	private url = `${environment.backendPath}/sdm-shared/data-collect`;

  constructor(private httpClient: HttpClient) {}

  getDatasetFilenameList(): Observable<DatasetInfo> {
    return this.httpClient.get<DatasetInfo>(this.url);
  }

  collect(): void {
    this.httpClient.post(this.url, null).subscribe();
  }
}
