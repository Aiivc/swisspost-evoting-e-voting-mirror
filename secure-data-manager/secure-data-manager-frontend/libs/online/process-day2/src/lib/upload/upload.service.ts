/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {environment} from "@sdm/shared-ui-config";

@Injectable({
	providedIn: 'root',
})
export class UploadService {
	private url = `${environment.backendPath}/sdm-online/upload`;

	constructor(private httpClient: HttpClient) {
	}

	upload(day: number): void {
		this.httpClient.post(this.url, day).subscribe();
	}
}
