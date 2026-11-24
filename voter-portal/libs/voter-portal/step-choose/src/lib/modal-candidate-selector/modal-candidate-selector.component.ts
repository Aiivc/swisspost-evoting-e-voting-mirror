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
import { getCandidateDisplayName } from '@vp/voter-portal-util-helpers';
import type { ChosenCandidate } from 'e-voting-libraries-ui-kit';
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
    readonly candidateId = input.required<string>();
    readonly candidateListIdentification = input<string | null | undefined>();
    readonly allChosenCandidates = input.required<ChosenCandidate[]>();
    readonly readonlyCandidates = input.required<ChosenCandidate[]>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly isSelectionFull = input.required<boolean>();

    selectedChange = output<void>();
    accumulateChange = output<void>();

    readonly candidate = computed(() => {
        return this.electionInformation().candidates.find(
            c => c.candidateIdentification === this.candidateId(),
        )!;
    });

    readonly candidateName = computed(() => {
        return getCandidateDisplayName(
            this.electionInformation(),
            this.candidate(),
            this.candidateListIdentification(),
        );
    });

    readonly accumulationCount = computed(() => {
        const candidateId = this.candidateId();
        const candidateListId = this.candidateListIdentification();
        return this.allChosenCandidates().filter(
            c =>
                c.candidateIdentification === candidateId &&
                c.candidateListIdentification === candidateListId,
        ).length;
    });

    readonly isSelected = computed(() => {
        return this.accumulationCount() > 0;
    });

    readonly isSelectedInAnotherList = computed(() => {
        const candidateId = this.candidateId();
        const candidateListId = this.candidateListIdentification();
        return this.allChosenCandidates().some(
            c =>
                c.candidateIdentification === candidateId &&
                c.candidateListIdentification !== candidateListId,
        );
    });

    readonly isReadonly = computed(() => {
        const candidateId = this.candidateId();
        return (
            this.isSelectedInAnotherList() ||
            this.readonlyCandidates().some(c => c.candidateIdentification === candidateId)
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
        const isAccumulationAllowed = this.electionInformation().election.candidateAccumulation > 1;
        const hasNotReachedMaxAccumulation =
            this.accumulationCount() < this.electionInformation().election.candidateAccumulation;
        return this.isSelected() && isAccumulationAllowed && hasNotReachedMaxAccumulation;
    });

    readonly messageId = computed(() => `selector-disabled-message-${this.candidateId()}`);

    readonly alreadySelectedMessageId = computed(() => `${this.messageId()}-already-selected`);

    readonly notEligibleMessageId = computed(() => `${this.messageId()}-not-eligible`);

    readonly selectionFullMessageId = computed(() => `${this.messageId()}-selection-full`);

    readonly accumulationId = computed(() => `accumulation-${this.candidateId()}`);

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
