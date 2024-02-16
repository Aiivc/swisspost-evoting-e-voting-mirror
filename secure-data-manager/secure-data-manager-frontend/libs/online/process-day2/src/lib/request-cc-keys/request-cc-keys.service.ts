/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class RequestCcKeysService {
	private url = '/sdm-online/request-cc-keys';

  constructor(private httpClient: HttpClient) {}

  requestCcKeys(): void {
    this.httpClient.post(this.url, null).subscribe();
  }
}
