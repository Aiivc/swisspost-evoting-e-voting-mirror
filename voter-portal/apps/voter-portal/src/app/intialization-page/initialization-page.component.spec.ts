/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {TranslateModule} from '@ngx-translate/core';
import {MockTranslateServiceProvider} from '@vp/shared-util-testing';
import {InitializationPageComponent} from './initialization-page.component';
import {RouterTestingModule} from '@angular/router/testing';
import {provideMockStore} from '@ngrx/store/testing';

describe('InitializationPageComponent', () => {
	let component: InitializationPageComponent;
	let fixture: ComponentFixture<InitializationPageComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				RouterTestingModule,
				TranslateModule,
			],
			providers: [
				provideMockStore({initialState: {}}),
				MockTranslateServiceProvider({}),
			],
			declarations: [InitializationPageComponent],
		}).compileComponents();

		fixture = TestBed.createComponent(InitializationPageComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});
});
