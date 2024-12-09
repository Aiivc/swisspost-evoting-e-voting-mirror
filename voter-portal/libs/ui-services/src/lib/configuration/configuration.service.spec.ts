/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {TestBed} from '@angular/core/testing';

import {ConfigurationService} from './configuration.service';
import {provideMockStore} from "@ngrx/store/testing";

describe('ConfigurationService', () => {
	let service: ConfigurationService;

	beforeEach(() => {
		TestBed.configureTestingModule({
			providers: provideMockStore({})
		});
		service = TestBed.inject(ConfigurationService);
	});

	it('should be created', () => {
		expect(service).toBeTruthy();
	});
});
