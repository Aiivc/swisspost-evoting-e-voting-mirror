/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {TranslatePipe} from '@ngx-translate/core';
import {MockTranslateServiceProvider} from '@vp/shared-util-testing';

import {PageNotFoundComponent} from './page-not-found.component';
import {UiComponentsModule} from "@vp/voter-portal-ui-components";
import {provideMockStore} from "@ngrx/store/testing";
import {IconComponent} from "@vp/shared-ui-components";
import {MockPipe} from 'ng-mocks';

describe('PageNotFoundComponent', () => {
	let component: PageNotFoundComponent;
	let fixture: ComponentFixture<PageNotFoundComponent>;

	const translations: Record<string, string> = {
		'pagenotfound.explanation': 'Message with <strong>bold</strong> text.'
	};

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				UiComponentsModule,
				IconComponent,
			],
			declarations: [
				PageNotFoundComponent,
				MockPipe(TranslatePipe, (key: string) => translations[key] || key),
			],
			providers: [
				provideMockStore({initialState: {}}),
				MockTranslateServiceProvider({
					FR: translations
				}, 'FR'),
			],
		}).compileComponents();
	});

	beforeEach(() => {
		fixture = TestBed.createComponent(PageNotFoundComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should show explanation message', () => {
		const strongText: HTMLElement = fixture.nativeElement.querySelector('#explanation > strong');
		expect(strongText).toBeTruthy();
	});
});
