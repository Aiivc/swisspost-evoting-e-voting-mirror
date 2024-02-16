/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class ComputeService {
	private url = '/sdm-online/compute';

  constructor(private httpClient: HttpClient) {}

  compute(): void {
    this.httpClient.post(this.url, {}).subscribe();
  }
}
