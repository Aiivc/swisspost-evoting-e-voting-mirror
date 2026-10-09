/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { AbstractControl, ControlContainer, FormArray, FormBuilder } from '@angular/forms';
import {
    MockElectionInformation,
    MockElectionTexts,
    MockFormArray,
    MockStandardAnswer,
    MockStandardQuestion,
    MockVoteTexts,
    RandomArray,
    RandomString,
} from '@vp/shared-util-testing';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    ElectionAnswers,
    ElectionInformation,
    ElectionInformationAnswers,
    ElectionTexts,
    PresentationGroup,
    StandardAnswer,
    StandardQuestion,
    VoteAnswers,
    VoteTexts,
} from 'e-voting-libraries-ui-kit';
import { MockProvider } from 'ng-mocks';

import { ChooseFormService } from './choose-form.service';

describe('ChooseFormService', () => {
    let service: ChooseFormService;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [ChooseFormService, FormBuilder, MockProvider(ControlContainer)],
        });
    });

    function updateControlContainer(control: AbstractControl) {
        TestBed.overrideProvider(ControlContainer, MockProvider(ControlContainer, { control }));
        service = TestBed.inject(ChooseFormService);
    }

    describe('buildVoterAnswers', () => {
        beforeEach(() => {
            service = TestBed.inject(ChooseFormService);
        });

        it('should not create a voteAnswers if there is no voteTexts', () => {
            const group = {
                votesTexts: [],
                electionsTexts: [],
            } as unknown as PresentationGroup;
            const voterAnswersFormGroup = service.buildVoterAnswers([group]);
            expect(
                voterAnswersFormGroup.controls.presentationGroupAnswers.at(0).get('voteAnswers'),
            ).toBeNull();
        });

        it('should create a voteAnswers if there is voteTexts', () => {
            const group = {
                votesTexts: RandomArray(MockVoteTexts),
                electionsTexts: [],
            } as unknown as PresentationGroup;
            const voterAnswersFormGroup = service.buildVoterAnswers([group]);
            expect(
                voterAnswersFormGroup.controls.presentationGroupAnswers.at(0).get('voteAnswers'),
            ).toBeTruthy();
        });

        it('should not create a electionAnswers if there is no electionTexts', () => {
            const group = {
                votesTexts: [],
                electionsTexts: [],
            } as unknown as PresentationGroup;
            const voterAnswersFormGroup = service.buildVoterAnswers([group]);
            expect(
                voterAnswersFormGroup.controls.presentationGroupAnswers
                    .at(0)
                    .get('electionAnswers'),
            ).toBeNull();
        });

        it('should create a electionAnswers if there is electionTexts', () => {
            const group = {
                votesTexts: [],
                electionsTexts: RandomArray(MockElectionTexts),
            } as unknown as PresentationGroup;
            const voterAnswersFormGroup = service.buildVoterAnswers([group]);
            expect(
                voterAnswersFormGroup.controls.presentationGroupAnswers
                    .at(0)
                    .get('electionAnswers'),
            ).toBeTruthy();
        });
    });

    describe('buildVoteAnswers', () => {
        let voteTexts: VoteTexts;
        let voteAnswerFormGroup: FormGroupFrom<VoteAnswers>;
        let parentControl: FormArray;

        beforeEach(() => {
            voteTexts = MockVoteTexts();

            parentControl = MockFormArray(voteTexts.votePosition);
            updateControlContainer(parentControl);

            voteAnswerFormGroup = service.buildVoteAnswers(voteTexts);
        });

        it('should initialize voteAnswer form group correctly', () => {
            expect(voteAnswerFormGroup).toBeDefined();
            expect(voteAnswerFormGroup.value).toEqual({
                voteIdentification: voteTexts.voteIdentification,
                votePosition: voteTexts.votePosition,
                chosenAnswers: [],
                abstentionPositions: voteTexts.abstentionPositions,
            });
        });

        it('should add voteAnswer form group to the parent FormArray', () => {
            expect(parentControl.at(voteTexts.votePosition)).toBe(voteAnswerFormGroup);
        });
    });

    describe('buildChosenAnswer', () => {
        let ballotIdentification: string;
        let question: StandardQuestion;
        let emptyAnswer: StandardAnswer;
        let parentControl: FormArray;

        beforeEach(() => {
            ballotIdentification = RandomString();
            question = MockStandardQuestion();
            emptyAnswer = MockStandardAnswer();

            parentControl = MockFormArray(question.questionPosition);
            updateControlContainer(parentControl);
        });

        it('should initialize chosenAnswer form group correctly', () => {
            const chosenAnswerFormGroup = service.buildChosenAnswer(ballotIdentification, question);

            expect(chosenAnswerFormGroup).toBeDefined();
            expect(chosenAnswerFormGroup.value).toEqual({
                ballotIdentification: ballotIdentification,
                questionIdentification: question.questionIdentification,
                answerIdentification: '',
            });
        });

        it('should initialize answerIdentification with the empty answer identification if there is one', () => {
            const chosenAnswerFormGroup = service.buildChosenAnswer(
                ballotIdentification,
                question,
                emptyAnswer,
            );

            expect(chosenAnswerFormGroup.controls.answerIdentification.value).toBe(
                emptyAnswer.answerIdentification,
            );
        });

        it('should add chosenAnswer form group to the parent FormArray', () => {
            const chosenAnswerFormGroup = service.buildChosenAnswer(
                ballotIdentification,
                question,
                emptyAnswer,
            );

            expect(parentControl.at(question.questionPosition)).toBe(chosenAnswerFormGroup);
        });
    });

    describe('buildElectionAnswers', () => {
        let electionTexts: ElectionTexts;
        let electionAnswerFormGroup: FormGroupFrom<ElectionAnswers>;
        let parentControl: FormArray;

        beforeEach(() => {
            electionTexts = MockElectionTexts();

            parentControl = MockFormArray(electionTexts.electionGroupPosition);
            updateControlContainer(parentControl);

            electionAnswerFormGroup = service.buildElectionAnswers(electionTexts);
        });

        it('should initialize electionAnswer form group correctly', () => {
            expect(electionAnswerFormGroup).toBeDefined();
            expect(electionAnswerFormGroup.value).toEqual({
                electionGroupIdentification: electionTexts.electionGroupIdentification,
                electionGroupPosition: electionTexts.electionGroupPosition,
                electionsInformation: [],
            });
        });

        it('should add voteAnswer form group to the parent FormArray', () => {
            expect(parentControl.at(electionTexts.electionGroupPosition)).toBe(
                electionAnswerFormGroup,
            );
        });
    });

    describe('buildElectionInformationAnswers', () => {
        let electionInformation: ElectionInformation;
        let electionInformationAnswerFormGroup: FormGroupFrom<ElectionInformationAnswers>;
        let parentControl: FormArray;

        const createElectionInformationAnswersFormGroup = (options = {}) => {
            electionInformation = MockElectionInformation(options);

            parentControl = MockFormArray(electionInformation.election.electionPosition);
            updateControlContainer(parentControl);

            electionInformationAnswerFormGroup =
                service.buildElectionInformationAnswers(electionInformation);
        };

        it('should initialize electionInformationAnswer form group correctly', () => {
            createElectionInformationAnswersFormGroup();

            expect(electionInformationAnswerFormGroup).toBeDefined();
            expect(electionInformationAnswerFormGroup.value).toEqual({
                electionIdentification: electionInformation.election.electionIdentification,
                chosenCandidates: expect.any(Array),
                emptyListIds: {
                    listIdentification: electionInformation.emptyList.listIdentification,
                    emptyPositionIds: expect.any(Array),
                },
            });
            expect(electionInformationAnswerFormGroup.value.chosenCandidates).toHaveLength(
                electionInformation.emptyList.emptyPositions.length,
            );
        });

        it('should initialize emptyPositionIds form group correctly', () => {
            createElectionInformationAnswersFormGroup();

            const emptyPositionIds = electionInformation.emptyList.emptyPositions.map(
                emptyPosition => ({
                    emptyPositionIdentification: emptyPosition.emptyPositionIdentification,
                }),
            );

            expect(electionInformationAnswerFormGroup.value.emptyListIds?.emptyPositionIds).toEqual(
                emptyPositionIds,
            );
        });

        it('should add chosenWriteIns control if writeInsAllowed is true', () => {
            createElectionInformationAnswersFormGroup({ writeInsAllowed: true });

            const hasMatchingWriteInPosition = electionInformation.emptyList.emptyPositions.some(
                emptyPosition => {
                    return electionInformation.writeInPositions.some(writeInPosition => {
                        return writeInPosition.position === emptyPosition.positionOnList;
                    });
                },
            );

            expect(Boolean(electionInformationAnswerFormGroup.controls.chosenWriteIns)).toBe(
                hasMatchingWriteInPosition,
            );
        });

        it('should not add chosenWriteIns control if writeInsAllowed is false', () => {
            createElectionInformationAnswersFormGroup({ writeInsAllowed: false });

            expect(electionInformationAnswerFormGroup.controls.chosenWriteIns).toBeUndefined();
        });

        it('should add candidateListIdentification when election has lists', () => {
            createElectionInformationAnswersFormGroup({ hasLists: true });

            expect(
                electionInformationAnswerFormGroup.controls.chosenCandidates
                    .at(0)
                    .get('candidateListIdentification'),
            ).toBeTruthy();
        });

        it('should add electionInformationAnswer form group to the parent FormArray', () => {
            createElectionInformationAnswersFormGroup();

            expect(parentControl.at(electionInformation.election.electionPosition)).toBe(
                electionInformationAnswerFormGroup,
            );
        });
    });
});
