/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
    AfterContentInit,
    ChangeDetectionStrategy,
    Component,
    computed,
    inject,
    signal,
    viewChild,
    WritableSignal,
} from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    ClearableInputComponent,
    ListDetailsComponent,
    SelectionModalComponent,
} from '@vp/voter-portal-ui-components';
import { getCandidateDisplayName, normalizeForSearch } from '@vp/voter-portal-util-helpers';
import {
    Candidate,
    ChosenCandidate,
    ChosenWriteIn,
    ElectionInformation,
    Eligibility,
    List,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { debounceTime, map } from 'rxjs/operators';
import { ModalCandidateSelectorComponent } from '../modal-candidate-selector/modal-candidate-selector.component';
import { WriteInInputComponent } from '../write-in-input/write-in-input.component';
import { WriteInSelectorComponent } from '../write-in-selector/write-in-selector.component';

@Component({
    selector: 'vp-modal-candidate',
    templateUrl: './modal-candidate.component.html',
    providers: [TranslateTextPipe],
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [
        CommonModule,
        ReactiveFormsModule,
        FormsModule,
        SelectionModalComponent,
        ClearableInputComponent,
        ListDetailsComponent,
        IconComponent,
        ModalCandidateSelectorComponent,
        WriteInInputComponent,
        WriteInSelectorComponent,
        TranslatePipe,
        TranslateTextPipe,
    ],
})
export class ModalCandidateComponent implements AfterContentInit {
    private readonly writeInInput = viewChild(WriteInInputComponent);
    readonly activeModal = inject(NgbActiveModal);
    readonly filters = new FormGroup({
        name: new FormControl<string>('', { nonNullable: true }),
        selectedOnly: new FormControl<boolean>(false, {
            nonNullable: true,
        }),
        list: new FormControl<string | null>(null),
    });

    // modal inputs
    electionInformation!: ElectionInformation;
    allowedCandidateIds!: Set<string> | undefined;
    allowedWriteIns: Set<string> | undefined;
    readonlyCandidates: ChosenCandidate[] = [];
    readonlyWriteIns: (ChosenWriteIn & { writeIn: string })[] = [];

    addedCandidates: WritableSignal<ChosenCandidate[]> = signal([]);
    readonly writeInOptions = signal<{ text: string; selected: boolean }[]>([]);
    readonly showUnions = signal(false);

    private readonly candidatesByList = signal<Map<List, ChosenCandidate[]> | undefined>(undefined);
    private readonly sortedCandidates = signal<ChosenCandidate[]>([]);

    private readonly translateTextPipe = inject(TranslateTextPipe);
    private readonly filterValues = toSignal(
        this.filters.valueChanges.pipe(map(() => this.filters.getRawValue())),
        { initialValue: this.filters.getRawValue() },
    );

    readonly allChosenCandidates = computed(() => {
        return [...this.readonlyCandidates, ...this.addedCandidates()];
    });

    readonly addedWriteIns = computed(() => {
        return this.writeInOptions().filter(option => option.selected);
    });

    readonly allChosenWriteIns = computed(() => {
        return [...this.readonlyWriteIns, ...this.addedWriteIns()];
    });

    readonly numberOfMandates = computed(() => {
        const total = this.electionInformation.election.numberOfMandates;
        const filled = this.allChosenCandidates().length + this.allChosenWriteIns().length;

        return { total, filled, remaining: total - filled };
    });

    readonly filteredCandidates = computed(() => {
        const { name, selectedOnly } = this.filterValues();
        return this.sortedCandidates().filter(
            c => this.matchesNameFilter(c, name) && this.matchesSelectedOnlyFilter(c, selectedOnly),
        );
    });

    readonly searchResults = toSignal(
        toObservable(
            computed(() => ({
                found: this.electionInformation.lists.length
                    ? this.filteredCandidatesByList().reduce(
                          (sum, group) => sum + group.candidates.length,
                          0,
                      )
                    : this.filteredCandidates().length,
                total: this.electionInformation.candidates.length,
                term: this.filterValues().name,
            })),
        ).pipe(debounceTime(1000)),
        { initialValue: { total: 0, found: 0, term: '' } },
    );

    readonly isSelectionFull = computed(() => this.numberOfMandates().remaining === 0);

    readonly filteredCandidatesByList = computed(() => {
        const filteredCandidatesByList: {
            list: List;
            candidates: ChosenCandidate[];
        }[] = [];

        const candidatesByList = this.candidatesByList();
        if (!candidatesByList) return filteredCandidatesByList;

        const selectedListId = this.filterValues().list;
        const filteredSet = new Set(this.filteredCandidates());

        candidatesByList.forEach((candidates, list) => {
            if (selectedListId && list.listIdentification !== selectedListId) return;

            const filteredCandidates = candidates.filter(candidate => filteredSet.has(candidate));

            if (filteredCandidates.length > 0) {
                filteredCandidatesByList.push({ list, candidates: filteredCandidates });
            }
        });

        return filteredCandidatesByList;
    });

    ngAfterContentInit() {
        this.candidatesByList.set(
            this.electionInformation.lists.length > 0 ? this.getCandidatesByList() : undefined,
        );

        this.sortedCandidates.set(this.getSortedCandidates());
    }

    toggleCandidate(candidate: ChosenCandidate): void {
        this.addedCandidates.update(candidates => {
            const candidateId = candidate.candidateIdentification;
            const isSelected = candidates.some(c => c.candidateIdentification === candidateId);

            if (isSelected) {
                return candidates.filter(c => c.candidateIdentification !== candidateId);
            }

            return this.sortByElectionOrder([...candidates, candidate]);
        });
    }

    accumulateCandidate(candidate: ChosenCandidate): void {
        this.addedCandidates.update(candidates => {
            const candidateId = candidate.candidateIdentification;
            const candidateIndex = candidates.findIndex(
                c => c.candidateIdentification === candidateId,
            );

            if (candidateIndex === -1) return candidates;

            // duplicate the candidate in the same position to maintain order
            const newCandidates = Array.from(candidates);
            newCandidates.splice(candidateIndex, 0, candidate);
            return newCandidates;
        });
    }

    toggleWriteIn(index: number, shouldSelect: boolean): void {
        if (this.isSelectionFull() && shouldSelect) return;

        this.writeInOptions.update(options =>
            options.map((option, i) =>
                i === index ? { ...option, selected: shouldSelect } : option,
            ),
        );
    }

    addWriteInOption(writeInValue: string): void {
        this.writeInOptions.update(options => [...options, { text: writeInValue, selected: true }]);

        setTimeout(() => {
            document
                .querySelector<HTMLElement>('li:has(> vp-write-in-selector):last-child input')
                ?.focus();
        });
    }

    removeWriteInOption(index: number): void {
        this.writeInOptions.update(options => options.filter((_, i) => i !== index));

        this.writeInInput()?.focus();
    }

    modifyWriteInOption(index: number): void {
        const writeIn = this.writeInOptions()[index];
        this.writeInInput()?.setValue(writeIn?.text);

        this.removeWriteInOption(index);
    }

    confirmSelection(): void {
        const writeIns = this.writeInOptions()
            .filter(option => option.selected)
            .map(option => ({ writeIn: option.text }));

        this.activeModal.close([...this.addedCandidates(), ...writeIns]);
    }

    private matchesNameFilter(candidate: ChosenCandidate, name: string): boolean {
        if (!name.trim()) return true;

        const candidatesById = new Map<string, Candidate>();
        this.electionInformation.candidates.forEach(candidate => {
            candidatesById.set(candidate.candidateIdentification, candidate);
        });

        const candidateDetails = candidatesById.get(candidate.candidateIdentification!);

        const candidateText = candidateDetails
            ? this.translateTextPipe.transform(
                  getCandidateDisplayName(
                      this.electionInformation,
                      candidateDetails,
                      candidate.candidateListIdentification,
                  ),
              )
            : '';

        return normalizeForSearch(candidateText).includes(normalizeForSearch(name));
    }

    private matchesSelectedOnlyFilter(candidate: ChosenCandidate, selectedOnly: boolean): boolean {
        if (!selectedOnly) return true;

        return this.allChosenCandidates().some(
            c => c.candidateIdentification === candidate.candidateIdentification,
        );
    }

    private getCandidatesByList(): Map<List, ChosenCandidate[]> {
        const sortedLists = Array.from(this.electionInformation.lists).sort(
            (a, b) => a.listOrderOfPrecedence - b.listOrderOfPrecedence,
        );

        const candidateByList = new Map<List, ChosenCandidate[]>();
        sortedLists.forEach(list => {
            const candidates = Array.from(list.candidatePositions)
                .sort((a, b) => a.positionOnList - b.positionOnList)
                .map(p => ({
                    candidateIdentification: p.candidateIdentification,
                    candidateListIdentification: p.candidateListIdentification,
                }));

            // Remove duplicates based on candidateIdentification and candidateListIdentification
            const seen = new Set<string>();
            const uniqueCandidates = candidates.filter(p => {
                const key = `${p.candidateIdentification}::${p.candidateListIdentification}`;
                if (seen.has(key)) return false;

                seen.add(key);
                return true;
            });

            candidateByList.set(list, uniqueCandidates);
        });
        return candidateByList;
    }

    private getSortedCandidates(): ChosenCandidate[] {
        const candidatesByList = this.candidatesByList();
        if (candidatesByList) {
            return Array.from(candidatesByList.values()).flat();
        }

        // Sort by position, then move implicitly eligible candidates to the top
        const candidates = Array.from(this.electionInformation.candidates).sort(
            (a, b) => a.position! - b.position!,
        );

        return [
            ...candidates.filter(c => c.eligibility !== Eligibility.EXPLICIT),
            ...candidates.filter(c => c.eligibility === Eligibility.EXPLICIT),
        ].map(c => ({ candidateIdentification: c.candidateIdentification }));
    }

    private sortByElectionOrder(candidates: ChosenCandidate[]): ChosenCandidate[] {
        const candidateOrder = new Map<string, number>();
        this.sortedCandidates().forEach((candidate, index) => {
            const candidateIdentification = candidate.candidateIdentification;
            if (candidateIdentification) {
                candidateOrder.set(
                    `${candidateIdentification}::${candidate.candidateListIdentification ?? ''}`,
                    index,
                );
            }
        });

        return [...candidates].sort((a, b) => {
            const aOrder = candidateOrder.get(
                `${a.candidateIdentification ?? ''}::${a.candidateListIdentification ?? ''}`,
            );
            const bOrder = candidateOrder.get(
                `${b.candidateIdentification ?? ''}::${b.candidateListIdentification ?? ''}`,
            );
            return (aOrder ?? Number.MAX_SAFE_INTEGER) - (bOrder ?? Number.MAX_SAFE_INTEGER);
        });
    }
}
