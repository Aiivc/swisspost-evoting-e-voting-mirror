/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AfterContentInit, Component, inject, Input, Signal} from '@angular/core';
import {Store} from "@ngrx/store";
import {getListShortChoiceReturnCode} from "@vp/ui-state";
import {ShortChoiceReturnCode} from "@vp/util-types";
import {ElectionInformation, ElectionInformationAnswers, List} from "electoral-model";

@Component({
	selector: 'vp-list-choice',
	templateUrl: './list-choice.component.html',
	standalone: false
})
export class ListChoiceComponent implements AfterContentInit {
	@Input({required: true}) headingLevel!: number;
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionInformationAnswers: ElectionInformationAnswers | undefined;

	list?: List;
	listShortChoiceReturnCode?: Signal<ShortChoiceReturnCode | undefined>;

	private readonly store = inject(Store);

	get isAnswerUnknown(): boolean {
		return !this.electionInformationAnswers;
	}

	ngAfterContentInit() {
		const electionIdentification = this.electionInformation.election.electionIdentification;
		this.listShortChoiceReturnCode = this.store.selectSignal(getListShortChoiceReturnCode(electionIdentification));

		if (this.electionInformationAnswers && 'chosenList' in this.electionInformationAnswers) {
			const chosenListIdentification = this.electionInformationAnswers.chosenList?.listIdentification;
			this.list = this.electionInformation.lists.find((list: List) => list.listIdentification === chosenListIdentification);
		}
	}
}
