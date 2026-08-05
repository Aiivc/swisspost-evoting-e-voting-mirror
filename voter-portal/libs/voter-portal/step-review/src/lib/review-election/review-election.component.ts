/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	Component,
	Signal,
	computed,
	inject,
	input,
	signal,
} from '@angular/core';
import { Store } from '@ngrx/store';
import {
	AccordionElectionComponent,
	AnswerCandidateComponent,
	AnswerListComponent,
	CandidateSortMode,
} from '@vp/voter-portal-ui-components';
import { getElectionInformationAnswer } from '@vp/voter-portal-ui-state';
import {
	ChosenCandidate,
	ElectionInformation,
	ElectionInformationAnswers,
	EmptyPosition,
} from 'e-voting-libraries-ui-kit';

type SortableChosenCandidate = ChosenCandidate & {
	name: string;
	position: number | undefined;
	emptyPosition: EmptyPosition;
};

@Component({
	selector: 'vp-review-election',
	templateUrl: './review-election.component.html',
	imports: [
		AccordionElectionComponent,
		AnswerListComponent,
		AnswerCandidateComponent,
	],
})
export class ReviewElectionComponent implements AfterContentInit {
	readonly electionGroupIdentification = input.required<string>();
	readonly electionInformation = input.required<ElectionInformation>();
	readonly hasAbstained = input(false);

	private electionInformationAnswersSignal?: Signal<ElectionInformationAnswers | undefined>;
	readonly candidateSortMode = signal<CandidateSortMode>('selection');

	private readonly store = inject(Store);

	ngAfterContentInit(): void {
		this.electionInformationAnswersSignal = this.store.selectSignal(
			getElectionInformationAnswer({
				electionGroupIdentification: this.electionGroupIdentification(),
				electionIdentification:
					this.electionInformation().election.electionIdentification,
			}),
		);
	}

	get electionInformationAnswers(): ElectionInformationAnswers | undefined {
		return this.electionInformationAnswersSignal?.();
	}

	get selectedCandidatesCount(): number {
		return (
			this.electionInformationAnswers?.chosenCandidates.filter(
				chosenCandidate => !!chosenCandidate.candidateIdentification,
			).length ?? 0
		);
	}

	onCandidateSortChanged(mode: CandidateSortMode): void {
		this.candidateSortMode.set(mode);
	}

	// Build the list used by the template
	readonly sortedEmptyPositions = computed((): EmptyPosition[] => {
		const positionsForDisplay = [...this.electionInformation().emptyList.emptyPositions];

		if (!(this.electionInformation().lists.length > 0 && this.electionInformation().candidates.length > 0)) {
			return positionsForDisplay;
		}

		if (!this.electionInformationAnswers) {
			return positionsForDisplay;
		}

		const candidates = this.electionInformationAnswers.chosenCandidates
			.map((chosenCandidate, index) => {
				const emptyPosition = this.electionInformation().emptyList.emptyPositions[index];
				if (!emptyPosition) {
					return undefined;
				}

				const candidateDetails = this.electionInformation().candidates.find(
					candidate =>
						candidate.candidateIdentification ===
						chosenCandidate.candidateIdentification,
				);

				return {
					...chosenCandidate,
					name: `${candidateDetails?.familyName ?? ''} ${candidateDetails?.callName ?? ''}`
						.trim()
						.toLocaleLowerCase(),
					position: candidateDetails?.position,
					emptyPosition,
				};
			})
			.filter(
				(candidate): candidate is SortableChosenCandidate =>
					!!candidate && !!candidate.candidateIdentification,
			);

		const sortedChosenPositions = this.sortCandidatesForDisplay(
			candidates,
			this.candidateSortMode(),
		).map(
			chosenCandidate => chosenCandidate.emptyPosition,
		);

		const sortedChosenPositionIds = new Set(
			sortedChosenPositions.map(position => position.emptyPositionIdentification),
		);

		const remainingPositions = positionsForDisplay.filter(
			position => !sortedChosenPositionIds.has(position.emptyPositionIdentification),
		);

		// Keep empty positions at the end
		return [...sortedChosenPositions, ...remainingPositions];
	});

	sortCandidatesForDisplay(
		candidates: SortableChosenCandidate[],
		mode: CandidateSortMode,
	): SortableChosenCandidate[] {
		switch (mode) {
			case 'position':
				return [...candidates].sort((a, b) => {
					const aPosition = a.position ?? Number.POSITIVE_INFINITY;
					const bPosition = b.position ?? Number.POSITIVE_INFINITY;
					return aPosition - bPosition;
				});

			case 'alphabetical':
				return [...candidates].sort((a, b) => a.name.localeCompare(b.name));

			default:
				return candidates;
		}
	}
}
