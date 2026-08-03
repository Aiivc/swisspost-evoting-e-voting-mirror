/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ChangeDetectionStrategy,
	Component,
	computed,
	effect,
	input,
	output,
	signal,
} from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ChooseFormService } from '../choose-form.service';

@Component({
	selector: 'vp-choose-election-direct-candidate',
	templateUrl: './choose-election-direct-candidate.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	providers: [ChooseFormService],
	imports: [
		FormsModule,
		ReactiveFormsModule,
		TranslatePipe,
		TranslateTextPipe,
		AnswerComponent,
		IconComponent,
	],
})
export class ChooseElectionDirectCandidate {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly allowedCandidateIds = input.required<Set<string> | undefined>();
	readonly isAtMandateLimit = input.required<boolean>();
	readonly selectedCandidates = input.required<Candidate[]>();
	readonly candidate = input.required<Candidate>();

	readonly toggled = output<boolean>();

	readonly showAlert = signal<boolean | null>(null);

	checkboxId = computed(() => {
		return (
			'election-' +
			this.electionInformation().election.electionIdentification +
			'-candidate-' +
			this.candidate().candidateIdentification
		);
	});

	readonly isSelected = computed(() =>
		this.selectedCandidates().includes(this.candidate()),
	);

	readonly isDisabled = computed(() => {
		if (this.isSelected()) return false;
		if (this.isAtMandateLimit()) return true;

		const allowedCandidateIds = this.allowedCandidateIds();
		return (
			!!allowedCandidateIds &&
			!allowedCandidateIds.has(this.candidate().candidateIdentification)
		);
	});

	constructor() {
		effect((onCleanup) => {
			if (!this.showAlert()) return;

			const dismiss = () => this.showAlert.set(null);

			const options = { capture: true, passive: true };
			const interactionTimer = setTimeout(() => {
				document.addEventListener('click', dismiss, options);
				document.addEventListener('scroll', dismiss, options);
				document.addEventListener('keydown', dismiss, options);
			});

			const autoDismissTimer = setTimeout(dismiss, 10_000);

			onCleanup(() => {
				clearTimeout(interactionTimer);
				clearTimeout(autoDismissTimer);
				document.removeEventListener('click', dismiss, options);
				document.removeEventListener('scroll', dismiss, options);
				document.removeEventListener('keydown', dismiss, options);
			});
		});
	}

	emit(e: Event): void {
		if (this.isDisabled()) {
			e.preventDefault();
			this.showAlert.set(true);
			return;
		}

		this.toggled.emit(!this.isSelected());
	}
}
