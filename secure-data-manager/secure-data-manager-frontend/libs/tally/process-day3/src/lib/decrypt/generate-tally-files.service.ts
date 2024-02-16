/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
	providedIn: 'root',
})
export class GenerateTallyFilesService {
	private url = 'sdm-tally/generate-tally-files';

	constructor(private http: HttpClient) {
	}

	generateTallyFiles(): void {
		this.http.post(this.url, null).subscribe();
	}
}
