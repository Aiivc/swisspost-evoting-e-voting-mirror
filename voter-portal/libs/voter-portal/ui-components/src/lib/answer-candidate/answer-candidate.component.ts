/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, Component, inject, input, Signal } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import {
    DynamicHeadingComponent,
    IconComponent,
    provideNextHeadingLevel,
} from '@vp/shared-ui-components';
import { getCandidateShortChoiceReturnCode } from '@vp/voter-portal-ui-state';
import { CandidateShortChoiceReturnCode } from '@vp/voter-portal-util-types';
import {
    Candidate,
    ChosenCandidate,
    ChosenWriteIn,
    ElectionInformation,
    ElectionInformationAnswers,
    EmptyPosition,
    TranslateTextPipe,
    WriteInPosition,
} from 'e-voting-libraries-ui-kit';
import { AnswerComponent } from '../answer/answer.component';

@Component({
    selector: 'vp-answer-candidate',
    templateUrl: './answer-candidate.component.html',
    providers: [provideNextHeadingLevel()],
    imports: [
        AnswerComponent,
        DynamicHeadingComponent,
        IconComponent,
        TranslatePipe,
        TranslateTextPipe,
    ],
})
export class AnswerCandidateComponent implements AfterContentInit {
    readonly emptyPosition = input.required<EmptyPosition>();
    readonly electionInformation = input.required<ElectionInformation>();
    readonly electionInformationAnswers = input.required<ElectionInformationAnswers | undefined>();

    candidate?: Candidate;
    writeIn?: string;
    writeInPosition?: WriteInPosition;

    candidateShortChoiceReturnCode?: Signal<CandidateShortChoiceReturnCode | undefined>;

    private readonly store = inject(Store);

    get isAnswerUnknown(): boolean {
        return !this.electionInformationAnswers();
    }

    get isPositionEmpty(): boolean | undefined {
        if (this.isAnswerUnknown) return undefined;
        return !this.candidate && !this.writeIn;
    }

    get numberOfMandates(): number {
        return this.electionInformation().election.numberOfMandates;
    }

    get positionOnList(): number {
        return this.emptyPosition().positionOnList;
    }

    ngAfterContentInit() {
        const electionIdentification = this.electionInformation().election.electionIdentification;
        const positionOnList = this.emptyPosition().positionOnList;
        this.candidateShortChoiceReturnCode = this.store.selectSignal(
            getCandidateShortChoiceReturnCode(electionIdentification, positionOnList),
        );

        const electionInformationAnswers = this.electionInformationAnswers();
        if (!electionInformationAnswers) return;

        const { chosenCandidates, chosenWriteIns } = electionInformationAnswers;

        const chosenCandidatesOrWriteIns: (ChosenCandidate | ChosenWriteIn)[] = [
            ...chosenCandidates.filter(({ candidateIdentification }) => !!candidateIdentification),
            ...(chosenWriteIns ?? []).filter(({ writeIn }) => !!writeIn),
        ];

        const chosenCandidateOrWriteIn = chosenCandidatesOrWriteIns[positionOnList - 1];

        if (!chosenCandidateOrWriteIn) return;

        if ('candidateIdentification' in chosenCandidateOrWriteIn) {
            const chosenCandidateId = chosenCandidateOrWriteIn.candidateIdentification;
            this.candidate = this.electionInformation().candidates.find(
                candidate => candidate.candidateIdentification === chosenCandidateId,
            );
        } else {
            this.writeIn = chosenCandidateOrWriteIn.writeIn!;
            this.writeInPosition = this.electionInformation().writeInPositions[positionOnList - 1];
        }
    }
}
