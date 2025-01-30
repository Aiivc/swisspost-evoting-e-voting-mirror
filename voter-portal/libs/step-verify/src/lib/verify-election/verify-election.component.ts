/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AfterContentInit, Component, inject, Input} from '@angular/core';
import {ElectionInformation, ElectionInformationAnswers} from 'electoral-model';
import {Store} from '@ngrx/store';
import {getElectionInformationAnswer} from '@vp/ui-state';

@Component({
	selector: 'vp-verify-election',
	templateUrl: './verify-election.component.html',
	standalone: false
})
export class VerifyElectionComponent implements AfterContentInit {
	@Input({required: true}) electionGroupIdentification!: string;
	@Input({required: true}) electionInformation!: ElectionInformation;

	electionInformationAnswers?: ElectionInformationAnswers;

	private readonly store = inject(Store);

	get candidateHeadingLevel(): number {
		return this.electionInformation.lists.length === 0 ? 4 : 5;
	}

	ngAfterContentInit(): void {
		this.electionInformationAnswers = this.store.selectSignal(
			getElectionInformationAnswer({
				electionGroupIdentification: this.electionGroupIdentification,
				electionIdentification:
				this.electionInformation.election.electionIdentification,
			}),
		)();
	}
}
