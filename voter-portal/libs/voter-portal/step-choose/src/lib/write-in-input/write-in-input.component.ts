/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    effect,
    ElementRef,
    inject,
    input,
    OnDestroy,
    output,
    signal,
    viewChild,
} from '@angular/core';
import { FormControl, ReactiveFormsModule, ValidatorFn } from '@angular/forms';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { getDefinedWriteInAlphabet } from '@vp/voter-portal-ui-state';
import { FAQSection } from '@vp/voter-portal-util-types';
import { ElectionInformation } from 'e-voting-libraries-ui-kit';
import { take } from 'rxjs/operators';
import { WriteInValidators } from './write-in-input.validators';

@Component({
    selector: 'vp-write-in-input',
    templateUrl: './write-in-input.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [
        ReactiveFormsModule,
        IconComponent,
        TranslatePipe,
        NgbTooltip,
        TranslationListDirective,
    ],
})
export class WriteInInputComponent implements OnDestroy {
    readonly electionInformation = input.required<ElectionInformation>();
    readonly allowedWriteIns = input.required<Set<string> | undefined>();
    readonly isAtMandateLimit = input.required<boolean>();

    readonly confirmed = output<string>();

    readonly formControl = new FormControl<string>('', {
        nonNullable: true,
        validators: WriteInValidators.format,
    });
    readonly showErrors = signal(false);

    readonly implicitWriteInCandidates = computed(
        () => this.electionInformation().implicitWriteInCandidates ?? [],
    );
    readonly hasErrors = computed(
        () => this.isAtMandateLimit() || (this.formControl.invalid && this.showErrors()),
    );

    get isConfirmDisabled(): boolean {
        return !this.formControl.value || this.isAtMandateLimit();
    }

    private readonly inputElement = viewChild.required('writeInInput', { read: ElementRef });
    private readonly faqService = inject(FAQService);
    private readonly store = inject(Store);
    private allowedWriteInValidator?: ValidatorFn;

    constructor() {
        this.store.pipe(getDefinedWriteInAlphabet, take(1)).subscribe(alphabet => {
            this.addValidator(WriteInValidators.characters(alphabet));
        });

        effect(() => {
            const implicitWriteInCandidates = new Set(this.implicitWriteInCandidates());
            const validator = WriteInValidators.allowed(
                this.allowedWriteIns(),
                implicitWriteInCandidates,
            );

            if (this.allowedWriteInValidator) {
                this.formControl.removeValidators(this.allowedWriteInValidator);
            }

            this.allowedWriteInValidator = validator;
            this.addValidator(validator);
        });
    }

    ngOnDestroy(): void {
        this.formControl.clearValidators();
    }

    setValue(value: string): void {
        this.formControl.setValue(value);
        this.showErrors.set(false);
    }

    confirm(): void {
        if (this.isAtMandateLimit() || this.formControl.invalid) {
            this.showErrors.set(true);
            this.focus();
            return;
        }

        const writeInValue = this.normalizeWriteIn(this.formControl.value);
        this.confirmed.emit(writeInValue);

        this.formControl.setValue('');
        this.showErrors.set(false);
    }

    focus(): void {
        this.inputElement().nativeElement.focus();
    }

    showFAQ(): void {
        this.faqService.showFAQ(FAQSection.HowToUseWriteIns);
    }

    preventFormSubmission(): false {
        return false;
    }

    private addValidator(validator: ValidatorFn): void {
        this.formControl.addValidators(validator);
        this.formControl.updateValueAndValidity();
    }

    private normalizeWriteIn(rawValue: string): string {
        return rawValue.trim().split(/\s+/).join(' ');
    }
}
