/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    DestroyRef,
    effect,
    ElementRef,
    inject,
    input,
    linkedSignal,
    OnInit,
    output,
    signal,
    viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    AccordionElectionComponent,
    AnswerComponent,
    ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { getCandidateDisplayName } from '@vp/voter-portal-util-helpers';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    Candidate,
    ChosenCandidate,
    ChosenWriteIn,
    ElectionInformation,
    ElectionInformationAnswers,
    EmptyList,
    List,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { firstValueFrom, startWith } from 'rxjs';
import { ChooseElectionCandidateComponent } from '../choose-election-candidate/choose-election-candidate.component';
import { ChooseElectionListComponent } from '../choose-election-list/choose-election-list.component';
import {
    ChooseElectionPositionComponent,
    DeletionEvent,
} from '../choose-election-position/choose-election-position.component';
import { ChooseFormService } from '../choose-form.service';
import { ModalCandidateComponent } from '../modal-candidate/modal-candidate.component';
import { WriteInSelectorComponent } from '../write-in-selector/write-in-selector.component';

enum FeedbackMessage {
    Added = 'listandcandidates.choosecomplete.screenreader',
    Accumulated = 'listandcandidates.accumulationcomplete.screenreader',
    Removed = 'listandcandidates.clearcomplete.screenreader',
    Disallowed = 'listandcandidates.cleardisallowed.screenreader',
    ListRestored = 'listandcandidates.liveregion.listrestored',
}
type Feedback = { key: FeedbackMessage; positions: FilledPosition[] };

type FilledCandidate = ChosenCandidate & { candidateIdentification: string };
type FilledWriteIn = ChosenWriteIn & { writeIn: string };
type FilledPosition = FilledCandidate | FilledWriteIn;

function isChosenCandidate(item: FilledPosition): item is FilledCandidate;
function isChosenCandidate(item: ChosenCandidate | ChosenWriteIn): item is ChosenCandidate {
    return 'candidateIdentification' in item;
}

function isChosenWriteIn(item: FilledPosition): item is FilledWriteIn;
function isChosenWriteIn(item: ChosenCandidate | ChosenWriteIn): item is ChosenWriteIn {
    return 'writeIn' in item;
}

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
        ChooseElectionPositionComponent,
        ElectionCandidateGroupDirective,
        ChooseElectionCandidateComponent,
        WriteInSelectorComponent,
    ],
})
export class ChooseElectionComponent implements OnInit {
    private readonly electionAccordion = viewChild(AccordionElectionComponent, {
        read: ElementRef,
    });

    private readonly chooseFormService = inject(ChooseFormService);
    private readonly modalService = inject(NgbModal);
    private readonly destroyRef = inject(DestroyRef);
    private readonly confirmationService = inject(ConfirmationService);

    readonly electionInformation = input.required<ElectionInformation>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly allowedWriteIns = input.required<Set<string> | undefined>();
    readonly answerChanged = output<ElectionInformationAnswers>();

    electionInformationForm!: FormGroupFrom<ElectionInformationAnswers>;
    private readonly electionInformationAnswers = signal<ElectionInformationAnswers | null>(null);

    readonly screenReaderFeedback = signal<Feedback | null>(null);
    readonly shouldAnimateCandidateEntry = signal(false);

    readonly isChosenCandidate = isChosenCandidate;
    readonly isChosenWriteIn = isChosenWriteIn;

    readonly listById = computed(() => {
        const emptyList = this.electionInformation().emptyList;
        return this.electionInformation().lists.reduce(
            (map, list) => {
                return map.set(list.listIdentification, list);
            },
            new Map<string, List | EmptyList>([[emptyList.listIdentification, emptyList]]),
        );
    });

    readonly candidateById = computed(() =>
        this.electionInformation().candidates.reduce((map, candidate) => {
            return map.set(candidate.candidateIdentification, candidate);
        }, new Map<string, Candidate>()),
    );

    readonly screenReaderCandidateNames = computed(() =>
        (this.screenReaderFeedback()?.positions ?? []).map(position => {
            if (!isChosenCandidate(position)) return undefined;
            const candidate = this.candidateById().get(position.candidateIdentification);
            return (
                candidate &&
                getCandidateDisplayName(
                    this.electionInformation(),
                    candidate,
                    position.candidateListIdentification,
                )
            );
        }),
    );

