/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, Signal, ChangeDetectionStrategy } from '@angular/core';
import {
    FormBuilder,
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import {
    BackendErrorComponent,
    ClearableInputComponent,
    FooterComponentComponent,
} from '@vp/voter-portal-ui-components';
import {
    ConditionallyDescribedByDirective,
    MultilineInputDirective,
    VpMaskDirective,
} from '@vp/voter-portal-ui-directives';
import { getBackendError, getLoading, VerifyActions } from '@vp/voter-portal-ui-state';
import { CancelMode, ErrorStatus, FAQSection } from '@vp/voter-portal-util-types';
import { isElectionTexts, isVoteTexts, RichTextPipe } from 'e-voting-libraries-ui-kit';
import { take } from 'rxjs/operators';
import { moveCaretToStartOnFocus } from '@vp/voter-portal-util-helpers';

@Component({
    selector: 'vp-cast',
    templateUrl: './cast.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        BackendErrorComponent,
        ReactiveFormsModule,
        IconComponent,
        ClearableInputComponent,
        VpMaskDirective,
        MultilineInputDirective,
        ConditionallyDescribedByDirective,
        FooterComponentComponent,
        RouterLink,
        TranslatePipe,
        RichTextPipe,
    ],
})
export class CastComponent {
    readonly translate = inject(TranslateService);
    confirmationKeyForm: FormGroup<{
        confirmationKey: FormControl<string>;
    }>;
    protected readonly FAQSection = FAQSection;
    protected readonly ErrorMessage = ErrorStatus;
    protected readonly isVoteTexts = isVoteTexts;
    protected readonly isElectionTexts = isElectionTexts;
    private readonly store = inject(Store);
    isLoading: Signal<boolean> = this.store.selectSignal(getLoading);
    private readonly fb = inject(FormBuilder);
    private readonly faqService = inject(FAQService);

    constructor() {
        this.confirmationKeyForm = this.fb.nonNullable.group({
            confirmationKey: ['', [Validators.required, Validators.minLength(9)]],
        });
    }

    get confirmationKey(): FormControl {
        return this.confirmationKeyForm.get('confirmationKey') as FormControl;
    }

    showFAQ(section: FAQSection): void {
        this.faqService.showFAQ(section);
    }

    onConfirmationKeyFocus(event: FocusEvent): void {
        moveCaretToStartOnFocus(event, this.confirmationKey.value);
    }

    cast(): void {
        if (this.confirmationKeyForm.invalid) {
            this.confirmationKeyForm.reset();
            this.focusFirstInvalidControl();
            return;
        }

        this.store.dispatch(
            VerifyActions.castVoteClicked({
                confirmationKey: this.confirmationKey.value,
            }),
        );
        this.store
            .select(getBackendError)
            .pipe(take(1))
            .subscribe(() => {
                this.focusFirstInvalidControl();
            });
    }

    private focusFirstInvalidControl(): void {
        setTimeout(() => {
            const firstInvalid = document.querySelector<HTMLTextAreaElement>(
                '.form-control.is-invalid',
            );
            firstInvalid?.focus();
        });
    }

    protected readonly CancelMode = CancelMode;
}
