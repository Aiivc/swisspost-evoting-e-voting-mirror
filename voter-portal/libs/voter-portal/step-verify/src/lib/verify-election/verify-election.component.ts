/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, Component, inject, input } from '@angular/core';
import { Store } from '@ngrx/store';
import {
	AccordionElectionComponent,
	AnswerCandidateComponent,
	AnswerListComponent,
} from '@vp/voter-portal-ui-components';
import { getElectionInformationAnswer } from '@vp/voter-portal-ui-state';
import {
	ElectionInformation,
	ElectionInformationAnswers,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-verify-election',
	templateUrl: './verify-election.component.html',
	imports: [
		AccordionElectionComponent,
		AnswerListComponent,
		AnswerCandidateComponent,
	],
})
export class VerifyElectionComponent implements AfterContentInit {
	readonly electionGroupIdentification = input.required<string>();
	readonly electionInformation = input.required<ElectionInformation>();

	electionInformationAnswers?: ElectionInformationAnswers;

	private readonly store = inject(Store);

	ngAfterContentInit(): void {
		this.electionInformationAnswers = this.store.selectSignal(
			getElectionInformationAnswer({
				electionGroupIdentification: this.electionGroupIdentification(),
				electionIdentification:
					this.electionInformation().election.electionIdentification,
			}),
		)();
	}
}
