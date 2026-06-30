/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	ElementRef,
	inject,
	input,
	OnChanges,
	OnDestroy,
	Signal,
	SimpleChanges,
	viewChild,
} from '@angular/core';
import {
	FormControl,
	FormsModule,
	ReactiveFormsModule,
	ValidatorFn,
} from '@angular/forms';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import {
	getDefinedWriteInAlphabet,
	getHasSubmittedAnswer,
} from '@vp/voter-portal-ui-state';
import { FAQSection } from '@vp/voter-portal-util-types';
import {
	ChosenWriteIn,
	ElectionInformation,
	EmptyPosition,
} from 'e-voting-libraries-ui-kit';
import { take } from 'rxjs/operators';
import { WriteInValidators } from './choose-election-candidate-write-in.validators';

@Component({
	selector: 'vp-choose-election-candidate-write-in',
	templateUrl: './choose-election-candidate-write-in.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		ReactiveFormsModule,
		ConditionallyDescribedByDirective,
		FormsModule,
		NgTemplateOutlet,
		IconComponent,
		TranslatePipe,
	],
})
export class ChooseElectionCandidateWriteInComponent
	implements OnChanges, AfterContentInit, OnDestroy
{
	readonly writeInInput = viewChild.required('writeIn', { read: ElementRef });

	readonly electionInformation = input.required<ElectionInformation>();
	readonly emptyPosition = input.required<EmptyPosition>();
	readonly writeInControl = input.required<FormControl>();
	readonly writeInsChosenInPrimaryElection = input.required<
		ChosenWriteIn[] | undefined
	>();

	initialWriteIn = '';

	private allowedWriteInValidator?: ValidatorFn;

	private readonly store: Store = inject(Store);
	private readonly faqService: FAQService = inject(FAQService);

	readonly shouldShowErrors: Signal<boolean> = this.store.selectSignal(
		getHasSubmittedAnswer,
	);

	get positionOnList(): number {
		return this.emptyPosition().positionOnList;
	}

	get electionIdentification(): string {
		return this.electionInformation().election.electionIdentification;
	}

	ngOnChanges(changes: SimpleChanges) {
		if (changes['writeInsChosenInPrimaryElection']) {
			if (this.allowedWriteInValidator)
				this.writeInControl().removeValidators(this.allowedWriteInValidator);

			const implicitWriteInCandidates: string[] =
				this.electionInformation().implicitWriteInCandidates ?? [];
			this.allowedWriteInValidator = WriteInValidators.allowed(
				this.writeInsChosenInPrimaryElection(),
				implicitWriteInCandidates,
			);
			this.addValidator(this.allowedWriteInValidator);
		}
	}

	ngAfterContentInit() {
		this.initialWriteIn = this.writeInControl().value;
		this.addValidator(WriteInValidators.format);

		this.store
			.pipe(getDefinedWriteInAlphabet, take(1))
			.subscribe((alphabet) => {
				this.addValidator(WriteInValidators.characters(alphabet));
			});

		setTimeout(() => {
			this.writeInControl().updateValueAndValidity();
			this.writeInInput()?.nativeElement.focus();
		});
	}

	ngOnDestroy(): void {
		this.writeInControl().clearValidators();
		setTimeout(() => this.writeInControl().updateValueAndValidity());
	}

	setWriteIn(writeIn: string): void {
		const normalizedValue = writeIn.trim().split(/\s+/).join(' ');
		this.writeInControl().setValue(normalizedValue);
	}

	showWriteInsFAQ(): void {
		this.faqService.showFAQ(FAQSection.HowToUseWriteIns);
	}

	preventFormSubmission(): false {
		return false;
	}

	private addValidator(validator: ValidatorFn) {
		this.writeInControl().addValidators(validator);
		setTimeout(() => {
			this.writeInControl().updateValueAndValidity();
		});
	}
}
