/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, computed, inject, Signal, ChangeDetectionStrategy } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent, provideHeadingLevel } from '@vp/shared-ui-components';
import {
    AccordionVoteComponent,
    BackendErrorComponent,
    FooterComponentComponent,
    PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import {
    getLoading,
    getPresentationGroups,
    getVoterAnswers,
    ReviewActions,
} from '@vp/voter-portal-ui-state';
import { CancelMode, ConfirmationModalConfig } from '@vp/voter-portal-util-types';
import {
    ConcatPipe,
    isElectionTexts,
    isVoteTexts,
    PresentationGroup,
    RichTextPipe,
    SortByPipe,
    VoterAnswers,
} from 'e-voting-libraries-ui-kit';
import { partition } from 'rxjs';
import { ReviewElectionGroupComponent } from '../review-election-group/review-election-group.component';
import { ReviewVoteQuestionComponent } from '../review-vote-question/review-vote-question.component';
import { SendVoteModalComponent } from '../send-vote-modal/send-vote-modal.component';

@Component({
    selector: 'vp-review',
    templateUrl: './review.component.html',
    providers: [provideHeadingLevel(3)],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        BackendErrorComponent,
        AccordionVoteComponent,
        ReviewVoteQuestionComponent,
        ReviewElectionGroupComponent,
        IconComponent,
        FooterComponentComponent,
        PresentationGroupComponent,
        ConditionallyDescribedByDirective,
        TranslatePipe,
        ConcatPipe,
        SortByPipe,
        RichTextPipe,
    ],
})
export class ReviewComponent {
    private readonly store = inject(Store);
    private readonly modalService = inject(NgbModal);
    private readonly confirmationService = inject(ConfirmationService);

    presentationGroups: Signal<PresentationGroup[]> =
        this.store.selectSignal(getPresentationGroups);
    isLoading: Signal<boolean> = this.store.selectSignal(getLoading);
    voterAnswers: Signal<VoterAnswers> = this.store.selectSignal(getVoterAnswers);

    abstentionByGroup = computed(() =>
        this.voterAnswers().presentationGroupAnswers.reduce(
            (map, group) => map.set(group.presentationGroupIdentification, group.abstention),
            new Map<string, boolean>(),
        ),
    );

    protected readonly isVoteTexts = isVoteTexts;
    protected readonly isElectionTexts = isElectionTexts;

    confirmSeal(): void {
        const sealingModalConfig: ConfirmationModalConfig = {
            title: 'review.confirm.title',
            content: ['review.confirm.questionsealvote', 'review.confirm.hintconfirm'],
            confirmIcon: 'lock',
            confirmLabel: 'review.confirm.yes',
            cancelLabel: 'review.confirm.no',
            modalOptions: { size: 'lg' },
        };

        const [sealingConfirmed$, sealingRejected$] = partition(
            this.confirmationService.confirm(sealingModalConfig),
            wasSealingConfirmed => wasSealingConfirmed,
        );

        sealingConfirmed$.subscribe(() => this.seal());
        sealingRejected$.subscribe(() => this.store.dispatch(ReviewActions.sealVoteCanceled()));
    }

    goBackToChoose(): void {
        this.store.dispatch(ReviewActions.sealVoteCanceled());
    }

    private seal(): void {
        this.store.dispatch(ReviewActions.sealVoteClicked());

        this.modalService.open(SendVoteModalComponent, {
            size: 'lg',
            backdrop: 'static',
            keyboard: false,
            ariaLabelledBy: 'send-vote-modal-title',
            ariaDescribedBy: 'send-vote-modal-description',
        });
    }

    protected readonly CancelMode = CancelMode;
}
