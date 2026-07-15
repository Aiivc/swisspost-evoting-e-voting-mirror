/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ChangeDetectionStrategy,
	Component,
	computed,
	input,
	output,
} from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import {
	Candidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-modal-candidate-selector',
	templateUrl: './modal-candidate-selector.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [TranslateTextPipe, TranslatePipe],
})
export class ModalCandidateSelectorComponent {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly candidate = input.required<Candidate>();
	readonly accumulationCount = input.required<number>();
	readonly allowedCandidateIds = input.required<Set<string> | undefined>();
	readonly isSelectionFull = input.required<boolean>();
	readonly isAlreadySelected = input<boolean>(false);

	selectedChange = output<void>();
	accumulateChange = output<void>();

	readonly isEligible = computed(() => {
		const allowedCandidateIds = this.allowedCandidateIds();
		return (
			!allowedCandidateIds ||
			allowedCandidateIds.has(this.candidate().candidateIdentification)
		);
	});

	readonly isEnabled = computed(() => {
		if (this.isAlreadySelected()) {
			return false;
		}
		return this.isEligible() && !(this.isSelectionFull() && !this.isSelected());
	});

	readonly isSelected = computed(() => {
		return this.accumulationCount() > 0;
	});

	readonly canBeAccumulated = computed(() => {
		const isAccumulationAllowed =
			this.electionInformation().election.candidateAccumulation > 1;
		const hasNotReachedMaxAccumulation =
			this.accumulationCount() <
			this.electionInformation().election.candidateAccumulation;
		return (
			this.isSelected() && isAccumulationAllowed && hasNotReachedMaxAccumulation
		);
	});
}
