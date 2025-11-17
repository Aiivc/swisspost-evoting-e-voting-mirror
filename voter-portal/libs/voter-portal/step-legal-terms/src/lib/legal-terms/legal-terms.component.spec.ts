/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { ExtendedFactor, VoterPortalConfig } from '@vp/voter-portal-util-types';
import { MockComponent, MockProvider } from 'ng-mocks';
import { TranslateTestingModule } from 'ngx-translate-testing';
import { FormsModule } from '@angular/forms';

import { LegalTermsComponent } from './legal-terms.component';
import { RandomElectionEventId } from '@vp/shared-util-testing';
import {
	AnswerComponent,
	FooterComponentComponent,
} from '@vp/voter-portal-ui-components';
import {IconComponent} from "@vp/shared-ui-components";
import {By} from "@angular/platform-browser";

describe('LegalTermsComponent', () => {
	let component: LegalTermsComponent;
	let fixture: ComponentFixture<LegalTermsComponent>;
	let voterPortalConfig: VoterPortalConfig;

	beforeEach(async () => {
		voterPortalConfig = {
			identification: ExtendedFactor.YearOfBirth,
			contestsCapabilities: {
				writeIns: true,
			},
			requestTimeout: {
				authenticateVoter: 30000,
				sendVote: 120000,
				confirmVote: 120000,
			},
			header: {
				logo: '',
				logoHeight: { desktop: 0, mobile: 0 },
			},
			electionEventId: RandomElectionEventId(),
			favicon: '',
		};

		await TestBed.configureTestingModule({
			imports: [
				FormsModule,
				RouterTestingModule,
				HttpClientTestingModule,
				TranslateTestingModule.withTranslations({}),
				MockComponent(IconComponent)
			],
			declarations: [
				LegalTermsComponent,
				MockComponent(AnswerComponent),
				MockComponent(FooterComponentComponent),
			],
			providers: [
				provideMockStore({}),
				MockProvider(ConfigurationService, voterPortalConfig),
			],
		}).compileComponents();
	});

	beforeEach(() => {
		fixture = TestBed.createComponent(LegalTermsComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should show an error when the form is submitted but invalid', () => {
		expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeFalsy();

		const submit = fixture.debugElement.query(By.css('button[type="submit"]'));
		submit.nativeElement.click();
		fixture.detectChanges();

		expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeTruthy();
	});

	it('should not show an error when the form is submitted and valid', () => {
		const submit = fixture.debugElement.query(By.css('button[type="submit"]'));
		submit.nativeElement.click();
		fixture.detectChanges();

		expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeTruthy();

		fixture.debugElement.queryAll(By.css('input[type="checkbox"]')).forEach(checkbox => {
			checkbox.nativeElement.click();
		});
		fixture.detectChanges();

		expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeFalsy();
	});
});
