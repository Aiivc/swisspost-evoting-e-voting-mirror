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
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    AccordionElectionComponent,
    AnswerComponent,
    ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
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
import { ChooseElectionListComponent } from '../choose-election-list/choose-election-list.component';
import { ChooseElectionWriteInComponent } from '../choose-election-write-in/choose-election-write-in.component';
import { ChooseFormService } from '../choose-form.service';

function isInViewport(element: HTMLElement): boolean {
    const rect = element.getBoundingClientRect();
    return (
        rect.top >= 0 &&
        rect.left >= 0 &&
        rect.bottom <= window.innerHeight &&
        rect.right <= window.innerWidth
    );
}

@Component({
    selector: 'vp-choose-election',
    templateUrl: './choose-election.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [ChooseFormService, TranslateTextPipe],
    imports: [
        AnswerComponent,
        ReactiveFormsModule,
        TranslatePipe,
        TranslateTextPipe,
        IconComponent,
        AccordionElectionComponent,
        ChooseElectionListComponent,
        ChooseElectionCandidateComponent,
        ElectionCandidateGroupDirective,
        ChooseElectionWriteInComponent,
    ],
})
export class ChooseElectionComponent implements AfterContentInit {
    private readonly electionAccordion = viewChild(AccordionElectionComponent, {
        read: ElementRef,
    });

    private readonly chooseFormService = inject(ChooseFormService);
    private readonly confirmationService = inject(ConfirmationService);
    private readonly destroyRef = inject(DestroyRef);
    private readonly faqService = inject(FAQService);
    private readonly modalService = inject(NgbModal);
    private readonly translateService = inject(TranslateService);
    private readonly translateTextPipe = inject(TranslateTextPipe);

    readonly electionInformation = input.required<ElectionInformation>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly allowedWriteIns = input.required<Set<string> | undefined>();
    readonly answerChanged = output<ElectionInformationAnswers>();

    readonly candidates = signal<Candidate[]>([]);
    readonly selectedActualList = signal<List | EmptyList | undefined>(undefined);
    readonly canRestoreOriginalList = signal(false);
    readonly writeIns = signal<FormControl<string | null>[]>([]);
    readonly shouldAnimateCandidateEntry = signal<boolean>(false);
    readonly hasSelectedList = signal(false);
    readonly liveAnnouncement = signal('');

