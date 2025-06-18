/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { FaviconService } from '@vp/ui-services';

describe('FaviconService', () => {
	let service: FaviconService;

	beforeEach(() => {
		TestBed.configureTestingModule({
			providers: provideMockStore({}),
		});
		service = TestBed.inject(FaviconService);
	});

	it('should be created', () => {
		expect(service).toBeTruthy();
	});
});
