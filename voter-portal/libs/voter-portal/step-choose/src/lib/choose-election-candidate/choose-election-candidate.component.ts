/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { getCandidateDisplayName } from '@vp/voter-portal-util-helpers';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-choose-election-candidate',
    templateUrl: './choose-election-candidate.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [AnswerComponent, TranslateTextPipe, IconComponent, TranslatePipe],
})
export class ChooseElectionCandidateComponent {
    readonly electionInformation = input.required<ElectionInformation>();
    readonly filledPositionCount = input.required<number>();
    readonly chosenCandidates = input.required<Candidate[]>();
    readonly candidate = input.required<Candidate>();
    readonly candidateListIdentification = input<string | null | undefined>();

    readonly deleted = output<void>();
    readonly accumulated = output<void>();

    readonly uniqueId = computed(() => {
        return `${this.electionInformation().election.electionIdentification}-${this.candidate().candidateIdentification}`;
    });

    readonly candidateName = computed(() => {
        return getCandidateDisplayName(
            this.electionInformation(),
            this.candidate(),
            this.candidateListIdentification(),
        );
    });

    readonly isAtMandateLimit = computed(() => {
        return this.filledPositionCount() >= this.electionInformation().election.numberOfMandates;
    });

    readonly isAtAccumulationLimit = computed(() => {
        const candidateAccumulation = this.chosenCandidates().filter(
            candidate =>
                candidate.candidateIdentification === this.candidate().candidateIdentification,
        );

        return (
            candidateAccumulation.length >=
            this.electionInformation().election.candidateAccumulation
        );
    });

    readonly isAccumulationAllowed = computed(() => {
        return this.electionInformation().election.candidateAccumulation > 1;
    });
}