    readonly emptyPositions = computed<EmptyPosition[]>(() =>
        this.electionInformation().emptyList.emptyPositions.filter(
            (_, index) => index >= this.filledPositionCount(),
        ),
    );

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
            this.chooseFormService.buildElectionInformationAnswers(this.electionInformation());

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
                this.syncSelectedListState(electionInformationAnswer);
            });

        const chosenListControl = this.electionInformationAnswerFormGroup.controls.chosenList;
        if (chosenListControl) {
            const listIdentification = chosenListControl.controls.listIdentification;
            listIdentification.valueChanges
                .pipe(startWith(listIdentification.value), takeUntilDestroyed(this.destroyRef))
                .subscribe(listId => {
                    if (
                        listIdentification.pristine &&
                        listId === this.electionInformation().emptyList.listIdentification
                    ) {
                        this.hasSelectedList.set(false);
                    } else {
                        this.hasSelectedList.set(!!listId);
                    }
                });
        }
    }

    showWriteInsFAQ(): void {
        this.faqService.showFAQ(FAQSection.HowToUseWriteIns);
    }

    selectList(list: List | EmptyList): void {
        const { chosenList, chosenCandidates } = this.electionInformationAnswerFormGroup.controls;

        if (chosenList) {
            chosenList.patchValue({ listIdentification: list.listIdentification });
            chosenList.controls.listIdentification.markAsDirty();
        }

        if (list && 'candidatePositions' in list) {
            chosenCandidates.reset(list?.candidatePositions);
        } else {
            // If empty list is selected, delete all chosen candidates
            chosenCandidates.reset();
        }
    }

    restoreOriginalList(): void {
        const selectedActualList = this.selectedActualList();
        if (!selectedActualList) return;

        this.confirmationService
            .confirm({
                title: 'listandcandidates.restoreoriginallistquestion.title',
                content: [
                    'listandcandidates.restoreoriginallistquestion.text',
                    'listandcandidates.restoreoriginallistquestion.confirm',
                ],
                confirmLabel: 'listandcandidates.restoreoriginallistquestion.yes',
            })
            .subscribe(confirmed => {
                if (confirmed) {
                    this.selectList(selectedActualList);
                    this.announce(
                        this.translateService.instant('listandcandidates.liveregion.listrestored'),
                    );
                    // Restore button is now gone → focus the first candidate if there are any, or the button to select candidates if list is empty
                    setTimeout(() => {
                        if (this.candidates().length > 0) {
                            this.focusFirstNewCandidate(0);
                        } else {
                            const host: HTMLElement = this.electionAccordion()?.nativeElement;
                            const id = `select-candidates-btn-${this.electionInformation().election.electionIdentification}`;
                            host?.querySelector<HTMLElement>(`#${id}`)?.focus();
                        }
                    });
                }
            });
    }

    removeWriteIn(writeIn: FormControl<string | null>): void {
        this.writeIns.update(writeIns => writeIns.filter(w => w !== writeIn));
    }

    accumulateCandidate(index: number): void {
        const candidateName = this.translateTextPipe.transform(
            this.candidates()[index].displayCandidateLine1,
        );

        this.updateChosenCandidates(chosenCandidates => {
            chosenCandidates.splice(index, 0, chosenCandidates[index]);
        });

        this.announce(
            `${this.translateService.instant('listandcandidates.accumulationcomplete.screenreader')} ${candidateName}`,
        );
    }

    deleteCandidate(index: number): void {
        const candidateName = this.translateTextPipe.transform(
            this.candidates()[index].displayCandidateLine1,
        );

        this.updateChosenCandidates(chosenCandidates => {
            chosenCandidates.splice(index, 1);
        });

        // If minimalCandidateSelectionInList equals 1 and no candidates are selected,
        // set selected list to empty list.
        if (
            this.electionInformation().election.minimalCandidateSelectionInList === 1 &&
            this.filledPositionCount() === 0
        ) {
            this.selectList(this.electionInformation().emptyList);
        }

        this.announce(
            `${this.translateService.instant('listandcandidates.clearcomplete.screenreader')} ${candidateName}`,
        );

        this.focusElement(index);
    }

    openCandidateSelectionModal() {
        const { chosenCandidates } = this.electionInformationAnswerFormGroup.controls;
        const readonlyCandidates = chosenCandidates
            .getRawValue()
            .filter(c => !!c.candidateIdentification);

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
        componentInstance.readonlyCandidates = readonlyCandidates;

        result
            .then((addedCandidates: ChosenCandidate[]) => {
                this.shouldAnimateCandidateEntry.set(true);
                chosenCandidates.reset([...readonlyCandidates, ...addedCandidates]);

                const candidateNames = addedCandidates
                    .map(
                        c =>
                            c.candidateIdentification &&
                            this.candidateById().get(c.candidateIdentification),
                    )
                    .filter((c): c is Candidate => !!c)
                    .map(c => this.translateTextPipe.transform(c.displayCandidateLine1));

                if (candidateNames.length > 0) {
                    this.announce(
                        `${this.translateService.instant('listandcandidates.choosecomplete.screenreader')} ${candidateNames.join(', ')}`,
                    );
                }

                setTimeout(() => {
                    this.showNewCandidate();
                    this.shouldAnimateCandidateEntry.set(false);

                    if (addedCandidates.length > 0 && this.emptyPositions().length === 0) {
                        // Select button is now gone → focus on the first newly added element
                        this.focusFirstNewCandidate(readonlyCandidates.length);
                    }
                });
            })
            .catch(() => {
                /* do nothing when modal is dismissed */
            });
    }

    private focusFirstNewCandidate(index: number): void {
        const host: HTMLElement = this.electionAccordion()?.nativeElement;
        if (!host) return;

        const candidateElements = Array.from(
            host.querySelectorAll<HTMLElement>('vp-choose-election-candidate'),
        );
        const targetCandidate = candidateElements[index];
        if (!targetCandidate) return;

        targetCandidate.querySelector<HTMLElement>('.btn-delete')?.focus();
    }

    private showNewCandidate(): void {
        const animatedEl = this.electionAccordion()?.nativeElement.querySelector(
            '.candidate-entry-animated',
        );

        if (animatedEl && !isInViewport(animatedEl)) {
            animatedEl.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
    }

    private updateChosenCandidates(
        mutator: (chosenCandidates: Array<Partial<ChosenCandidate>>) => void,
    ): void {
        const { chosenCandidates } = this.electionInformationAnswerFormGroup.controls;

        const newValue = Array.from(chosenCandidates.value);
        mutator(newValue);

        chosenCandidates.reset(newValue);
    }

    private removeDisallowedCandidates(allowedCandidateIds: Set<string>): void {
        const { chosenCandidates } = this.electionInformationAnswerFormGroup.controls;

        const newValue = Array.from(chosenCandidates.value);
        const removedCandidates: Candidate[] = [];

        newValue.forEach(chosenCandidate => {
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

        chosenCandidates.forEach(chosenCandidate => {
            const candidateId = chosenCandidate.candidateIdentification;

            const candidate = candidateId && this.candidateById().get(candidateId);
            if (candidate) candidates.push(candidate);
        });

        this.candidates.set(candidates);
    }

    private syncSelectedListState(electionInformationAnswer: ElectionInformationAnswers): void {
        const listId = electionInformationAnswer.chosenList?.listIdentification;
        const electionInformation = this.electionInformation();
        const selectedActualList =
            listId === electionInformation.emptyList.listIdentification
                ? electionInformation.emptyList
                : electionInformation.lists.find(list => list.listIdentification === listId);

        this.selectedActualList.set(selectedActualList);
        // Show restore button only when a selected list exists and candidates differ from that list baseline.
        this.canRestoreOriginalList.set(
            !!selectedActualList &&
                !this.hasSameCandidatesAsSelectedList(
                    selectedActualList,
                    electionInformationAnswer.chosenCandidates,
                ),
        );
    }

    // Compare selected candidates with the selected list, considering order
    private hasSameCandidatesAsSelectedList(
        list: List | EmptyList,
        chosenCandidates: ChosenCandidate[],
    ): boolean {
        if ('candidatePositions' in list) {
            const listCandidateIds = list.candidatePositions.map(
                candidatePosition => candidatePosition.candidateIdentification,
            );
            const chosenCandidateIds = chosenCandidates
                .map(chosenCandidate => chosenCandidate.candidateIdentification)
                .filter((candidateId): candidateId is string => !!candidateId);

            if (listCandidateIds.length !== chosenCandidateIds.length) return false;

            return listCandidateIds.every(
                (candidateId, index) => chosenCandidateIds[index] === candidateId,
            );
        }

        // For empty list, candidates match only if no candidate is selected
        return chosenCandidates.every(chosenCandidate => !chosenCandidate.candidateIdentification);
    }

    private announce(message: string): void {
        this.liveAnnouncement.set('');
        setTimeout(() => this.liveAnnouncement.set(message));
    }

    private focusElement(deleteButtonIndex?: number) {
        setTimeout(() => {
            const host: HTMLElement = this.electionAccordion()?.nativeElement;

            if (!host) return;

            const deleteButtons = Array.from(host.querySelectorAll<HTMLElement>('.btn-delete'));

            if (deleteButtons.length > 0) {
                const targetIndex =
                    deleteButtonIndex === undefined
                        ? 0
                        : Math.min(Math.max(deleteButtonIndex, 0), deleteButtons.length - 1);

                deleteButtons[targetIndex].focus();
                return;
            }

            const addButton = host.querySelector<HTMLElement>('.btn-add');
            addButton?.focus();
        });
    }
}
