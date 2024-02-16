/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {TestBed} from '@angular/core/testing';

import {UploadPreConfigurationService} from './upload-pre-configuration.service';
import {MockProvider} from 'ng-mocks';
import {HttpClient} from "@angular/common/http";

describe('ConfigurationUploadService', () => {
	let service: UploadPreConfigurationService;

	beforeEach(() => {
		TestBed.configureTestingModule({
			providers: [MockProvider(HttpClient)],
		});
		service = TestBed.inject(UploadPreConfigurationService);
	});

	it('should be created', () => {
		expect(service).toBeTruthy();
	});
});
