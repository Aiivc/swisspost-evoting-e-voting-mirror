/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Component, Input } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { NgbCalendar, NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';
import { createMask, InputmaskOptions } from '@ngneat/input-mask';
import { TranslateService } from '@ngx-translate/core';
import { ConfigurationService } from '@swiss-post/shared/configuration';
import { SwpDateAdapter, SwpDateParserFormatter } from '@swiss-post/shared/ui';
import { ErrorStatus, ExtendedFactor } from '@swiss-post/types';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

@Component({
  selector: 'swp-extended-factor',
  templateUrl: './extended-factor.component.html',
  styleUrls: [ './extended-factor.component.scss' ],
  providers: [ SwpDateAdapter, SwpDateParserFormatter ],
})
export class ExtendedFactorComponent {
  @Input() voterForm!: FormGroup;
  @Input() showErrors = false;
  yearOfBirthMask = createMask('9999');
  dateOfBirthMask$: Observable<InputmaskOptions<string>>;
  datepickerMinDate: NgbDateStruct;
  datepickerMaxDate: NgbDateStruct;
  datepickerDefaultDate: NgbDateStruct;

  readonly ExtendedFactor = ExtendedFactor;
  readonly ErrorMessage = ErrorStatus;

  get extendedFactor(): FormControl {
    return this.voterForm.get('extendedFactor') as FormControl;
  }

  get datePickerSelectedDate(): NgbDateStruct | null {
    return this.dateAdapter.fromModel(this.extendedFactor.value);
  }

  set datePickerSelectedDate(date: NgbDateStruct | null) {
    this.extendedFactor.setValue(this.dateAdapter.toModel(date));
  }

  constructor(
    public readonly configuration: ConfigurationService,
    private readonly translate: TranslateService,
    private readonly dateAdapter: SwpDateAdapter,
    private readonly dateParserFormatter: SwpDateParserFormatter,
    private readonly calendar: NgbCalendar,
  ) {
    const datepickerPlaceholderKey = 'datepicker.placeholder';
    this.dateOfBirthMask$ = this.translate.stream(datepickerPlaceholderKey).pipe(
      map(datepickerPlaceholder => createMask({
        alias: 'datetime',
        inputFormat: 'dd.mm.yyyy',
        placeholder: datepickerPlaceholder === datepickerPlaceholderKey ? '' : datepickerPlaceholder,
        prefillYear: false,
        parser: (value: string) => {
          const parsedValue = this.dateParserFormatter.parse(value);
          return this.dateAdapter.toModel(parsedValue);
        },
      }))
    );

    const today = this.calendar.getToday();
    this.datepickerMinDate = this.calendar.getPrev(today, 'y', 120);
    this.datepickerMaxDate = this.calendar.getPrev(today, 'y', 16);
    this.datepickerDefaultDate = this.calendar.getPrev(today, 'y', 40);
  }
}