    readonly filledPositions = linkedSignal<ElectionInformationAnswers | null, FilledPosition[]>({
        source: this.electionInformationAnswers,
        computation: (answers, previous) => {
            // Reuses the previous positions so references stay stable
            const previousPositions = [...(previous?.value ?? [])];
            const { chosenCandidates, chosenWriteIns } = answers ?? {};

            return (chosenCandidates ?? [])
                .map((candidate, index): FilledPosition | null => {
                    if (candidate.candidateIdentification) return candidate as FilledCandidate;
                    const writeIn = chosenWriteIns?.[index];
                    return writeIn?.writeIn ? (writeIn as FilledWriteIn) : null;
                })
                .filter((position): position is FilledPosition => position !== null)
                .map(position => {
                    const matchIndex = previousPositions.findIndex(other =>
                        this.isSamePosition(position, other),
                    );
                    return matchIndex === -1
                        ? position
                        : previousPositions.splice(matchIndex, 1)[0];
                });
        },
    });

    readonly selectedList = computed(() => {
        const { chosenList } = this.electionInformationAnswers() ?? {};
        return chosenList && this.listById().get(chosenList.listIdentification);
    });

    readonly canRestoreList = computed(() => {
        const list = this.selectedList();
        return !!list && !this.haveSameCandidates(list, this.filledPositions());
    });

    readonly selectedCandidates = computed(() => {
        return this.filledPositions()
            .map(candidate => {
                const candidateId = isChosenCandidate(candidate)
                    ? candidate.candidateIdentification
                    : '';
                return this.candidateById().get(candidateId);
            })
            .filter((candidate): candidate is Candidate => !!candidate);
    });

    readonly showCandidates = computed(() => {
        const { chosenList } = this.electionInformationAnswers() ?? {};
        return !chosenList || this.electionInformationForm.dirty;
    });

    readonly emptyPositionCount = computed(
        () => this.electionInformation().election.numberOfMandates - this.filledPositions().length,
    );

    constructor() {
        effect(() => {
            const allowedCandidateIds = this.allowedCandidateIds();
            if (allowedCandidateIds && this.electionInformationForm) {
                this.removeDisallowedCandidates(allowedCandidateIds);
            }
        });
    }

    ngOnInit(): void {
        this.electionInformationForm = this.chooseFormService.buildElectionInformationAnswers(
            this.electionInformation(),
        );

        this.electionInformationForm.valueChanges
            .pipe(
                startWith(this.electionInformationForm.value),
                takeUntilDestroyed(this.destroyRef),
            )
            .subscribe(() => {
                const answers = this.electionInformationForm.getRawValue();

                this.electionInformationAnswers.set(answers);
                this.answerChanged.emit(answers);
            });
    }

    selectList(list: List | EmptyList) {
        const { chosenList, chosenCandidates, chosenWriteIns } =
            this.electionInformationForm.controls;

        if (!chosenList) return;

        chosenList.setValue({ listIdentification: list.listIdentification });

        const newCandidatePositions = this.isEmptyList(list) ? [] : list.candidatePositions;
        chosenCandidates.reset(newCandidatePositions);
        chosenWriteIns?.reset();
    }

