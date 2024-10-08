/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AfterContentInit, Component, inject, Input} from '@angular/core';
import {ElectionAnswers, ElectionTexts, FormGroupFrom} from '@vp/util-types';
import {ChooseFormService} from '../choose-form.service';

@Component({
	selector: 'vp-choose-election-group',
	templateUrl: './choose-election-group.component.html',
	providers: [ChooseFormService],
})
export class ChooseElectionGroupComponent implements AfterContentInit {
	@Input({required: true}) electionTexts!: ElectionTexts;

	electionAnswer!: FormGroupFrom<ElectionAnswers>;

	private readonly chooseFormService = inject(ChooseFormService);

	ngAfterContentInit() {
		this.electionAnswer = this.chooseFormService.createElectionAnswersFormGroup(
			this.electionTexts,
		);
	}
}
