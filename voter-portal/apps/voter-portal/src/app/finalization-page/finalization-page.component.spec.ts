/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {TranslateTestingModule} from 'ngx-translate-testing';

import {FinalizationPageComponent} from './finalization-page.component';
import {UiComponentsModule} from "@vp/voter-portal-ui-components";
import {IconComponent} from "@vp/shared-ui-components";

describe('FinalizationPageComponent', () => {
	let component: FinalizationPageComponent;
	let fixture: ComponentFixture<FinalizationPageComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				UiComponentsModule,
				IconComponent,
				TranslateTestingModule.withTranslations({
					FR: {
						'finalization.clearbrowsercacherecommanded': 'Message with <strong>bold</strong> text.'
					}
				}).withDefaultLanguage('FR'),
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