    restoreList() {
        const list = this.selectedList();
        if (!list) return;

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
                if (!confirmed) return;

                this.selectList(list);
                this.setFeedback(FeedbackMessage.ListRestored, []);
                this.focusElement('.btn');
            });
    }

    resetEmptyList() {
        this.selectList(this.electionInformation().emptyList);
        this.focusElement('.btn');
    }

    deleteCandidate(index: number) {
        const filledPositions = [...this.filledPositions()];
        filledPositions.splice(index, 1);

        this.updateAnswer(filledPositions, FeedbackMessage.Removed);

        this.focusElement(`.candidate:nth-child(${index + 2}) .btn-delete`);
    }

    async handleDeletion(deletion: DeletionEvent, index: number): Promise<void> {
        const isEmptyListSelected = this.isEmptyList(this.selectedList());
        const isMinimalSelectionReached =
            this.filledPositions().length ===
            this.electionInformation().election.minimalCandidateSelectionInList;

        const shouldResetList = !isEmptyListSelected && isMinimalSelectionReached;

        if (shouldResetList) {
            const confirmed = await firstValueFrom(
                this.confirmationService.confirm({
                    title: 'listandcandidates.clearconfirm.title',
                    content: ['listandcandidates.clearconfirm.message'],
                    confirmLabel: 'listandcandidates.clearconfirm.confirm',
                }),
                { defaultValue: false },
            );

            if (!confirmed) return;

            await deletion.animate();
            this.resetEmptyList();
        } else {
            await deletion.animate();
            this.deleteCandidate(index);
        }
    }

    accumulateCandidate(index: number) {
        const filledPositions = [...this.filledPositions()];
        const accumulatedCandidate = filledPositions[index];

        filledPositions.splice(index, 0, accumulatedCandidate);

        this.updateAnswer(filledPositions, FeedbackMessage.Accumulated);
    }

    openCandidateSelection() {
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
        componentInstance.allowedWriteIns = this.allowedWriteIns();
        componentInstance.readonlyCandidates = this.filledPositions().filter(isChosenCandidate);
        componentInstance.readonlyWriteIns = this.filledPositions().filter(isChosenWriteIn);

        result
            .then((selection: FilledPosition[]) => {
                this.shouldAnimateCandidateEntry.set(true);
                this.updateAnswer([...this.filledPositions(), ...selection], FeedbackMessage.Added);

                setTimeout(() => {
                    this.showNewCandidate();
                    this.shouldAnimateCandidateEntry.set(false);
                    this.focusElement('.btn-add', '.candidate:last-child .btn-delete');
                });
            })
            .catch(() => {
                /* do nothing when modal is dismissed */
            });
    }

    private updateAnswer(filledPositions: FilledPosition[], feedbackKey: FeedbackMessage) {
        const previousPositions = this.filledPositions();
        const { chosenCandidates, chosenWriteIns } = this.electionInformationForm.controls;

        if (chosenWriteIns) {
            const writeIns = filledPositions.map(filledPosition =>
                isChosenWriteIn(filledPosition) ? filledPosition : { writeIn: null },
            );

            chosenWriteIns.reset(writeIns, { emitEvent: false });
        }

        const candidates = filledPositions.map(filledPosition =>
            isChosenCandidate(filledPosition) ? filledPosition : { candidateIdentification: null },
        );

        chosenCandidates.reset(candidates);

        this.setFeedback(feedbackKey, this.getChangedPositions(previousPositions, filledPositions));
    }

    private isEmptyList(list: List | EmptyList | undefined): list is EmptyList {
        if (!list) return false;
        return list.listIdentification === this.electionInformation().emptyList.listIdentification;
    }

    private removeDisallowedCandidates(allowedCandidateIds: Set<string>): void {
        const remainingPositions = this.filledPositions().filter(
            position =>
                isChosenWriteIn(position) ||
                allowedCandidateIds.has(position.candidateIdentification),
        );

        if (remainingPositions.length === this.filledPositions().length) return;

        this.updateAnswer(remainingPositions, FeedbackMessage.Disallowed);
    }

    private setFeedback(key: FeedbackMessage, positions: FilledPosition[]): void {
        // Reset then set so identical consecutive messages are re-announced.
        this.screenReaderFeedback.set(null);
        setTimeout(() => this.screenReaderFeedback.set({ key, positions }));
    }

    private showNewCandidate(): void {
        const animatedEl = this.electionAccordion()?.nativeElement.querySelector(
            '.candidate-entry-animated',
        );

        if (animatedEl && !isInViewport(animatedEl)) {
            animatedEl.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
    }

    private haveSameCandidates(list: List | EmptyList, filledPositions: FilledPosition[]): boolean {
        const listPositions = this.isEmptyList(list) ? [] : list.candidatePositions;
        return (
            listPositions.length === filledPositions.length &&
            listPositions.every((position, index) =>
                this.isSamePosition(position, filledPositions[index]),
            )
        );
    }

    private getChangedPositions(
        previousPositions: FilledPosition[],
        newPositions: FilledPosition[],
    ): FilledPosition[] {
        const [shorterSelection, longerSelection] =
            newPositions.length < previousPositions.length
                ? [newPositions, previousPositions]
                : [previousPositions, newPositions];

        const remainingMatches = [...shorterSelection];
        return longerSelection.filter(position => {
            const matchIndex = remainingMatches.findIndex(other =>
                this.isSamePosition(position, other),
            );

            if (matchIndex === -1) return true;

            remainingMatches.splice(matchIndex, 1);
            return false;
        });
    }

    private isSamePosition(positionA: FilledPosition, positionB: FilledPosition): boolean {
        if (isChosenCandidate(positionA) && isChosenCandidate(positionB)) {
            return positionA.candidateIdentification === positionB.candidateIdentification;
        }
        if (isChosenWriteIn(positionA) && isChosenWriteIn(positionB)) {
            return positionA.writeIn === positionB.writeIn;
        }

        return false;
    }

    private focusElement(selector: string, fallbackSelector?: string): void {
        const host: HTMLElement | undefined = this.electionAccordion()?.nativeElement;
        if (!host) return;

        let element = host.querySelector<HTMLElement>(selector);

        if (!element && fallbackSelector) {
            element = host.querySelector<HTMLElement>(fallbackSelector);
        }

        element?.focus({ preventScroll: true });
    }
}
