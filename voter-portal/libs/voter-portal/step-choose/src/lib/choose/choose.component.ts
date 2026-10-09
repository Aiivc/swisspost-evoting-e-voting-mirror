/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AfterViewInit,
    Component,
    computed,
    inject,
    Signal,
    ChangeDetectionStrategy,
} from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent, provideHeadingLevel } from '@vp/shared-ui-components';
import {
    AbstentionSwitchComponent,
    FooterComponentComponent,
    PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import { ChooseActions, getPresentationGroups, getVoterAnswers } from '@vp/voter-portal-ui-state';
import { focusFirstInvalidControl } from '@vp/voter-portal-util-helpers';
import { CancelMode, FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    ConcatPipe,
    ElectionInformationAnswers,
    isElectionTexts,
    isVoteTexts,
    PresentationGroup,
    PresentationGroupAnswers,
    SortByPipe,
    VoterAnswers,
} from 'e-voting-libraries-ui-kit';
import { take } from 'rxjs';
import { ChooseElectionGroupComponent } from '../choose-election-group/choose-election-group.component';
import { ChooseFormService } from '../choose-form.service';
import { ChooseVoteComponent } from '../choose-vote/choose-vote.component';

@Component({
    selector: 'vp-choose',
    templateUrl: './choose.component.html',
    providers: [ChooseFormService, provideHeadingLevel(3)],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        ReactiveFormsModule,
        ChooseVoteComponent,
        ChooseElectionGroupComponent,
        FooterComponentComponent,
        PresentationGroupComponent,
        IconComponent,
        TranslatePipe,
        SortByPipe,
        ConcatPipe,
        AbstentionSwitchComponent,
    ],
})
export class ChooseComponent implements AfterViewInit {
    private readonly store = inject(Store);
    private readonly chooseFormService = inject(ChooseFormService);
    protected readonly CancelMode = CancelMode;
    protected readonly isVoteTexts = isVoteTexts;
    protected readonly isElectionTexts = isElectionTexts;

    presentationGroups: Signal<PresentationGroup[]> =
        this.store.selectSignal(getPresentationGroups);

    voterAnswers: Signal<FormGroupFrom<VoterAnswers>> = computed(() => {
        return this.chooseFormService.buildVoterAnswers(this.presentationGroups());
    });

    presentationGroupAnswersById = computed(() => {
        const voterAnswersFormGroup = this.voterAnswers();

        if (!voterAnswersFormGroup) return new Map();

        return voterAnswersFormGroup.controls.presentationGroupAnswers.controls.reduce(
            (map, formGroup) => {
                const id = formGroup.controls.presentationGroupIdentification.value;
                return map.set(id, formGroup);
            },
            new Map<string, FormGroupFrom<PresentationGroupAnswers>>(),
        );
    });

    ngAfterViewInit(): void {
        this.store
            .select(getVoterAnswers)
            .pipe(take(1))
            .subscribe(voterAnswers => {
                if (voterAnswers) this.voterAnswers().patchValue(voterAnswers);
            });
    }

    review(): void {
        this.store.dispatch(ChooseActions.formSubmitted());

        if (this.voterAnswers().invalid) {
            focusFirstInvalidControl();
            return;
        }

        this.store.dispatch(
            ChooseActions.reviewClicked({
                voterAnswers: this.normalizeNoListSelection(this.voterAnswers().getRawValue()),
            }),
        );
    }

    private normalizeNoListSelection(voterAnswers: VoterAnswers): VoterAnswers {
        return {
            ...voterAnswers,
            presentationGroupAnswers: voterAnswers.presentationGroupAnswers.map(
                presentationGroupAnswer => ({
                    ...presentationGroupAnswer,
                    electionAnswers: presentationGroupAnswer.electionAnswers?.map(
                        electionAnswer => ({
                            ...electionAnswer,
                            electionsInformation: electionAnswer.electionsInformation.map(
                                this.normalizeElectionInformation,
                            ),
                        }),
                    ),
                }),
            ),
        };
    }

    private readonly normalizeElectionInformation = (
        electionInfo: ElectionInformationAnswers,
    ): ElectionInformationAnswers => {
        if (!electionInfo.chosenList || electionInfo.chosenList.listIdentification) {
            return electionInfo;
        }

        return {
            ...electionInfo,
            chosenList: {
                listIdentification: electionInfo.emptyListIds.listIdentification,
            },
        };
    };
}
