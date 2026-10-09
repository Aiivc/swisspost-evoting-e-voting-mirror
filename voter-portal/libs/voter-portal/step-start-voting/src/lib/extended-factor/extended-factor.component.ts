/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AfterViewInit,
    Component,
    ElementRef,
    inject,
    input,
    viewChild,
    ChangeDetectionStrategy,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
    FormControl,
    FormGroup,
    FormsModule,
    ReactiveFormsModule,
    Validators,
} from '@angular/forms';
import { NgbCalendar, NgbDateStruct, NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { BackendErrorComponent, ClearableInputComponent } from '@vp/voter-portal-ui-components';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import { ConfigurationService, SwpDateAdapter } from '@vp/voter-portal-ui-services';
import { ErrorStatus, ExtendedAuthenticationFactorType } from '@vp/voter-portal-util-types';
import { InputTransformFn, NgxMaskDirective, NgxMaskPipe } from 'ngx-mask';

@Component({
    selector: 'vp-extended-factor',
    templateUrl: './extended-factor.component.html',
    providers: [SwpDateAdapter, NgxMaskPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        ClearableInputComponent,
        NgxMaskDirective,
        ReactiveFormsModule,
        ConditionallyDescribedByDirective,
        NgbInputDatepicker,
        FormsModule,
        IconComponent,
        BackendErrorComponent,
        TranslatePipe,
    ],
})
export class ExtendedFactorComponent implements AfterViewInit {
    readonly configuration = inject(ConfigurationService);
    private readonly dateAdapter = inject(SwpDateAdapter);
    private readonly calendar = inject(NgbCalendar);
    private readonly translate = inject(TranslateService);

    readonly dateOfBirthInput = viewChild<ElementRef<HTMLInputElement>>('dateOfBirthInput');
    readonly voterForm = input.required<FormGroup>();
    readonly formSubmitted = input(false);
    readonly isStartBlocked = input(false);
    datepickerMinDate: NgbDateStruct;
    datepickerMaxDate: NgbDateStruct;
    datepickerDefaultDate: NgbDateStruct;
    dateMaskExpression = '';
    dateSpecialCharacters: string[] = [];

    readonly ExtendedFactor = ExtendedAuthenticationFactorType;
    readonly ErrorMessage = ErrorStatus;

    // `autocomplete="bday"` attribute set the date in `YYYY-MM-DD` format
    // it needs to be transformed to `DD.MM.YYYY` to match the mask.
    autocompleteDateTransformFn: InputTransformFn = value => {
        if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
            const [year, month, day] = value.split('-');
            return `${day}.${month}.${year}`;
        }
        return String(value);
    };

    constructor() {
        const today = this.calendar.getToday();
        this.datepickerMinDate = this.calendar.getPrev(today, 'y', 120);
        this.datepickerMaxDate = this.calendar.getPrev(today, 'y', 16);
        this.datepickerDefaultDate = this.calendar.getPrev(today, 'y', 40);

        this.translate
            .stream('datepicker.placeholder')
            .pipe(takeUntilDestroyed())
            .subscribe((placeholder: string) => {
                this.dateMaskExpression = placeholder.toUpperCase();
                this.dateSpecialCharacters = this.dateMaskExpression.split('');
            });
    }

    get extendedFactor(): FormControl {
        return this.voterForm().get('extendedFactor') as FormControl;
    }

    get datePickerSelectedDate(): NgbDateStruct | null {
        return this.dateAdapter.fromModel(this.extendedFactor.value);
    }

    set datePickerSelectedDate(date: NgbDateStruct | null) {
        this.extendedFactor.setValue(this.dateAdapter.toModel(date));
    }

    public ngAfterViewInit(): void {
        if (
            this.configuration.extendedAuthenticationFactorType ===
            ExtendedAuthenticationFactorType.BirthYear
        ) {
            this.extendedFactor.addValidators(Validators.pattern(/^\d{4}$/));
        }

        if (
            this.configuration.extendedAuthenticationFactorType ===
            ExtendedAuthenticationFactorType.BirthDate
        ) {
            this.extendedFactor.addValidators(Validators.pattern(/^\d{8}$/));
        }
    }
}
