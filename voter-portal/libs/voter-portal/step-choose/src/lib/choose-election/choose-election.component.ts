/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	computed,
	DestroyRef,
	effect,
	ElementRef,
	inject,
	input,
	output,
	signal,
	viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
	AccordionElectionComponent,
	ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import {
	Candidate,
	ChosenCandidate,
	ElectionInformation,
	ElectionInformationAnswers,
	EmptyList,
	EmptyPosition,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { FAQService } from 'libs/voter-portal/feature-faq/src/lib/faq.service';
import { ModalCandidateComponent } from 'libs/voter-portal/step-choose/src/lib/modal-candidate/modal-candidate.component';
import { FAQSection } from 'libs/voter-portal/util-types/src/lib/faq-section';
import { FormGroupFrom } from 'libs/voter-portal/util-types/src/lib/forms';
import { startWith } from 'rxjs';
import { ChooseElectionCandidateComponent } from '../choose-election-candidate/choose-election-candidate.component';
import { ChooseElectionEmptyPositionComponent } from '../choose-election-empty-position/choose-election-empty-position.component';
import { ChooseElectionListComponent } from '../choose-election-list/choose-election-list.component';
import { ChooseElectionWriteInComponent } from '../choose-election-write-in/choose-election-write-in.component';
import { ChooseFormService } from '../choose-form.service';

@Component({
	selector: 'vp-choose-election',
	templateUrl: './choose-election.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	providers: [ChooseFormService],
	imports: [
		ReactiveFormsModule,
		TranslatePipe,
		TranslateTextPipe,
		IconComponent,
		AccordionElectionComponent,
		ChooseElectionListComponent,
		ChooseElectionCandidateComponent,
		ChooseElectionEmptyPositionComponent,
		ElectionCandidateGroupDirective,
		ChooseElectionWriteInComponent,
	],
})
export class ChooseElectionComponent implements AfterContentInit {
	private readonly electionAccordion = viewChild(AccordionElectionComponent, {
		read: ElementRef,
	});

	private readonly chooseFormService = inject(ChooseFormService);
	private readonly destroyRef = inject(DestroyRef);
	private readonly faqService = inject(FAQService);
	private readonly modalService = inject(NgbModal);

	readonly electionInformation = input.required<ElectionInformation>();
	readonly allowedCandidateIds = input.required<Set<string> | undefined>();
	readonly allowedWriteIns = input.required<Set<string> | undefined>();
	readonly answerChanged = output<ElectionInformationAnswers>();

	readonly candidates = signal<Candidate[]>([]);
	readonly newCandidates = signal<Set<Candidate>>(new Set());
	readonly newAccumulatedIndex = signal<number | null>(null);
	readonly writeIns = signal<FormControl<string | null>[]>([]);

	readonly emptyPositions = computed<EmptyPosition[]>(() =>
		this.electionInformation().emptyList.emptyPositions.filter(
			(_, index) => index >= this.filledPositionCount(),
		),
	);

	hasSelectedList = signal(false);

	readonly candidateById = computed(() =>
		this.electionInformation().candidates.reduce((map, candidate) => {
			return map.set(candidate.candidateIdentification, candidate);
		}, new Map<string, Candidate>()),
	);

	readonly filledPositionCount = computed(
		() => this.candidates().length + this.writeIns().length,
	);

	electionInformationAnswerFormGroup!: FormGroupFrom<ElectionInformationAnswers>;

	constructor() {
		effect(() => {
			const allowedCandidateIds = this.allowedCandidateIds();
			if (allowedCandidateIds && this.electionInformationAnswerFormGroup) {
				this.removeDisallowedCandidates(allowedCandidateIds);
			}
		});
	}

	ngAfterContentInit(): void {
		this.electionInformationAnswerFormGroup =
			this.chooseFormService.buildElectionInformationAnswers(
				this.electionInformation(),
			);

		this.hasSelectedList.set(this.electionInformation().lists.length === 0);

		this.electionInformationAnswerFormGroup.valueChanges
			.pipe(
				startWith(this.electionInformationAnswerFormGroup.value),
				takeUntilDestroyed(this.destroyRef),
			)
			.subscribe(() => {
				const electionInformationAnswer =
					this.electionInformationAnswerFormGroup.getRawValue();

				this.answerChanged.emit(electionInformationAnswer);

				this.syncSelectionStateFromAnswer(electionInformationAnswer);
			});

		const chosenListControl =
			this.electionInformationAnswerFormGroup.controls.chosenList;
		if (chosenListControl) {
			let isInitialEmission = true;
			chosenListControl.controls.listIdentification.valueChanges
				.pipe(
					startWith(chosenListControl.controls.listIdentification.value),
					takeUntilDestroyed(this.destroyRef),
				)
				.subscribe((listId) => {
					if (
						isInitialEmission &&
						listId === this.electionInformation().emptyList.listIdentification
					) {
						this.hasSelectedList.set(false);
					} else {
						this.hasSelectedList.set(!!listId);
					}

					isInitialEmission = false;
				});
		}
	}

	showWriteInsFAQ(): void {
		this.faqService.showFAQ(FAQSection.HowToUseWriteIns);
	}

	selectList(list: List | EmptyList): void {
		const { chosenList, chosenCandidates } =
			this.electionInformationAnswerFormGroup.controls;

		chosenList?.reset(list);
		if (list && 'candidatePositions' in list) {
			chosenCandidates.reset(list?.candidatePositions);
		}
	}

	removeWriteIn(writeIn: FormControl<string | null>): void {
		this.writeIns.update((writeIns) => writeIns.filter((w) => w !== writeIn));

		this.focusElement('.btn-delete', '.btn-add');
	}

	markCandidateAnimated(candidate: Candidate, index: number): void {
		this.newCandidates.update((set) => {
			const next = new Set(set);
			next.delete(candidate);
			return next;
		});
		if (this.newAccumulatedIndex() === index) {
			this.newAccumulatedIndex.set(null);
		}
	}

	accumulateCandidate(index: number): void {
		this.updateChosenCandidates((chosenCandidates) => {
			chosenCandidates.splice(index, 0, chosenCandidates[index]);
		});
		this.newAccumulatedIndex.set(index);
	}

	deleteCandidate(index: number): void {
		this.updateChosenCandidates((chosenCandidates) => {
			chosenCandidates.splice(index, 1);
		});

		this.focusElement('.btn-delete', '.btn-add');
	}

	openCandidateSelectionModal() {
		const modalOptions = {
			fullscreen: 'lg',
			size: 'lg',
			modalDialogClass: 'selection-modal',
		};

		const { componentInstance, result } = this.modalService.open(
			ModalCandidateComponent,
			modalOptions,
		);

		componentInstance.electionInformation = this.electionInformation();
		componentInstance.allowedCandidateIds = this.allowedCandidateIds();
		componentInstance.alreadySelectedCandidates = new Set(
			this.candidates().map((c) => c.candidateIdentification),
		);

		componentInstance.accumulationByCandidate.set(
			this.candidates().reduce((map, candidate) => {
				const numberOfMandates = map.get(candidate) ?? 0;
				return map.set(candidate, numberOfMandates + 1);
			}, new Map()),
		);

		result
			.then((selectedCandidates: Candidate[]) => {
				if (selectedCandidates) {
					this.applySelectedCandidates(selectedCandidates);
				}
			})
			.catch(() => {
				/* do nothing when modal is dismissed */
			});
	}

	/**
	 * Fills the candidate positions from the array of selected candidates
	 */
	applySelectedCandidates(candidates: Candidate[]): void {
		const previousCandidates = new Set(this.candidates());

		const emptyPositions = this.electionInformation().emptyList.emptyPositions;
		const newChosenCandidates: ChosenCandidate[] = emptyPositions.map(
			(_, index) => {
				const candidate = candidates[index];
				return candidate
					? {
							candidateIdentification: candidate.candidateIdentification,
						}
					: ({} as ChosenCandidate);
			},
		);

		this.electionInformationAnswerFormGroup.controls.chosenCandidates.reset(
			newChosenCandidates,
		);

		const newlyAdded = new Set(
			this.candidates().filter((c) => !previousCandidates.has(c)),
		);
		this.newCandidates.set(newlyAdded);
	}

	private updateChosenCandidates(
		mutator: (chosenCandidates: Array<Partial<ChosenCandidate>>) => void,
	): void {
		const { chosenCandidates } =
			this.electionInformationAnswerFormGroup.controls;

		const newValue = Array.from(chosenCandidates.value);
		mutator(newValue);

		chosenCandidates.reset(newValue);
	}

	private removeDisallowedCandidates(allowedCandidateIds: Set<string>): void {
		const { chosenCandidates } =
			this.electionInformationAnswerFormGroup.controls;

		const newValue = Array.from(chosenCandidates.value);
		const removedCandidates: Candidate[] = [];

		newValue.forEach((chosenCandidate) => {
			const id = chosenCandidate.candidateIdentification;
			if (id && !allowedCandidateIds.has(id)) {
				chosenCandidate.candidateIdentification = null;
				if ('candidateListIdentification' in chosenCandidate) {
					chosenCandidate.candidateListIdentification = null;
				}

				const candidate = this.candidateById().get(id);
				if (candidate) removedCandidates.push(candidate);
			}
		});

		chosenCandidates.reset(newValue);
		if (removedCandidates.length === 0) return;
	}

	private syncSelectionStateFromAnswer(
		electionInformationAnswer: ElectionInformationAnswers,
	): void {
		const { chosenCandidates } = electionInformationAnswer;

		const candidates: Candidate[] = [];

		chosenCandidates.forEach((chosenCandidate) => {
			const candidateId = chosenCandidate.candidateIdentification;

			const candidate = candidateId && this.candidateById().get(candidateId);
			if (candidate) candidates.push(candidate);
		});

		this.candidates.set(candidates);
	}

	private focusElement(selector: string, fallbackSelector: string) {
		setTimeout(() => {
			const host: HTMLElement = this.electionAccordion()?.nativeElement;

			if (!host) return;

			const element = host.querySelector<HTMLElement>(selector);
			if (element) {
				element.focus();
			} else {
				const fallbackElement =
					host.querySelector<HTMLElement>(fallbackSelector);
				fallbackElement?.focus();
			}
		});
	}
}
