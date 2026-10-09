/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AsyncPipe } from '@angular/common';
import { Component, ElementRef, inject, OnInit, ChangeDetectionStrategy } from '@angular/core';
import {
    FormBuilder,
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators,
} from '@angular/forms';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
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
import {
    CancelState,
    ConfigurationService,
    ProcessCancellationService,
} from '@vp/voter-portal-ui-services';
import {
    getBackendError,
    getLoading,
    getStartBlocked,
    SharedActions,
    StartVotingActions,
} from '@vp/voter-portal-ui-state';
import {
    focusBackendErrorMessage,
    focusFirstInvalidControl,
    moveCaretToStartOnFocus,
} from '@vp/voter-portal-util-helpers';
import {
    BackendError,
    ErrorStatus,
    ExtendedAuthenticationFactorType,
    FAQSection,
} from '@vp/voter-portal-util-types';
import { filter, Observable, take } from 'rxjs';
import { ExtendedFactorComponent } from '../extended-factor/extended-factor.component';

@Component({
    selector: 'vp-start-voting',
    templateUrl: './start-voting.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        BackendErrorComponent,
        IconComponent,
        ReactiveFormsModule,
        ClearableInputComponent,
        VpMaskDirective,
        MultilineInputDirective,
        ConditionallyDescribedByDirective,
        ExtendedFactorComponent,
        FooterComponentComponent,
        AsyncPipe,
        TranslatePipe,
    ],
})
export class StartVotingComponent implements OnInit {
    readonly configuration = inject(ConfigurationService);
    private readonly hostElement = inject(ElementRef<HTMLElement>);
    private readonly store = inject(Store);
    private readonly fb = inject(FormBuilder);
    private readonly faqService = inject(FAQService);
    readonly cancelProcessService = inject(ProcessCancellationService);

    readonly CancelState = CancelState;
    readonly ExtendedAuthenticationFactorType = ExtendedAuthenticationFactorType;
    readonly ErrorMessage = ErrorStatus;
    isLoading$: Observable<boolean> = this.store.select(getLoading);
    isStartBlocked$: Observable<boolean> = this.store.select(getStartBlocked);
    voterForm: FormGroup;
    formSubmitted = false;

    constructor() {
        this.voterForm = this.fb.group({
            startVotingKey: ['', [Validators.required, Validators.pattern(/^[0-9a-zA-Z]{24}$/)]],
        });

        if (
            this.configuration.extendedAuthenticationFactorType !==
            ExtendedAuthenticationFactorType.EGovToken
        ) {
            this.voterForm.addControl('extendedFactor', this.fb.control('', Validators.required));
        }
    }

    get startVotingKey(): FormControl {
        return this.voterForm.get('startVotingKey') as FormControl;
    }

    ngOnInit(): void {
        if (this.cancelProcessService.cancelState !== CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS) {
            this.store.dispatch(SharedActions.serverErrorCleared());
        }
    }

    submitFormOnEnter(): void {
        if (
            this.voterForm.get('extendedFactor')?.value ||
            this.configuration.extendedAuthenticationFactorType ===
                ExtendedAuthenticationFactorType.EGovToken
        ) {
            this.start();
        }
    }

    onStartVotingKeyFocus(event: FocusEvent): void {
        moveCaretToStartOnFocus(event, this.startVotingKey.value);
    }

    start(): void {
        this.formSubmitted = true;
        if (this.voterForm.invalid) {
            this.resetInvalidControls();
            focusFirstInvalidControl();
            return;
        }

        this.cancelProcessService.reset();
        this.store.dispatch(StartVotingActions.startClicked({ voter: this.voterForm.value }));
        this.store
            .select(getBackendError)
            .pipe(
                filter((error): error is BackendError => error !== null),
                take(1),
            )
            .subscribe(error => {
                if (!this.focusBackendErrorField(error)) {
                    focusBackendErrorMessage();
                }
            });
    }

    showFAQ(): void {
        this.faqService.showFAQ(FAQSection.WhatIsStartVotingKey);
    }

    private resetInvalidControls() {
        Object.values(this.voterForm.controls)
            .filter(control => control.invalid)
            .forEach(control => control.reset());
    }

    private focusBackendErrorField(error: BackendError): boolean {
        const host = this.hostElement.nativeElement as HTMLElement;

        if (error.errorStatus === ErrorStatus.StartVotingKeyInvalid) {
            const startVotingKeyElement = host.querySelector(
                '#startVotingKey',
            ) as HTMLElement | null;
            startVotingKeyElement?.focus();
            return !!startVotingKeyElement;
        }

        if (error.errorStatus === ErrorStatus.ExtendedFactorInvalid) {
            const extendedFactorElement = host.querySelector(
                '#dateOfBirth, #yearOfBirth',
            ) as HTMLElement | null;
            extendedFactorElement?.focus();
            return !!extendedFactorElement;
        }

        return false;
    }
}
