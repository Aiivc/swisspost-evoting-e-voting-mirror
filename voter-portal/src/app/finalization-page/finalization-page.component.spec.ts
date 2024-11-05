/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {TranslateTestingModule} from 'ngx-translate-testing';

import {FinalizationPageComponent} from './finalization-page.component';
import {UiComponentsModule} from "@vp/ui-components";

describe('FinalizationPageComponent', () => {
	let component: FinalizationPageComponent;
	let fixture: ComponentFixture<FinalizationPageComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				UiComponentsModule,
				TranslateTestingModule.withTranslations({
					fr: {
						'finalization.clearbrowsercacherecommanded': 'Message with <strong>bold</strong> text.'
					}
				}).withDefaultLanguage('fr'),
			],
			declarations: [FinalizationPageComponent],
		}).compileComponents();
	});

	beforeEach(() => {
		fixture = TestBed.createComponent(FinalizationPageComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should correctly render the clear browser cache recommendation', () => {
		const strongText: HTMLElement = fixture.nativeElement.querySelector('#clearCache > strong');
		expect(strongText).toBeTruthy();
	});
});
