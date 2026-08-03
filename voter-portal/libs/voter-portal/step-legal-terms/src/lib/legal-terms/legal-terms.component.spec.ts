/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { RouterTestingModule } from '@angular/router/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { TranslateModule } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockTranslateServiceProvider, RandomElectionEventId } from '@vp/shared-util-testing';
import { AnswerComponent, FooterComponentComponent } from '@vp/voter-portal-ui-components';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { ExtendedAuthenticationFactorType, VoterPortalConfig } from '@vp/voter-portal-util-types';
import { MockComponent, MockProvider } from 'ng-mocks';

import { Store } from '@ngrx/store';
import { LegalTermsActions } from '@vp/voter-portal-ui-state';

import { LegalTermsComponent } from './legal-terms.component';

jest.mock('@vp/voter-portal-util-helpers', () => ({
    focusFirstInvalidControl: jest.fn(),
}));

describe('LegalTermsComponent', () => {
    let component: LegalTermsComponent;
    let fixture: ComponentFixture<LegalTermsComponent>;
    let voterPortalConfig: VoterPortalConfig;
    let store: Store;

    beforeEach(async () => {
        voterPortalConfig = {
            extendedAuthenticationFactorType: ExtendedAuthenticationFactorType.BirthYear,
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
                MockComponent(IconComponent),
                TranslateModule,
            ],
            declarations: [
                LegalTermsComponent,
                MockComponent(AnswerComponent),
                MockComponent(FooterComponentComponent),
            ],
            providers: [
                provideMockStore({}),
                MockProvider(ConfigurationService, voterPortalConfig),
                MockTranslateServiceProvider({}),
            ],
        }).compileComponents();
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(LegalTermsComponent);
        component = fixture.componentInstance;
        store = TestBed.inject(Store);
        fixture.detectChanges();
    });

    afterEach(() => {
        jest.resetAllMocks();
    });

    function submitForm() {
        const submit = fixture.debugElement.query(By.css('button[type="submit"]'));
        submit.nativeElement.click();
        fixture.detectChanges();
    }

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    describe('form submitted invalid', () => {
        it('should not show an error before submitting', () => {
            expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeFalsy();
        });

        it('should show an error when submitted', () => {
            submitForm();
            expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeTruthy();
        });
    });

    describe('valid form', () => {
        beforeEach(() => {
            fixture.debugElement.queryAll(By.css('input[type="checkbox"]')).forEach(checkbox => {
                checkbox.nativeElement.click();
            });
            fixture.detectChanges();
        });

        it('should have submit button enabled', () => {
            const submitButton = fixture.debugElement.query(By.css('button[type="submit"]'));
            expect(submitButton.nativeElement.classList.contains('disabled')).toBeFalsy();
        });

        it('should not show an error', () => {
            expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeFalsy();
            submitForm();
            expect(fixture.debugElement.query(By.css('#agreementrequired'))).toBeFalsy();
        });

        it('should agree to the legal terms', () => {
            const dispatchSpy = jest.spyOn(store, 'dispatch');
            submitForm();
            expect(dispatchSpy).toHaveBeenNthCalledWith(1, LegalTermsActions.agreeClicked());
        });
    });
});
