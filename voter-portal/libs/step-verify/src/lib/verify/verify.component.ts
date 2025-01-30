/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, ElementRef, inject, Signal, ViewChild} from '@angular/core';
import {Store} from '@ngrx/store';
import {ErrorStatus, FAQSection} from '@vp/util-types';
import {ElectionTexts, VoteTexts} from 'electoral-model';
import {getBackendError, getElectionsTexts, getLoading, getSentButNotCast, getVotesTexts, VerifyActions,} from '@vp/ui-state';
import {FormBuilder, FormControl, FormGroup, Validators,} from '@angular/forms';
import {ProcessCancellationService} from '@vp/ui-services';
import {isElectionTexts, isVoteTexts} from '@vp/util-helpers';
import {take} from 'rxjs/operators';
import {FAQService} from '@vp/feature-faq';
import {TranslateService} from '@ngx-translate/core';

@Component({
	selector: 'vp-verify',
	templateUrl: './verify.component.html',
	standalone: false
})
export class VerifyComponent {
	private readonly store = inject(Store);
	private readonly fb = inject(FormBuilder);
	private readonly cancelProcessService = inject(ProcessCancellationService);
	private readonly faqService = inject(FAQService);

	protected readonly FAQSection = FAQSection;
	protected readonly ErrorMessage = ErrorStatus;
	protected readonly isVoteTexts = isVoteTexts;
	protected readonly isElectionTexts = isElectionTexts;

	readonly translate = inject(TranslateService);

	@ViewChild('confirmationKeyInput')
	confirmationKeyInput: ElementRef<HTMLInputElement> | null = null;

	votesTexts: Signal<VoteTexts[]> = this.store.selectSignal(getVotesTexts);
	electionsTexts: Signal<ElectionTexts[]> =
		this.store.selectSignal(getElectionsTexts);
	isLoading: Signal<boolean> = this.store.selectSignal(getLoading);
	sentButNotCast: Signal<boolean> = this.store.selectSignal(getSentButNotCast);
	confirmationKeyForm: FormGroup<{
		confirmationKey: FormControl<string>;
	}>;

	constructor() {
		this.confirmationKeyForm = this.fb.nonNullable.group({
			confirmationKey: ['', [Validators.required, Validators.minLength(9)]],
		});
	}

	get confirmationKey(): FormControl {
		return this.confirmationKeyForm.get('confirmationKey') as FormControl;
	}

	confirmCancel(): void {
		this.cancelProcessService.leaveProcess();
	}

	showFAQ(section: FAQSection): void {
		this.faqService.showFAQ(section);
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
			const firstInvalid = document.querySelector<HTMLInputElement>(
				'.form-control.is-invalid',
			);
			firstInvalid?.focus();
		});
	}
}
