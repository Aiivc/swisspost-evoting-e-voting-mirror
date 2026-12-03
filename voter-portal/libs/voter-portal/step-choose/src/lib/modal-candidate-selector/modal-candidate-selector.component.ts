/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    ElementRef,
    input,
    output,
    viewChild,
} from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { getCandidateDisplayName, isSameCandidate } from '@vp/voter-portal-util-helpers';
import { FilledCandidate } from '@vp/voter-portal-util-types';
import { ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-modal-candidate-selector',
    templateUrl: './modal-candidate-selector.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [TranslateTextPipe, TranslatePipe, AnswerComponent, IconComponent],
})
export class ModalCandidateSelectorComponent {
    private readonly candidateInput = viewChild<ElementRef<HTMLInputElement>>('input');

    readonly electionInformation = input.required<ElectionInformation>();
    readonly chosenCandidate = input.required<FilledCandidate>();
    readonly allChosenCandidates = input.required<FilledCandidate[]>();
    readonly readonlyCandidates = input.required<FilledCandidate[]>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly isSelectionFull = input.required<boolean>();

    selectedChange = output<void>();
    accumulateChange = output<void>();

    readonly candidate = computed(() => {
        const candidateId = this.chosenCandidate().candidateIdentification;
        return this.electionInformation().candidates.find(
            c => c.candidateIdentification === candidateId,
        )!;
    });

    readonly candidateName = computed(() => {
        return getCandidateDisplayName(
            this.electionInformation(),
            this.candidate(),
            this.chosenCandidate().candidateListIdentification,
        );
    });

    readonly accumulationCount = computed(() => {
        const chosenCandidate = this.chosenCandidate();
        return this.allChosenCandidates().filter(c => isSameCandidate(c, chosenCandidate)).length;
    });

    readonly isSelected = computed(() => {
        return this.accumulationCount() > 0;
    });

    readonly isSelectedInAnotherList = computed(() => {
        const { candidateIdentification, candidateListIdentification } = this.chosenCandidate();
        return this.allChosenCandidates().some(
            c =>
                c.candidateIdentification === candidateIdentification &&
                c.candidateListIdentification !== candidateListIdentification,
        );
    });

    readonly isReadonly = computed(() => {
        const chosenCandidate = this.chosenCandidate();
        return (
            this.isSelectedInAnotherList() ||
            this.readonlyCandidates().some(c => isSameCandidate(c, chosenCandidate))
        );
    });

    readonly isEligible = computed(() => {
        const allowedCandidateIds = this.allowedCandidateIds();
        return (
            !allowedCandidateIds ||
            allowedCandidateIds.has(this.chosenCandidate().candidateIdentification)
        );
    });

    readonly isEnabled = computed(() => {
        if (this.isReadonly()) {
            return false;
        }
        return this.isEligible() && !(this.isSelectionFull() && !this.isSelected());
    });

    readonly canBeAccumulated = computed(() => {
        const isAccumulationAllowed = this.electionInformation().election.candidateAccumulation > 1;
        const hasNotReachedMaxAccumulation =
            this.accumulationCount() < this.electionInformation().election.candidateAccumulation;
        return this.isSelected() && isAccumulationAllowed && hasNotReachedMaxAccumulation;
    });

    readonly idSuffix = computed(() => {
        const { candidateIdentification, candidateListIdentification } = this.chosenCandidate();
        return [candidateListIdentification, candidateIdentification].filter(Boolean).join('-');
    });

    readonly messageId = computed(() => `selector-disabled-message-${this.idSuffix()}`);

    readonly alreadySelectedMessageId = computed(() => `${this.messageId()}-already-selected`);

    readonly notEligibleMessageId = computed(() => `${this.messageId()}-not-eligible`);

    readonly selectionFullMessageId = computed(() => `${this.messageId()}-selection-full`);

    readonly accumulationId = computed(() => `accumulation-${this.idSuffix()}`);

    readonly describedBy = computed(() => {
        const ids: string[] = [];

        if (this.accumulationCount() > 1) {
            ids.push(this.accumulationId());
        }

        if (this.isReadonly()) {
            ids.push(this.alreadySelectedMessageId());
        } else {
            if (!this.isEligible()) {
                ids.push(this.notEligibleMessageId());
            }

            if (!this.isSelected() && this.isSelectionFull()) {
                ids.push(this.selectionFullMessageId());
            }
        }

        return ids.length > 0 ? ids.join(' ') : null;
    });

    accumulate() {
        this.accumulateChange.emit();

        setTimeout(() => {
            this.candidateInput()?.nativeElement.focus();
        });
    }
}
