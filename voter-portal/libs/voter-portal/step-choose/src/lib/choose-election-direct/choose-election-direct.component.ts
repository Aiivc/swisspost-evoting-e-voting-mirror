/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    DestroyRef,
    effect,
    inject,
    input,
    OnInit,
    output,
    signal,
    untracked,
    viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule, NgModel, ReactiveFormsModule } from '@angular/forms';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    AccordionElectionComponent,
    AnswerComponent,
    ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    Candidate,
    ElectionInformation,
    ElectionInformationAnswers,
} from 'e-voting-libraries-ui-kit';
import { startWith } from 'rxjs';
import { ChooseElectionDirectCandidate } from '../choose-election-direct-candidate/choose-election-direct-candidate.component';
import { ChooseFormService } from '../choose-form.service';
import { WriteInInputComponent } from '../write-in-input/write-in-input.component';

@Component({
    selector: 'vp-choose-election-direct',
    templateUrl: './choose-election-direct.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [ChooseFormService],
    imports: [
        FormsModule,
        ReactiveFormsModule,
        AccordionElectionComponent,
        ElectionCandidateGroupDirective,
        ChooseElectionDirectCandidate,
        WriteInInputComponent,
        TranslatePipe,
        NgbTooltip,
        IconComponent,
        TranslationListDirective,
        AnswerComponent,
    ],
})
export class ChooseElectionDirect implements OnInit {
    readonly writeInInput = viewChild.required('writeIn', {
        read: WriteInInputComponent,
    });

    private readonly chooseFormService = inject(ChooseFormService);
    private readonly destroyRef = inject(DestroyRef);

    readonly electionInformation = input.required<ElectionInformation>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly allowedWriteIns = input.required<Set<string> | undefined>();
    readonly answerChanged = output<ElectionInformationAnswers>();

    readonly selectedCandidates = signal<Candidate[]>([]);

    readonly writeInOptions = signal<string[]>([]);
    readonly selectedWriteIns = signal<string[]>([]);
    readonly showWriteInErrors = signal<boolean>(false);

    readonly candidateById = computed(() =>
        this.electionInformation().candidates.reduce((map, candidate) => {
            return map.set(candidate.candidateIdentification, candidate);
        }, new Map<string, Candidate>()),
    );

    readonly filledPositionCount = computed(
        () => this.selectedCandidates().length + this.selectedWriteIns().length,
    );

    readonly isAtMandateLimit = computed(() => {
        return (
            this.filledPositionCount() >= this.electionInformation().emptyList.emptyPositions.length
        );
    });

    electionInformationAnswerFormGroup!: FormGroupFrom<ElectionInformationAnswers>;
    readonly writeInValue = signal('');

    constructor() {
        effect(() => {
            const allowedCandidateIds = this.allowedCandidateIds();
            untracked(() => {
                if (allowedCandidateIds && this.electionInformationAnswerFormGroup) {
                    this.removeDisallowedCandidates(allowedCandidateIds);
                }
            });
        });

        effect(() => {
            const allowedWriteIns = this.allowedWriteIns();
            untracked(() => {
                if (allowedWriteIns && this.electionInformationAnswerFormGroup) {
                    this.removeDisallowedWriteIns(allowedWriteIns);
                }
            });
        });
    }

    ngOnInit(): void {
        this.electionInformationAnswerFormGroup =
            this.chooseFormService.buildElectionInformationAnswers(this.electionInformation());

        this.electionInformationAnswerFormGroup.valueChanges
            .pipe(
                startWith(this.electionInformationAnswerFormGroup.value),
                takeUntilDestroyed(this.destroyRef),
            )
            .subscribe(() => {
                const answer = this.electionInformationAnswerFormGroup.getRawValue();

                this.answerChanged.emit(answer);
                this.syncSelectionStateFromAnswer(answer);
                this.hideWriteInErrors();
            });
    }

    toggleCandidate(index: number, shouldSelect: boolean) {
        this.selectedCandidates.update(selectedCandidates =>
            this.electionInformation().candidates.filter((candidate, i) =>
                i === index ? shouldSelect : selectedCandidates.includes(candidate),
            ),
        );

        this.resetFormPositionAligned();
    }

    toggleWriteIn(index: number, shouldSelect: boolean): void {
        const writeIn = this.writeInOptions()[index];
        if (!writeIn) {
            return;
        }

        this.selectedWriteIns.update(selectedWriteIns => {
            if (shouldSelect) {
                return selectedWriteIns.includes(writeIn)
                    ? selectedWriteIns
                    : [...selectedWriteIns, writeIn];
            }

            return selectedWriteIns.filter((selectedWriteIn) => selectedWriteIn !== writeIn);
        });

        this.resetFormPositionAligned();
    }

