/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class UploadService {
	private url = '/sdm-online/upload';

  constructor(private httpClient: HttpClient) {}

  upload(day: number): void {
    this.httpClient.post(this.url, day).subscribe();
  }
}
