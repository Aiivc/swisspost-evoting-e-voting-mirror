/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {FormControl, FormGroup} from '@angular/forms';
import { NgbCalendar } from '@ng-bootstrap/ng-bootstrap';
import {NgbDateStruct} from '@ng-bootstrap/ng-bootstrap';
import {createMask, InputmaskOptions} from '@ngneat/input-mask';
import {TranslateService} from '@ngx-translate/core';
import {SwpDateAdapter, SwpDateParserFormatter} from '@swiss-post/shared/ui';
import {Identification} from '@swiss-post/types';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';

@Component({
  selector: 'swp-identification',
  templateUrl: './identification.component.html',
  styleUrls: ['./identification.component.scss'],
  providers: [SwpDateAdapter, SwpDateParserFormatter]
})
export class IdentificationComponent {
  @Input() voterForm!: FormGroup;
  @Input() showErrors = false;
  @Input() identification: Identification | undefined;
  yearOfBirthMask = createMask('9999');
  dateOfBirthMask$: Observable<InputmaskOptions<string>>;
  datepickerMinDate: NgbDateStruct;
  datepickerMaxDate: NgbDateStruct;
  datepickerDefaultDate: NgbDateStruct;

  readonly Identification = Identification;

  get dobOrYob(): FormControl {
    return this.voterForm.get('dobOrYob') as FormControl;
  }

  set datePickerSelectedDate(date: NgbDateStruct | null) {
    this.dobOrYob.setValue(this.dateAdapter.toModel(date));
  }

  get datePickerSelectedDate(): NgbDateStruct | null {
    return this.dateAdapter.fromModel(this.dobOrYob.value);
  }

  constructor(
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