    addWriteInOption(writeInControl: NgModel): void {
        if (!this.writeInValue()) return;

        if (this.isAtMandateLimit()) {
            this.showWriteInErrors.set(true);
            return;
        }

        if (writeInControl.invalid) {
            this.showWriteInErrors.set(true);
            this.writeInInput().focus();
            return;
        }

        this.writeInOptions.update(options => [...options, this.writeInValue()]);
        this.writeInValue.set('');

        this.toggleWriteIn(this.writeInOptions().length - 1, true);
    }

    removeWriteInOption(index: number): void {
        const writeInToRemove = this.writeInOptions()[index];
        if (!writeInToRemove) {
            return;
        }

        this.writeInOptions.update(options => options.filter((_, i) => i !== index));
        this.selectedWriteIns.update(selectedWriteIns =>
            selectedWriteIns.filter(writeIn => writeIn !== writeInToRemove),
        );
        this.resetFormPositionAligned();
        setTimeout(() => this.writeInInput().focus());
    }

    modifyWriteInOption(index: number): void {
        const writeIn = this.writeInOptions()[index];
        this.writeInValue.set(writeIn);
        this.removeWriteInOption(index);
    }

    hideWriteInErrors(): void {
        if (this.showWriteInErrors()) {
            this.showWriteInErrors.set(false);
        }
    }

    private removeDisallowedCandidates(allowedCandidateIds: Set<string>): void {
        this.selectedCandidates.update(selectedCandidates =>
            selectedCandidates.filter(candidate =>
                allowedCandidateIds.has(candidate.candidateIdentification),
            ),
        );

        this.resetFormPositionAligned();
    }

    private removeDisallowedWriteIns(allowedWriteIns: Set<string>): void {
        const { chosenWriteIns } = this.electionInformationAnswerFormGroup.controls;

        if (!chosenWriteIns) return;

        this.writeInOptions.update(writeInOptions =>
            writeInOptions.filter(writeIn => allowedWriteIns.has(writeIn)),
        );
        this.selectedWriteIns.update(selectedWriteIns =>
            selectedWriteIns.filter(writeIn => allowedWriteIns.has(writeIn)),
        );

        this.resetFormPositionAligned();
    }

    /**
     * Resets chosenCandidates and chosenWriteIns form arrays with position-aligned values.
     * Candidates fill positions from the start, write-ins fill subsequent positions.
     * This ensures the index in chosenCandidates aligns with chosenWriteIns, as expected
     * by the voting-client's getSelectedActualVotingOptionsCandidates algorithm.
     */
    private resetFormPositionAligned(): void {
        const candidates = this.selectedCandidates();
        const writeIns = this.selectedWriteIns();
        const positionCount =
            this.electionInformation().emptyList.emptyPositions.length;

        const chosenCandidates = Array.from(
            { length: positionCount },
            (_, i) => ({
                candidateIdentification:
                    i < candidates.length
                        ? candidates[i].candidateIdentification
                        : null,
            }),
        );

        this.electionInformationAnswerFormGroup.controls.chosenCandidates.reset(
            chosenCandidates,
            { emitEvent: false },
        );

        const { chosenWriteIns } = this.electionInformationAnswerFormGroup.controls;
        if (chosenWriteIns) {
            const writeInValues = Array.from(
                { length: chosenWriteIns.length },
                (_, i) => {
                    const writeInIndex = i - candidates.length;
                    return {
                        writeIn:
                            writeInIndex >= 0 && writeInIndex < writeIns.length
                                ? writeIns[writeInIndex]
                                : null,
                    };
                },
            );

            chosenWriteIns.reset(writeInValues, { emitEvent: false });
        }

        this.electionInformationAnswerFormGroup.updateValueAndValidity({
            emitEvent: true,
        });
    }

    private syncSelectionStateFromAnswer(answer: ElectionInformationAnswers): void {
        const candidates: Candidate[] = [];

        answer.chosenCandidates.forEach(chosenCandidate => {
            const candidateId = chosenCandidate.candidateIdentification;
            const candidate = candidateId && this.candidateById().get(candidateId);
            if (candidate) candidates.push(candidate);
        });

        this.selectedCandidates.set(candidates);

        if (answer.chosenWriteIns) {
            const selectedWriteIns = answer.chosenWriteIns
                .map(({ writeIn }) => writeIn)
                .filter((writeIn): writeIn is string => !!writeIn);

            this.selectedWriteIns.set(selectedWriteIns);
            this.writeInOptions.update(writeInOptions => {
                const selectedWriteInsToAdd = selectedWriteIns.filter(
                    selectedWriteIn => !writeInOptions.includes(selectedWriteIn),
                );
                return [...writeInOptions, ...selectedWriteInsToAdd];
            });
        }
    }
}
