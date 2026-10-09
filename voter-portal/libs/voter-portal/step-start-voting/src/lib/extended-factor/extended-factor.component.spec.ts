/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import {
    FormControl,
    FormGroup,
    FormsModule,
    ReactiveFormsModule,
    Validators,
} from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbDatepickerModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockTranslateServiceProvider, RandomString } from '@vp/shared-util-testing';
import { BackendErrorComponent, ClearableInputComponent } from '@vp/voter-portal-ui-components';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { ExtendedAuthenticationFactorType } from '@vp/voter-portal-util-types';
import { MockComponent, MockDirective, MockModule, MockPipe, MockProvider } from 'ng-mocks';
import { NgxMaskDirective, provideNgxMask } from 'ngx-mask';
import { ExtendedFactorComponent } from './extended-factor.component';

describe('ExtendedFactorComponent', () => {
    let component: ExtendedFactorComponent;
    let fixture: ComponentFixture<ExtendedFactorComponent>;
    let dateOfBirthInput: DebugElement;
    let yearOfBirthInput: DebugElement;

    function getContestFormGroup(): FormGroup {
        return new FormGroup({
            startVotingKey: new FormControl('', [Validators.required]),
            extendedFactor: new FormControl('', [Validators.required]),
        });
    }

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                FormsModule,
                ReactiveFormsModule,
                NgxMaskDirective,
                ExtendedFactorComponent,
                MockModule(NgbDatepickerModule),
                MockComponent(ClearableInputComponent),
                MockComponent(IconComponent),
                MockComponent(BackendErrorComponent),
                MockDirective(ConditionallyDescribedByDirective),
                MockPipe(TranslatePipe),
            ],
            providers: [
                MockProvider(ConfigurationService),
                provideNgxMask(),
                MockTranslateServiceProvider(
                    {
                        FR: {
                            datepicker: { placeholder: 'dd.mm.yyyy' },
                        },
                    },
                    'FR',
                ),
            ],
        }).compileComponents();
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(ExtendedFactorComponent);
        component = fixture.componentInstance;
        fixture.componentRef.setInput('voterForm', getContestFormGroup());
        fixture.componentRef.setInput('formSubmitted', false);
    });

    it('should not crash if there is no extended factor', () => {
        component.configuration.extendedAuthenticationFactorType =
            '' as ExtendedAuthenticationFactorType;
        fixture.detectChanges();
        const divs = fixture.debugElement.queryAll(By.css('div'));
        expect(divs.length).toBe(0);
    });

    describe('date of birth', () => {
        const getDobRequiredAlert = () => {
            return fixture.debugElement.query(By.css('#dateOfBirth-required'));
        };

        beforeEach(() => {
            component.configuration.extendedAuthenticationFactorType =
                ExtendedAuthenticationFactorType.BirthDate;
            fixture.detectChanges();
            dateOfBirthInput = fixture.debugElement.query(By.css('#dateOfBirth'));
            yearOfBirthInput = fixture.debugElement.query(By.css('#yearOfBirth'));
        });

        it('should show date of birth input', () => {
            expect(dateOfBirthInput).toBeTruthy();
        });

        it('should not show year of birth input', () => {
            expect(yearOfBirthInput).toBeFalsy();
        });

        it('should not show validation error "dateOfBirth-required" if form is not submitted yet', () => {
            expect(getDobRequiredAlert()).toBeFalsy();
        });

        it('should show validation error "dateOfBirth-required" if form is submitted and invalid', () => {
            fixture.componentRef.setInput('formSubmitted', true);
            fixture.detectChanges();
            expect(getDobRequiredAlert()).toBeTruthy();
        });

        it('should not show validation error "dateOfBirth-required" if form is submitted and valid', () => {
            fixture.componentRef.setInput('formSubmitted', true);
            component.extendedFactor.setValue('01011975');

            fixture.detectChanges();
            expect(getDobRequiredAlert()).toBeFalsy();
        });

        it('should format day-of-birth properly', () => {
            const dateOfBirthInputElem = fixture.debugElement.query(
                By.css('#dateOfBirth'),
            ).nativeElement;
            dateOfBirthInputElem.value = '05.01.1975';
            dateOfBirthInputElem.dispatchEvent(new Event('input'));
            fixture.detectChanges();
            const formValue = component.extendedFactor.value;
            expect(formValue).toBe('05011975');
        });
    });

    describe('year of birth', () => {
        const getYobRequiredAlert = () => {
            return fixture.debugElement.query(By.css('#yearOfBirth-required'));
        };

        beforeEach(() => {
            component.configuration.extendedAuthenticationFactorType =
                ExtendedAuthenticationFactorType.BirthYear;
            fixture.detectChanges();
            dateOfBirthInput = fixture.debugElement.query(By.css('#dateOfBirth'));
            yearOfBirthInput = fixture.debugElement.query(By.css('#yearOfBirth'));
        });

        it('should show year of birth input', () => {
            expect(yearOfBirthInput).toBeTruthy();
        });

        it('should not show date of birth input', () => {
            expect(dateOfBirthInput).toBeFalsy();
        });

        it('should not show validation error "yearOfBirth-required" if form is not submitted yet', () => {
            expect(getYobRequiredAlert()).toBeFalsy();
        });

        it('should show validation error "yearOfBirth-required" if form is submitted and invalid', () => {
            fixture.componentRef.setInput('formSubmitted', true);
            fixture.detectChanges();
            expect(getYobRequiredAlert()).toBeTruthy();
        });

        it('should not show validation error "yearOfBirth-required" if form is submitted and valid', () => {
            fixture.componentRef.setInput('formSubmitted', true);
            component.extendedFactor.setValue('1975');
            fixture.detectChanges();
            expect(getYobRequiredAlert()).toBeFalsy();
        });

        it('should format year-of-birth properly', () => {
            const yearOfBirthInputElem = fixture.debugElement.query(
                By.css('#yearOfBirth'),
            ).nativeElement;
            const randomYearOfBirth = RandomString(4, '0123456789');
            yearOfBirthInputElem.value = randomYearOfBirth;
            yearOfBirthInputElem.dispatchEvent(new Event('input'));
            fixture.detectChanges();
            const formValue = component.extendedFactor.value;
            expect(formValue).toBe(randomYearOfBirth);
        });
    });

    describe('eGov token', () => {
        beforeEach(() => {
            component.configuration.extendedAuthenticationFactorType =
                ExtendedAuthenticationFactorType.EGovToken;
            fixture.detectChanges();
        });

        it('should not show date of birth input', () => {
            expect(fixture.debugElement.query(By.css('#dateOfBirth'))).toBeFalsy();
        });

        it('should not show year of birth input', () => {
            expect(fixture.debugElement.query(By.css('#yearOfBirth'))).toBeFalsy();
        });
    });
});
