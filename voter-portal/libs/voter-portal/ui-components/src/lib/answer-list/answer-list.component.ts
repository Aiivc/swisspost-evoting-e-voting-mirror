/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AfterContentInit,
    Component,
    inject,
    input,
    Signal,
    ChangeDetectionStrategy,
} from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { getListShortChoiceReturnCode } from '@vp/voter-portal-ui-state';
import { ShortChoiceReturnCode } from '@vp/voter-portal-util-types';
import {
    ElectionInformation,
    ElectionInformationAnswers,
    List,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { AnswerComponent } from '../answer/answer.component';

@Component({
    selector: 'vp-answer-list',
    templateUrl: './answer-list.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [AnswerComponent, IconComponent, TranslatePipe, TranslateTextPipe],
})
export class AnswerListComponent implements AfterContentInit {
    readonly electionInformation = input.required<ElectionInformation>();
    readonly electionInformationAnswers = input.required<ElectionInformationAnswers | undefined>();

    list?: List;
    listShortChoiceReturnCode?: Signal<ShortChoiceReturnCode | undefined>;

    private readonly store = inject(Store);

    get isAnswerUnknown(): boolean {
        return !this.electionInformationAnswers();
    }

    ngAfterContentInit() {
        const electionIdentification = this.electionInformation().election.electionIdentification;
        this.listShortChoiceReturnCode = this.store.selectSignal(
            getListShortChoiceReturnCode(electionIdentification),
        );

        const electionInformationAnswers = this.electionInformationAnswers();
        if (electionInformationAnswers && 'chosenList' in electionInformationAnswers) {
            const chosenListIdentification =
                electionInformationAnswers.chosenList?.listIdentification;
            this.list = this.electionInformation().lists.find(
                (list: List) => list.listIdentification === chosenListIdentification,
            );
        }
    }
}
