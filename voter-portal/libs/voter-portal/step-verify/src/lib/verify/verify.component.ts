/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, computed, inject, Signal } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import {
    DynamicHeadingComponent,
    IconComponent,
    provideHeadingLevel,
} from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import {
    AccordionVoteComponent,
    FooterComponentComponent,
    ModalInvalidCodesComponent,
    PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import {
    getAbstentionChoiceReturnCodes,
    getLoading,
    getPresentationGroups,
    getVoteSentButNotCastInPreviousSession,
    getVoteSentMultipleTimes,
    VerifyActions,
} from '@vp/voter-portal-ui-state';
import { CancelMode, FAQSection } from '@vp/voter-portal-util-types';
import {
    ConcatPipe,
    isElectionTexts,
    isVoteTexts,
    PresentationGroup,
    SortByPipe,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { VerifyElectionGroupComponent } from '../verify-election-group/verify-election-group.component';
import { VerifyVoteQuestionComponent } from '../verify-vote-question/verify-vote-question.component';

@Component({
    selector: 'vp-verify',
    templateUrl: './verify.component.html',
    providers: [provideHeadingLevel(4)],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        IconComponent,
        AccordionVoteComponent,
        VerifyVoteQuestionComponent,
        VerifyElectionGroupComponent,
        FooterComponentComponent,
        PresentationGroupComponent,
        DynamicHeadingComponent,
        TranslatePipe,
        TranslateTextPipe,
        ConcatPipe,
        SortByPipe,
    ],
})
export class VerifyComponent {
    private readonly store = inject(Store);
    private readonly faqService = inject(FAQService);

    protected readonly CancelMode = CancelMode;
    protected readonly FAQSection = FAQSection;
    protected readonly isVoteTexts = isVoteTexts;
    protected readonly isElectionTexts = isElectionTexts;

    private readonly modalService = inject(NgbModal);
    presentationGroups: Signal<PresentationGroup[]> =
        this.store.selectSignal(getPresentationGroups);
    isLoading: Signal<boolean> = this.store.selectSignal(getLoading);
    voteSentButNotCastInPreviousSession: Signal<boolean> = this.store.selectSignal(
        getVoteSentButNotCastInPreviousSession,
    );
    voteSentMultipleTimes: Signal<boolean> = this.store.selectSignal(getVoteSentMultipleTimes);

    readonly abstentionCodeByGroup = computed(() => {
        const abstentionCodes = this.store.selectSignal(getAbstentionChoiceReturnCodes)() ?? [];
        return abstentionCodes.reduce((map, code) => {
            return map.set(code.presentationGroupIdentification, code.abstentionChoiceReturnCode);
        }, new Map<string, string>());
    });

    openInvalidCodesModal() {
        const modalRef = this.modalService.open(ModalInvalidCodesComponent, {
            size: 'lg',
            backdrop: 'static',
            keyboard: false,
        });
        Object.assign(modalRef.componentInstance, {
            title: 'verify.codesdonotmatch.title',
            message: 'verify.codesdonotmatch.message',
            cancelMode: CancelMode.LeaveProcess,
        });
    }

    showFAQ(section: FAQSection): void {
        this.faqService.showFAQ(section);
    }

    validateCodes(): void {
        this.store.dispatch(VerifyActions.codesVerified());
    }
}
