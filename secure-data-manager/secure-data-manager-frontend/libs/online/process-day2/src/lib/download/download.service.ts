/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class DownloadService {
	private url = '/sdm-online/download';

  constructor(private httpClient: HttpClient) {}

  download(): void {
    this.httpClient.post(this.url, null).subscribe();
  }
}
