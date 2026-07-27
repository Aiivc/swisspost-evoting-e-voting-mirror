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
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import type { ChosenCandidate } from 'e-voting-libraries-ui-kit';
import {
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-modal-candidate-selector',
	templateUrl: './modal-candidate-selector.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [TranslateTextPipe, TranslatePipe, AnswerComponent, IconComponent],
})
export class ModalCandidateSelectorComponent {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly candidateId = input.required<string>();
	readonly allChosenCandidates = input.required<ChosenCandidate[]>();
	readonly readonlyCandidates = input.required<ChosenCandidate[]>();
	readonly allowedCandidateIds = input.required<Set<string> | undefined>();
	readonly isSelectionFull = input.required<boolean>();

	selectedChange = output<void>();
	accumulateChange = output<void>();

	readonly candidate = computed(() => {
		return this.electionInformation().candidates.find(
			(c) => c.candidateIdentification === this.candidateId(),
		)!;
	});

	readonly accumulationCount = computed(() => {
		const candidateId = this.candidateId();
		return this.allChosenCandidates().filter(
			(c) => c.candidateIdentification === candidateId,
		).length;
	});

	readonly isSelected = computed(() => {
		return this.accumulationCount() > 0;
	});

	readonly isReadonly = computed(() => {
		const candidateId = this.candidateId();
		return this.readonlyCandidates().some(
			(c) => c.candidateIdentification === candidateId,
		);
	});

	readonly isEligible = computed(() => {
		const allowedCandidateIds = this.allowedCandidateIds();
		return !allowedCandidateIds || allowedCandidateIds.has(this.candidateId());
	});

	readonly isEnabled = computed(() => {
		if (this.isReadonly()) {
			return false;
		}
		return this.isEligible() && !(this.isSelectionFull() && !this.isSelected());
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
