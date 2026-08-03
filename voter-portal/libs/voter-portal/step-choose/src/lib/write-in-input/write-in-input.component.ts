/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ChangeDetectionStrategy,
	ChangeDetectorRef,
	Component,
	computed,
	effect,
	ElementRef,
	forwardRef,
	inject,
	input,
	OnDestroy,
	viewChild,
} from '@angular/core';
import {
	AbstractControl,
	ControlValueAccessor,
	FormControl,
	FormsModule,
	NG_VALIDATORS,
	NG_VALUE_ACCESSOR,
	ReactiveFormsModule,
	ValidationErrors,
	Validator,
	ValidatorFn,
} from '@angular/forms';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { getDefinedWriteInAlphabet } from '@vp/voter-portal-ui-state';
import { FAQSection } from '@vp/voter-portal-util-types';
import { ElectionInformation } from 'e-voting-libraries-ui-kit';
import { take } from 'rxjs/operators';
import { WriteInValidators } from './write-in-input.validators';

@Component({
	selector: 'vp-write-in-input',
	templateUrl: './write-in-input.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [ReactiveFormsModule, FormsModule, IconComponent, TranslatePipe],
	providers: [
		{
			provide: NG_VALUE_ACCESSOR,
			useExisting: forwardRef(() => WriteInInputComponent),
			multi: true,
		},
		{
			provide: NG_VALIDATORS,
			useExisting: forwardRef(() => WriteInInputComponent),
			multi: true,
		},
	],
})
export class WriteInInputComponent
	implements ControlValueAccessor, Validator, OnDestroy
{
	readonly writeInInput = viewChild.required('writeInInput', {
		read: ElementRef,
	});

	readonly electionInformation = input.required<ElectionInformation>();
	readonly allowedWriteIns = input.required<Set<string> | undefined>();
	readonly isAtMandateLimit = input.required<boolean>();
	readonly inputId = input<string>();
	readonly ariaLabel = input<string>();
	readonly showErrors = input(false);

	readonly implicitWriteInCandidates = computed(() => {
		return this.electionInformation().implicitWriteInCandidates ?? [];
	});

	readonly writeInFormControl = new FormControl<string>('', {
		nonNullable: true,
		validators: WriteInValidators.format,
	});

	private onTouched: () => void = () => {};
	private onValidatorChange: () => void = () => {};
	private allowedWriteInValidator?: ValidatorFn;

	private readonly faqService = inject(FAQService);
	private readonly store = inject(Store);
	private readonly cdr = inject(ChangeDetectorRef);

	constructor() {
		this.store
			.pipe(getDefinedWriteInAlphabet, take(1))
			.subscribe((alphabet) => {
				this.addValidator(WriteInValidators.characters(alphabet));
			});

		effect(() => {
			const implicitWriteInCandidates = new Set(
				this.implicitWriteInCandidates(),
			);

			const validator = WriteInValidators.allowed(
				this.allowedWriteIns(),
				implicitWriteInCandidates,
			);

			if (this.allowedWriteInValidator) {
				this.writeInFormControl.removeValidators(this.allowedWriteInValidator);
			}

			this.allowedWriteInValidator = validator;
			this.addValidator(validator);
		});
	}

	ngOnDestroy(): void {
		this.writeInFormControl.clearValidators();
	}

	writeValue(value: string | null): void {
		this.writeInFormControl.setValue(value ?? '', { emitEvent: false });
		this.cdr.markForCheck();
	}

	registerOnChange(fn: (value: string) => void): void {
		this.writeInFormControl.valueChanges.subscribe(fn);
	}

	registerOnTouched(fn: () => void): void {
		this.onTouched = fn;
	}

	setDisabledState(isDisabled: boolean): void {
		if (isDisabled) {
			this.writeInFormControl.disable({ emitEvent: false });
		} else {
			this.writeInFormControl.enable({ emitEvent: false });
		}
	}

	validate(_control: AbstractControl): ValidationErrors | null {
		return this.writeInFormControl.valid
			? null
			: this.writeInFormControl.errors;
	}

	registerOnValidatorChange(fn: () => void): void {
		this.onValidatorChange = fn;
	}

	onInput(rawValue: string): void {
		const normalizedValue = rawValue.trim().split(/\s+/).join(' ');
		this.writeInFormControl.setValue(normalizedValue);
	}

	onBlur(): void {
		this.onTouched();
	}

	focus(): void {
		this.writeInInput().nativeElement.focus();
	}

	preventFormSubmission(): false {
		return false;
	}

	showWriteInsFAQ(): void {
		this.faqService.showFAQ(FAQSection.HowToUseWriteIns);
	}

	private addValidator(validator: ValidatorFn) {
		this.writeInFormControl.addValidators(validator);
		this.writeInFormControl.updateValueAndValidity();
		this.onValidatorChange();
	}
}
