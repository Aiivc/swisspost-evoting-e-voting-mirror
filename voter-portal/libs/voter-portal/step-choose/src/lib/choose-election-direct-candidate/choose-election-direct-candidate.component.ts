/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { ChooseFormService } from '../choose-form.service';

@Component({
    selector: 'vp-choose-election-direct-candidate',
    templateUrl: './choose-election-direct-candidate.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [ChooseFormService],
    imports: [FormsModule, ReactiveFormsModule, TranslateTextPipe, AnswerComponent],
})
export class ChooseElectionDirectCandidate {
    readonly electionInformation = input.required<ElectionInformation>();
    readonly allowedCandidateIds = input.required<Set<string> | undefined>();
    readonly isAtMandateLimit = input.required<boolean>();
    readonly selectedCandidates = input.required<Candidate[]>();
    readonly candidate = input.required<Candidate>();

    readonly toggled = output<boolean>();

    checkboxId = computed(() => {
        return (
            'election-' +
            this.electionInformation().election.electionIdentification +
            '-candidate-' +
            this.candidate().candidateIdentification
        );
    });

    readonly isSelected = computed(() => this.selectedCandidates().includes(this.candidate()));

    readonly isDisabled = computed(() => {
        if (this.isSelected()) return false;
        if (this.isAtMandateLimit()) return true;

        const allowedCandidateIds = this.allowedCandidateIds();
        return (
            !!allowedCandidateIds &&
            !allowedCandidateIds.has(this.candidate().candidateIdentification)
        );
    });

    emit(e: Event): void {
        if (this.isDisabled()) {
            e.preventDefault();
        }

        this.toggled.emit(!this.isSelected());
    }
}
