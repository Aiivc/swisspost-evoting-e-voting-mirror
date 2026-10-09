/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AfterContentInit,
    Component,
    Signal,
    inject,
    input,
    ChangeDetectionStrategy,
} from '@angular/core';
import { Store } from '@ngrx/store';
import {
    AccordionElectionComponent,
    AnswerCandidateComponent,
    AnswerListComponent,
} from '@vp/voter-portal-ui-components';
import { getElectionInformationAnswer } from '@vp/voter-portal-ui-state';
import { ElectionInformation, ElectionInformationAnswers } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-review-election',
    templateUrl: './review-election.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [AccordionElectionComponent, AnswerListComponent, AnswerCandidateComponent],
})
export class ReviewElectionComponent implements AfterContentInit {
    readonly electionGroupIdentification = input.required<string>();
    readonly electionInformation = input.required<ElectionInformation>();
    readonly hasAbstained = input(false);

    private electionInformationAnswersSignal?: Signal<ElectionInformationAnswers | undefined>;

    private readonly store = inject(Store);

    ngAfterContentInit(): void {
        this.electionInformationAnswersSignal = this.store.selectSignal(
            getElectionInformationAnswer({
                electionGroupIdentification: this.electionGroupIdentification(),
                electionIdentification: this.electionInformation().election.electionIdentification,
            }),
        );
    }

    get electionInformationAnswers(): ElectionInformationAnswers | undefined {
        return this.electionInformationAnswersSignal?.();
    }
}
