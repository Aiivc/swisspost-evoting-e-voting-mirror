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
import { ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    AccordionElectionComponent,
    ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    Candidate,
    ChosenWriteIn,
    ElectionInformation,
    ElectionInformationAnswers,
} from 'e-voting-libraries-ui-kit';
import { startWith } from 'rxjs';
import { ChooseElectionDirectCandidate } from '../choose-election-direct-candidate/choose-election-direct-candidate.component';
import { ChooseFormService } from '../choose-form.service';
import { WriteInInputComponent } from '../write-in-input/write-in-input.component';
import { WriteInSelectorComponent } from '../write-in-selector/write-in-selector.component';

@Component({
    selector: 'vp-choose-election-direct',
    templateUrl: './choose-election-direct.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [ChooseFormService],
    imports: [
        ReactiveFormsModule,
        AccordionElectionComponent,
        ElectionCandidateGroupDirective,
        ChooseElectionDirectCandidate,
        WriteInInputComponent,
        WriteInSelectorComponent,
        IconComponent,
        TranslatePipe,
    ],
})
export class ChooseElectionDirect implements OnInit {
    private readonly writeInInput = viewChild(WriteInInputComponent);
    private readonly chooseFormService = inject(ChooseFormService);
    private readonly destroyRef = inject(DestroyRef);

    readonly electionInformation = input.required<ElectionInformation>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly allowedWriteIns = input.required<Set<string> | undefined>();
    readonly answerChanged = output<ElectionInformationAnswers>();

    private electionInformationForm!: FormGroupFrom<ElectionInformationAnswers>;
    private readonly electionInformationAnswers = signal<ElectionInformationAnswers | null>(null);

    readonly writeInOptions = signal<{ text: string; selected: boolean }[]>([]);
    readonly alertPosition = signal<{ x: number; y: number } | null>(null);

    readonly candidateById = computed(() =>
        this.electionInformation().candidates.reduce((map, candidate) => {
            return map.set(candidate.candidateIdentification, candidate);
        }, new Map<string, Candidate>()),
    );

    readonly selectedCandidates = computed(() => {
        const chosenCandidates = this.electionInformationAnswers()?.chosenCandidates ?? [];
        return chosenCandidates
            .map(candidate => {
                const candidateId = candidate.candidateIdentification;
                return candidateId ? this.candidateById().get(candidateId) : undefined;
            })
            .filter((candidate): candidate is Candidate => !!candidate);
    });

    readonly selectedWriteIns = computed(() => {
        const chosenWriteIns = this.electionInformationAnswers()?.chosenWriteIns ?? [];
        return chosenWriteIns
            .map(({ writeIn }) => writeIn)
            .filter((writeIn): writeIn is string => !!writeIn);
    });

    readonly filledPositionCount = computed(
        () => this.selectedCandidates().length + this.selectedWriteIns().length,
    );

    readonly isAtMandateLimit = computed(() => {
        return (
            this.filledPositionCount() >= this.electionInformation().emptyList.emptyPositions.length
        );
    });

    constructor() {
        effect(() => {
            const allowedCandidateIds = this.allowedCandidateIds();
            untracked(() => {
                if (allowedCandidateIds && this.electionInformationForm) {
                    this.removeDisallowedCandidates(allowedCandidateIds);
                }
            });
        });

        effect(() => {
            const allowedWriteIns = this.allowedWriteIns();
            untracked(() => {
                if (allowedWriteIns && this.electionInformationForm) {
                    this.removeDisallowedWriteIns(allowedWriteIns);
                }
            });
        });

        effect(onCleanup => {
            if (!this.alertPosition()) return;

            const dismiss = () => this.alertPosition.set(null);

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

    toggleCandidate(candidate: Candidate, shouldSelect: boolean): void {
        if (this.isAtMandateLimit() && shouldSelect) return;

        const { chosenCandidates } = this.electionInformationForm.controls;

        const candidateId = candidate.candidateIdentification;
        const currentSelection = chosenCandidates
            .getRawValue()
            .filter(({ candidateIdentification }) => candidateIdentification !== null);
        const newSelection = shouldSelect
            ? [...currentSelection, { candidateIdentification: candidateId }]
            : currentSelection.filter(c => c.candidateIdentification !== candidateId);

        chosenCandidates.reset(newSelection, { emitEvent: false });

        this.updateChosenWriteIns();
    }

    toggleWriteIn(index: number, shouldSelect: boolean): void {
        if (this.isAtMandateLimit() && shouldSelect) return;

        this.writeInOptions.update(options =>
            options.map((option, i) =>
                i === index ? { ...option, selected: shouldSelect } : option,
            ),
        );

        this.updateChosenWriteIns();
    }

    addWriteInOption(text: string): void {
        this.writeInOptions.update(options => [...options, { text, selected: true }]);
        this.updateChosenWriteIns();
    }

    removeWriteInOption(index: number): void {
        this.writeInOptions.update(options => options.filter((_, i) => i !== index));
        this.updateChosenWriteIns();

        this.writeInInput()?.focus();
    }

    modifyWriteInOption(index: number): void {
        const writeIn = this.writeInOptions()[index];
        this.writeInInput()?.setValue(writeIn?.text);

        this.removeWriteInOption(index);
    }

    showAlert(event: PointerEvent): void {
        const selector =
            event.target instanceof HTMLElement &&
            event.target.closest('vp-choose-election-direct-candidate, vp-write-in-selector');
        if (!selector || !selector.querySelector('input:is(:disabled, .disabled)')) return;

        if (event.clientX && event.clientY) {
            this.alertPosition.set({ x: event.clientX, y: event.clientY });
        } else {
            const rect = selector.getBoundingClientRect();
            this.alertPosition.set({
                x: rect.left + rect.width / 2,
                y: rect.top + rect.height / 2,
            });
        }
    }

    private removeDisallowedWriteIns(allowedWriteIns: Set<string>): void {
        this.writeInOptions.update(writeInOptions =>
            writeInOptions.filter(option => allowedWriteIns.has(option.text)),
        );

        this.updateChosenWriteIns();
    }

    private updateChosenWriteIns() {
        const { chosenCandidates, chosenWriteIns } = this.electionInformationForm.controls;

        if (!chosenWriteIns) {
            // emit changes anyways
            this.electionInformationForm.updateValueAndValidity({ emitEvent: true });
            return;
        }

        // leave positions for already chosen candidates
        const numberOfPositionFilledByCandidates = chosenCandidates
            .getRawValue()
            .filter(position => position.candidateIdentification !== null).length;

        const unavailablePositions: Partial<ChosenWriteIn>[] = Array.from(
            { length: numberOfPositionFilledByCandidates },
            () => ({ writeIn: null }),
        );

        const writeInValues = this.writeInOptions()
            .filter(option => option.selected)
            .map(option => ({ writeIn: option.text }));

        chosenWriteIns.reset([...unavailablePositions, ...writeInValues]);
    }

    private removeDisallowedCandidates(allowedCandidateIds: Set<string>): void {
        const { chosenCandidates } = this.electionInformationForm.controls;

        const currentSelection = chosenCandidates.getRawValue();
        const newSelection = currentSelection.filter(
            position =>
                position.candidateIdentification &&
                allowedCandidateIds.has(position.candidateIdentification),
        );
        chosenCandidates.reset(newSelection, { emitEvent: false });

        this.updateChosenWriteIns();
    }
}
