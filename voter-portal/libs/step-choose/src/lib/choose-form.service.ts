/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {inject, Injectable} from '@angular/core';
import {ControlContainer, FormArray, FormBuilder, FormGroup,} from '@angular/forms';
import {
	AnswerBase,
	ChosenAnswer,
	ChosenCandidate,
	ChosenList,
	ChosenWriteInCandidate,
	ElectionAnswers,
	ElectionInformation,
	ElectionInformationAnswers,
	ElectionTexts,
	EmptyPositionId,
	FormGroupFrom,
	QuestionBase,
	VoteAnswers,
	VoterAnswers,
	VoteTexts,
} from '@vp/util-types';

@Injectable()
export class ChooseFormService {
	private readonly fb = inject(FormBuilder);
	private readonly controlContainer = inject(ControlContainer, {
		optional: true,
	});

	createVoterAnswersFormGroup(
		votesTexts: VoteTexts[],
		electionsTexts: ElectionTexts[],
	): FormGroupFrom<VoterAnswers> {
		const voterAnswersFormGroup: FormGroupFrom<VoterAnswers> =
			this.fb.nonNullable.group({});

		if (votesTexts.length) {
			voterAnswersFormGroup.setControl(
				'voteAnswers',
				this.fb.nonNullable.array<FormGroupFrom<VoteAnswers>>([]),
			);
		}

		if (electionsTexts.length) {
			voterAnswersFormGroup.setControl(
				'electionAnswers',
				this.fb.nonNullable.array<FormGroupFrom<ElectionAnswers>>([]),
			);
		}

		return voterAnswersFormGroup;
	}

	createVoteAnswersFormGroup(voteTexts: VoteTexts): FormGroupFrom<VoteAnswers> {
		const voteAnswerFormGroup = this.fb.nonNullable.group({
			voteIdentification: voteTexts.voteIdentification,
			chosenAnswers: this.fb.array<FormGroupFrom<ChosenAnswer>>([]),
		});

		const voteAnswersFormArray = this.controlContainer?.control;
		if (voteAnswersFormArray instanceof FormArray) {
			voteAnswersFormArray.setControl(
				voteTexts.votePosition,
				voteAnswerFormGroup,
			);
		}

		return voteAnswerFormGroup;
	}

	createChosenAnswerFormGroup<
		TQuestion extends QuestionBase<TAnswer>,
		TAnswer extends AnswerBase,
	>(
		ballotIdentification: string,
		questionPosition: number,
		question: TQuestion,
		emptyAnswer?: TAnswer,
	): FormGroupFrom<ChosenAnswer> {
		const chosenAnswerFormGroup = this.fb.nonNullable.group<ChosenAnswer>({
			ballotIdentification: ballotIdentification,
			questionIdentification: question.questionIdentification,
			answerIdentification: emptyAnswer?.answerIdentification ?? '',
		});

		const chosenAnswersFormArray = this.controlContainer?.control;
		if (chosenAnswersFormArray instanceof FormArray) {
			chosenAnswersFormArray.setControl(
				questionPosition,
				chosenAnswerFormGroup,
			);
		}

		return chosenAnswerFormGroup;
	}

	createElectionAnswersFormGroup(
		electionTexts: ElectionTexts,
	): FormGroupFrom<ElectionAnswers> {
		const electionAnswerFormGroup = this.fb.nonNullable.group({
			electionGroupIdentification: electionTexts.electionGroupIdentification,
			electionsInformation: this.fb.array<
				FormGroupFrom<ElectionInformationAnswers>
			>([]),
		});

		const electionAnswersFormArray = this.controlContainer?.control;
		if (electionAnswersFormArray instanceof FormArray) {
			electionAnswersFormArray.setControl(
				electionTexts.electionGroupPosition,
				electionAnswerFormGroup,
			);
		}

		return electionAnswerFormGroup;
	}

