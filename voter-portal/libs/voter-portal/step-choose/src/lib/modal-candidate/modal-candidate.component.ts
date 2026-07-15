/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	computed,
	DestroyRef,
	inject,
	signal,
	WritableSignal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
	FormControl,
	FormGroup,
	FormsModule,
	ReactiveFormsModule,
} from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { ClearableInputComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	ElectionInformation,
	Eligibility,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ModalCandidateSelectorComponent } from '../modal-candidate-selector/modal-candidate-selector.component';

@Component({
	selector: 'vp-modal-candidate',
	templateUrl: './modal-candidate.component.html',
	providers: [TranslateTextPipe],
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		CommonModule,
		ReactiveFormsModule,
		FormsModule,
		ClearableInputComponent,
		IconComponent,
		ModalCandidateSelectorComponent,
		TranslatePipe,
		TranslateTextPipe,
	],
})
export class ModalCandidateComponent implements AfterContentInit {
	readonly activeModal = inject(NgbActiveModal);
	readonly filters = new FormGroup({
		displayCandidateLine1: new FormControl<string>('', { nonNullable: true }),
		chosenCandidatesOnly: new FormControl<boolean>(false, {
			nonNullable: true,
		}),
		listIdentification: new FormControl<string | null>(null),
	});

	electionInformation!: ElectionInformation;
	allowedCandidateIds!: Set<string> | undefined;
	filteredCandidates: WritableSignal<Candidate[]> = signal([]);
	accumulationByCandidate: WritableSignal<Map<Candidate, number>> = signal(
		new Map<Candidate, number>(),
	);

	readonly totalVotesAssigned = computed(() =>
		Array.from(this.accumulationByCandidate().values()).reduce(
			(total, accumulationCount) => total + accumulationCount,
			0,
		),
	);

	readonly isSelectionFull = computed(
		() =>
			this.totalVotesAssigned() >=
			this.electionInformation.election.numberOfMandates,
	);

	private readonly destroyRef = inject(DestroyRef);
	private readonly translateTextPipe = inject(TranslateTextPipe);
	private sortedCandidates: Candidate[] = [];
	alreadySelectedCandidates = new Set<string>();
	private candidateIdsByList!: ReadonlyMap<
		List['listIdentification'],
		ReadonlySet<Candidate['candidateIdentification']>
	>;

	get displayCandidateLine1() {
		return this.filters.controls.displayCandidateLine1;
	}

	get searchResultsProperties(): object {
		return {
			resultCount: this.filteredCandidates().length,
			candidateCount: this.electionInformation.candidates.length,
			searchTerm: this.displayCandidateLine1.value,
		};
	}

	get filteredCandidatesByList(): Array<{
		list: List;
		candidates: Candidate[];
	}> {
		return this.electionInformation.lists
			.map((list) => ({
				list,
				candidates: this.filteredCandidates().filter(
					(candidate) =>
						this.candidateIdsByList
							.get(list.listIdentification)
							?.has(candidate.candidateIdentification) ?? false,
				),
			}))
			.filter((group) => group.candidates.length > 0);
	}

	ngAfterContentInit() {
		// move implicitly eligible candidates to the top of the list
		this.sortedCandidates = [
			...this.electionInformation.candidates.filter(
				(candidate) => candidate.eligibility !== Eligibility.EXPLICIT,
			),
			...this.electionInformation.candidates.filter(
				(candidate) => candidate.eligibility === Eligibility.EXPLICIT,
			),
		];

		this.filterCandidates();
		this.filters.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe(() => {
				this.filterCandidates();
			});

		if (this.electionInformation.lists.length === 0) return;

		this.candidateIdsByList = new Map(
			this.electionInformation.lists.map((list) => {
				const candidateIds = list.candidatePositions.map(
					(candidatePosition) => candidatePosition.candidateIdentification,
				);
				return [list.listIdentification, new Set(candidateIds)];
			}),
		);
	}

	toggleCandidate(candidate: Candidate): void {
		if (this.alreadySelectedCandidates.has(candidate.candidateIdentification)) {
			return;
		}

		const accumulationByCandidate = new Map(this.accumulationByCandidate());
		const candidateAccumulation = accumulationByCandidate.get(candidate) ?? 0;

		if (candidateAccumulation === 0 && !this.isSelectionFull()) {
			accumulationByCandidate.set(candidate, 1);
		} else {
			accumulationByCandidate.set(candidate, 0);
		}

		this.accumulationByCandidate.set(accumulationByCandidate);
		this.filterCandidates();
	}

	accumulateCandidate(candidate: Candidate): void {
		if (this.isSelectionFull()) return;

		const accumulationByCandidate = new Map(this.accumulationByCandidate());
		const candidateAccumulation = accumulationByCandidate.get(candidate) ?? 0;
		const maxAccumulation =
			this.electionInformation.election.candidateAccumulation;

		if (
			candidateAccumulation !== 0 &&
			candidateAccumulation !== maxAccumulation
		) {
			accumulationByCandidate.set(candidate, candidateAccumulation + 1);

			this.accumulationByCandidate.set(accumulationByCandidate);
		}
	}

	confirmSelection(): void {
		const selectedCandidates = Array.from(
			this.accumulationByCandidate().entries(),
		).flatMap(([candidate, accumulationCount]) =>
			Array.from({ length: accumulationCount }, () => candidate),
		);

		this.activeModal.close(selectedCandidates);
	}

	isAlreadySelected(candidate: Candidate): boolean {
		return this.alreadySelectedCandidates.has(
			candidate.candidateIdentification,
		);
	}

	private filterCandidates() {
		const { displayCandidateLine1, chosenCandidatesOnly, listIdentification } =
			this.filters.getRawValue();

		let candidates = this.sortedCandidates;

		const candidateIdsInSelectedList =
			listIdentification && this.candidateIdsByList.get(listIdentification);
		if (candidateIdsInSelectedList) {
			candidates = candidates.filter((candidate) =>
				candidateIdsInSelectedList.has(candidate.candidateIdentification),
			);
		}

		this.filteredCandidates.set(
			candidates.filter((candidate) => {
				const candidateText = this.translateTextPipe.transform(
					candidate.displayCandidateLine1,
				);
				const candidateAccumulation =
					this.accumulationByCandidate().get(candidate) ?? 0;

				const matchesDisplayCandidateFilter =
					!displayCandidateLine1 ||
					candidateText
						.toLowerCase()
						.includes(displayCandidateLine1.toLowerCase());
				const matchesOnlyChosenCandidatesFilter =
					!chosenCandidatesOnly || candidateAccumulation > 0;

				return (
					matchesDisplayCandidateFilter && matchesOnlyChosenCandidatesFilter
				);
			}),
		);
	}
}
