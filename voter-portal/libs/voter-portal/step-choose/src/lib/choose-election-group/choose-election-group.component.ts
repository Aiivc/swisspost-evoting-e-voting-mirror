/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AfterContentInit,
    ChangeDetectionStrategy,
    Component,
    inject,
    input,
    signal,
} from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    ElectionAnswers,
    ElectionInformation,
    ElectionInformationAnswers,
    ElectionRelation,
    ElectionTexts,
    SortByPipe,
} from 'e-voting-libraries-ui-kit';
import { ChooseElectionComponent } from 'libs/voter-portal/step-choose/src/lib/choose-election/choose-election.component';
import { ChooseElectionDirect } from '../choose-election-direct/choose-election-direct.component';
import { ChooseFormService } from '../choose-form.service';

interface SecondaryElectionConstraints {
    allowedCandidateIds: Set<string>;
    allowedWriteIns: Set<string> | undefined;
}

interface SecondaryElectionConstraints {
    allowedCandidateIds: Set<string>;
    allowedWriteIns: Set<string> | undefined;
}

@Component({
    selector: 'vp-choose-election-group',
    templateUrl: './choose-election-group.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [ChooseFormService],
    imports: [ReactiveFormsModule, SortByPipe, ChooseElectionComponent, ChooseElectionDirect],
})
export class ChooseElectionGroupComponent implements AfterContentInit {
    readonly electionTexts = input.required<ElectionTexts>();

    electionAnswer!: FormGroupFrom<ElectionAnswers>;
    constraintsByElectionId = signal(new Map<string, SecondaryElectionConstraints>());

    private readonly chooseFormService = inject(ChooseFormService);

    ngAfterContentInit() {
        this.electionAnswer = this.chooseFormService.buildElectionAnswers(this.electionTexts());
    }

    updateSecondaryElectionConstraints(
        electionInformation: ElectionInformation,
        answers: ElectionInformationAnswers,
    ) {
        const refs = electionInformation.election.referencedElectionsInformation;
        const secondaryElectionRefs = refs?.filter(
            ref => ref.electionRelation === ElectionRelation.SECONDARY,
        );

        if (!secondaryElectionRefs) return;

        const allowedCandidateIds = answers.chosenCandidates.reduce((set, candidate) => {
            const candidateId = candidate.candidateIdentification;
            return candidateId ? set.add(candidateId) : set;
        }, new Set<string>());

        const allowedWriteIns = answers.chosenWriteIns?.reduce((set, { writeIn }) => {
            return writeIn ? set.add(writeIn) : set;
        }, new Set<string>());

        this.constraintsByElectionId.update(current => {
            const next = new Map(current);
            secondaryElectionRefs?.forEach(ref => {
                next.set(ref.referencedElection, {
                    allowedCandidateIds,
                    allowedWriteIns,
                });
            });
            return next;
        });
    }
}