	createElectionInformationAnswersFormGroup(
		electionInformation: ElectionInformation,
	): FormGroupFrom<ElectionInformationAnswers> {
		const emptyPositionIdFormGroups =
			electionInformation.emptyList.emptyPositions.map((emptyPosition) => {
				return this.fb.nonNullable.group({
					emptyPositionIdentification:
					emptyPosition.emptyPositionIdentification,
				});
			});

		const electionInformationAnswerFormGroup: FormGroupFrom<ElectionInformationAnswers> =
			this.fb.nonNullable.group({
				electionIdentification:
				electionInformation.election.electionIdentification,
				chosenCandidates: this.fb.array<FormGroupFrom<ChosenCandidate>>([]),
				emptyListIds: this.fb.nonNullable.group({
					listIdentification: electionInformation.emptyList.listIdentification,
					emptyPositionIds: this.fb.array<FormGroupFrom<EmptyPositionId>>(
						emptyPositionIdFormGroups,
					),
				}),
			});

		if (electionInformation.election.writeInsAllowed) {
			electionInformationAnswerFormGroup.addControl(
				'chosenWriteInCandidates',
				this.fb.array<FormGroupFrom<ChosenWriteInCandidate>>([]),
			);
		}

		const electionsInformationFormArray = this.controlContainer?.control;
		if (electionsInformationFormArray instanceof FormArray) {
			electionsInformationFormArray.setControl(
				electionInformation.election.electionPosition,
				electionInformationAnswerFormGroup,
			);
		}

		return electionInformationAnswerFormGroup;
	}

	createChosenListFormGroup(
		electionInformation: ElectionInformation,
	): FormGroupFrom<ChosenList> {
		const chosenListFormGroup = this.fb.nonNullable.group<ChosenList>({
			listIdentification: electionInformation.emptyList.listIdentification,
		});

		const electionsInformationFormGroup = this.controlContainer?.control;
		if (electionsInformationFormGroup instanceof FormGroup) {
			electionsInformationFormGroup.addControl(
				'chosenList',
				chosenListFormGroup,
			);
		}

		return chosenListFormGroup;
	}

	createChosenCandidateFormGroup(
		electionInformation: ElectionInformation,
		candidatePosition: number,
	): FormGroupFrom<ChosenCandidate> {
		const chosenCandidateFormGroup = this.fb.nonNullable.group<ChosenCandidate>(
			{
				candidateIdentification: null,
			},
		);

		if (electionInformation.lists.length > 0) {
			chosenCandidateFormGroup.addControl(
				'candidateListIdentification',
				this.fb.nonNullable.control(null),
			);
		}

		const chosenCandidatesFormArray =
			this.controlContainer?.control?.get('chosenCandidates');
		if (chosenCandidatesFormArray instanceof FormArray) {
			chosenCandidatesFormArray.setControl(
				candidatePosition,
				chosenCandidateFormGroup,
			);
		}

		return chosenCandidateFormGroup;
	}

	createChosenWriteInCandidateFormGroup(
		electionInformation: ElectionInformation,
		candidatePosition: number,
	): FormGroupFrom<ChosenWriteInCandidate> | undefined {
		const writeInCandidate = electionInformation.writeInCandidates.find(
			(writeInCandidate) => {
				return writeInCandidate.position === candidatePosition;
			},
		);

		if (!writeInCandidate) return;

		const chosenWriteInCandidateFormGroup =
			this.fb.nonNullable.group<ChosenWriteInCandidate>({
				writeInCandidateIdentification:
				writeInCandidate.writeInCandidateIdentification,
				writeIn: null,
			});

		const chosenWriteInCandidatesFormArray =
			this.controlContainer?.control?.get('chosenWriteInCandidates');
		if (chosenWriteInCandidatesFormArray instanceof FormArray) {
			chosenWriteInCandidatesFormArray.setControl(
				candidatePosition,
				chosenWriteInCandidateFormGroup,
			);
		}

		return chosenWriteInCandidateFormGroup;
	}
}
