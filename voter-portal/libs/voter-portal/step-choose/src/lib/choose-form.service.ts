/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import {
    AbstractControl,
    ControlContainer,
    FormArray,
    FormBuilder,
    FormGroup,
} from '@angular/forms';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    AbstentionPosition,
    AnswerBase,
    ChosenAnswer,
    ChosenCandidate,
    ChosenWriteIn,
    ElectionAnswers,
    ElectionInformation,
    ElectionInformationAnswers,
    ElectionTexts,
    EmptyPositionId,
    PresentationGroup,
    PresentationGroupAnswers,
    QuestionBase,
    VoteAnswers,
    VoterAnswers,
    VoteTexts,
} from 'e-voting-libraries-ui-kit';

@Injectable()
export class ChooseFormService {
    private readonly fb = inject(FormBuilder).nonNullable;
    private readonly controlContainer = inject(ControlContainer, {
        optional: true,
    });

    buildVoterAnswers(presentationGroups: PresentationGroup[]): FormGroupFrom<VoterAnswers> {
        const formGroups = presentationGroups.map(presentationGroup => {
            const formGroup: FormGroupFrom<PresentationGroupAnswers> = this.fb.group({
                presentationGroupIdentification: presentationGroup.presentationGroupIdentification,
                position: this.fb.control(presentationGroup.position),
                abstention: this.fb.control(false),
            });

            if (presentationGroup.votesTexts.length > 0) {
                formGroup.addControl('voteAnswers', this.fb.array<FormGroupFrom<VoteAnswers>>([]));
            }

            if (presentationGroup.electionsTexts.length > 0) {
                formGroup.addControl(
                    'electionAnswers',
                    this.fb.array<FormGroupFrom<ElectionAnswers>>([]),
                );
            }

            return formGroup;
        });

        return this.fb.group({
            presentationGroupAnswers: this.fb.array(formGroups),
        });
    }

    buildVoteAnswers(vote: VoteTexts): FormGroupFrom<VoteAnswers> {
        const formGroup: FormGroupFrom<VoteAnswers> = this.fb.group({
            voteIdentification: vote.voteIdentification,
            votePosition: vote.votePosition,
            chosenAnswers: this.fb.array<FormGroupFrom<ChosenAnswer>>([]),
        });

        if (vote.abstentionPositions?.length > 0) {
            formGroup.addControl(
                'abstentionPositions',
                this.buildAbstentionPositions(vote.abstentionPositions),
            );
        }

        this.addToParent(formGroup);
        return formGroup;
    }

    buildChosenAnswer<TQuestion extends QuestionBase<TAnswer>, TAnswer extends AnswerBase>(
        ballot: string,
        question: TQuestion,
        emptyAnswer?: TAnswer,
    ): FormGroupFrom<ChosenAnswer> {
        const formGroup: FormGroupFrom<ChosenAnswer> = this.fb.group({
            ballotIdentification: ballot,
            questionIdentification: question.questionIdentification,
            answerIdentification: emptyAnswer?.answerIdentification ?? '',
        });

        this.addToParent(formGroup);
        return formGroup;
    }

    buildElectionAnswers(election: ElectionTexts): FormGroupFrom<ElectionAnswers> {
        const formGroup: FormGroupFrom<ElectionAnswers> = this.fb.group({
            electionGroupIdentification: election.electionGroupIdentification,
            electionGroupPosition: election.electionGroupPosition,
            electionsInformation: this.fb.array<FormGroupFrom<ElectionInformationAnswers>>([]),
        });

        this.addToParent(formGroup);
        return formGroup;
    }

    buildElectionInformationAnswers(
        election: ElectionInformation,
    ): FormGroupFrom<ElectionInformationAnswers> {
        const candidates: FormGroupFrom<ChosenCandidate>[] = [];
        const emptyPositions: FormGroupFrom<EmptyPositionId>[] = [];
        const writeIns: FormGroupFrom<ChosenWriteIn>[] = [];

        election.emptyList.emptyPositions.forEach(p => {
            emptyPositions.push(
                this.fb.group({
                    emptyPositionIdentification: p.emptyPositionIdentification,
                }),
            );

            candidates.push(this.buildChosenCandidate(election));

            const writeIn = this.buildChosenWriteIn(election, p.positionOnList);

            if (writeIn) writeIns.push(writeIn);
        });

        const form: FormGroupFrom<ElectionInformationAnswers> = this.fb.group({
            electionIdentification: election.election.electionIdentification,
            chosenCandidates: this.fb.array(candidates),
            emptyListIds: this.fb.group({
                listIdentification: election.emptyList.listIdentification,
                emptyPositionIds: this.fb.array(emptyPositions),
            }),
        });

        if (writeIns.length) {
            form.addControl('chosenWriteIns', this.fb.array(writeIns));
        }

        if (election.lists.length > 0) {
            form.addControl(
                'chosenList',
                this.fb.group({
                    listIdentification: election.emptyList.listIdentification,
                }),
            );
        }

        if (election.abstentionPositions && election.abstentionPositions.length > 0) {
            form.addControl(
                'abstentionPositions',
                this.buildAbstentionPositions(election.abstentionPositions),
            );
        }

        this.addToParent(form);
        return form;
    }

    private buildChosenCandidate(election: ElectionInformation): FormGroupFrom<ChosenCandidate> {
        const formGroup: FormGroupFrom<ChosenCandidate> = this.fb.group({
            candidateIdentification: null as string | null,
        });

        if (election.lists.length > 0) {
            formGroup.addControl('candidateListIdentification', this.fb.control(null));
        }

        return formGroup;
    }

    private buildChosenWriteIn(
        election: ElectionInformation,
        position: number,
    ): FormGroupFrom<ChosenWriteIn> | undefined {
        const writeInPosition = election.writeInPositions.find(p => p.position === position);

        if (!writeInPosition) return;

        const formGroup: FormGroupFrom<ChosenWriteIn> = this.fb.group({
            writeInPositionIdentification: writeInPosition.writeInPositionIdentification,
            writeIn: null as string | null,
        });

        return formGroup;
    }

    private buildAbstentionPositions(
        positions: AbstentionPosition[],
    ): FormArray<FormGroupFrom<AbstentionPosition>> {
        return this.fb.array(
            positions.map(p =>
                this.fb.group({
                    abstentionPositionIdentification: p.abstentionPositionIdentification,
                    position: p.position,
                }),
            ),
        );
    }

    private addToParent(child: AbstractControl, name?: string): void {
        const parent = this.controlContainer?.control;
        if (name && parent instanceof FormGroup) {
            parent.addControl(name, child);
        } else if (parent instanceof FormArray) {
            parent.push(child);
        }
    }
}
