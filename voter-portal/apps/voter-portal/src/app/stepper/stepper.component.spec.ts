/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By, Title } from '@angular/platform-browser';
import { ActivatedRouteSnapshot, Routes } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    MockTranslateServiceProvider,
    RandomElectionEventId,
    RandomKey,
} from '@vp/shared-util-testing';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import {
    ExtendedAuthenticationFactorType,
    VoterPortalConfig,
    VotingStep,
} from '@vp/voter-portal-util-types';
import { MockComponent, MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { StepperComponent } from './stepper.component';

describe('stepperComponent', () => {
    let component: StepperComponent;
    let fixture: ComponentFixture<StepperComponent>;
    let stepper: DebugElement;
    let voterPortalConfig: VoterPortalConfig;
    let routes: Routes;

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

        routes = Object.values(VotingStep).map(step => ({
            path: step,
            children: [],
        }));

        await TestBed.configureTestingModule({
            imports: [
                RouterTestingModule.withRoutes(routes),
                MockComponent(IconComponent),
                TranslateModule,
            ],
            declarations: [StepperComponent],
            providers: [
                MockProvider(ConfigurationService, voterPortalConfig),
                MockTranslateServiceProvider({}),
            ],
        }).compileComponents();
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(StepperComponent);
        component = fixture.componentInstance;
    });

    function setCurrentStep(step: VotingStep | null) {
        component.currentStep = step ?? undefined;
        fixture.detectChanges();
        stepper = fixture.debugElement.query(By.css('#voting-progress-stepper'));
    }

    describe('stepper not rendered', () => {
        it('should not show the stepper if there is no current step', () => {
            setCurrentStep(null);

            expect(stepper).toBeFalsy();
        });
    });

    describe('stepper rendered', () => {
        let steps: DebugElement[];

        beforeEach(() => {
            setCurrentStep(VotingStep[RandomKey(VotingStep)]);
            steps = stepper.queryAll(By.css('.stepper-item'));
        });

        it('should show the stepper if the current step has a step name', () => {
            expect(stepper).toBeTruthy();
        });

        it('should show all the steps that have a step name', () => {
            routes.forEach((_route, i) => {
                expect(steps[i].nativeElement.textContent).toContain(Object.values(VotingStep)[i]);
            });
        });

        it('should add an "aria-current" attribute to the current step only', () => {
            routes.forEach((route, i) => {
                const expectedAriaCurrent = route.path === component.currentStep ? 'step' : null;
                expect(steps[i].nativeElement.getAttribute('aria-current')).toBe(
                    expectedAriaCurrent,
                );
            });
        });
    });

    describe('page title', () => {
        let titleService: Title;
        let translate: TranslateService;

        beforeEach(() => {
            titleService = TestBed.inject(Title);
            translate = TestBed.inject(TranslateService);
            jest.spyOn(titleService, 'setTitle');
            jest.spyOn(translate, 'get').mockReturnValue(of('Online Voting'));
        });

        function navigateToStep(step: VotingStep) {
            fixture.componentRef.setInput('childRouteSnapshot', {
                url: [{ path: step }],
            } as unknown as ActivatedRouteSnapshot);
            fixture.detectChanges();
        }

        it('should prefix the page title with the step name when the step has a name', () => {
            jest.spyOn(translate, 'stream').mockReturnValue(of('Verify your vote'));

            navigateToStep(VotingStep.Verify);

            expect(titleService.setTitle).toHaveBeenCalledWith('Verify your vote - Online Voting');
        });

        it('should use the page title only when the step has no name', () => {
            jest.spyOn(translate, 'stream').mockReturnValue(of(''));

            navigateToStep(VotingStep.Verify);

            expect(titleService.setTitle).toHaveBeenCalledWith('Online Voting');
        });
    });
});
