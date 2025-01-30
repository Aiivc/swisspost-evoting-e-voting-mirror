/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AfterContentInit, Component, inject, Input, Signal} from '@angular/core';
import {CandidateShortChoiceReturnCode} from '@vp/util-types';
import {Candidate, ElectionInformation, ElectionInformationAnswers, EmptyPosition} from 'electoral-model';
import {getCandidateShortChoiceReturnCode} from '@vp/ui-state';
import {Store} from '@ngrx/store';

@Component({
	selector: 'vp-candidate-choice',
	templateUrl: './candidate-choice.component.html',
	standalone: false
})
export class CandidateChoiceComponent implements AfterContentInit {
	@Input({required: true}) headingLevel!: number;
	@Input({required: true}) emptyPosition!: EmptyPosition;
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionInformationAnswers: ElectionInformationAnswers | undefined;

	candidate?: Candidate;
	writeInCandidate?: string;

	candidateShortChoiceReturnCode?: Signal<CandidateShortChoiceReturnCode | undefined>

	private readonly store = inject(Store);

	get isAnswerUnknown(): boolean {
		return !this.electionInformationAnswers;
	}

	get isPositionEmpty(): boolean | undefined {
		if (this.isAnswerUnknown) return undefined;
		return !this.candidate && !this.writeInCandidate;
	}

	ngAfterContentInit() {
		const electionIdentification = this.electionInformation.election.electionIdentification;
		const positionOnList = this.emptyPosition.positionOnList;
		this.candidateShortChoiceReturnCode = this.store.selectSignal(
			getCandidateShortChoiceReturnCode(electionIdentification, positionOnList)
		);

		if (!this.electionInformationAnswers) return;

		const answerIndex = this.emptyPosition.positionOnList - 1;

		if (this.electionInformationAnswers.chosenWriteInCandidates) {
			const chosenWriteInCandidate = this.electionInformationAnswers.chosenWriteInCandidates[answerIndex];
			if (chosenWriteInCandidate?.writeIn) this.writeInCandidate = chosenWriteInCandidate.writeIn;
		}

		if (this.writeInCandidate) return;

		const chosenCandidate = this.electionInformationAnswers.chosenCandidates[answerIndex];
		this.candidate = chosenCandidate && this.electionInformation.candidates.find(candidate => {
			return candidate.candidateIdentification === chosenCandidate.candidateIdentification
		});
	}
}
