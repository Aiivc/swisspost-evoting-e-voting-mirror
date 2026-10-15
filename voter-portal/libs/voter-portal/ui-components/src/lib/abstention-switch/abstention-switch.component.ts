import {
    ChangeDetectionStrategy,
    Component,
    computed,
    inject,
    input,
    TemplateRef,
    viewChild,
} from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
    ConcatPipe,
    isElectionTexts,
    isVoteTexts,
    PresentationGroup,
    PresentationGroupAnswers,
    SortByPipe,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-abstention-switch',
    host: { class: 'form-check form-switch m-0' },
    imports: [ReactiveFormsModule, TranslatePipe, TranslateTextPipe, ConcatPipe, SortByPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './abstention-switch.component.html',
})
export class AbstentionSwitchComponent {
    protected readonly isVoteTexts = isVoteTexts;
    protected readonly isElectionTexts = isElectionTexts;

    private readonly modalService = inject(NgbModal);
    private readonly modal = viewChild('modal', { read: TemplateRef });

    readonly presentationGroupAnswers = input.required<FormGroupFrom<PresentationGroupAnswers>>();
    readonly group = input.required<PresentationGroup>();

    readonly abstentionControl = computed(() => {
        return this.presentationGroupAnswers().controls.abstention;
    });

    readonly voteAndElectionCount = computed(() => {
        const { votesTexts, electionsTexts } = this.group();
        const votes = votesTexts.length;
        const elections = electionsTexts.reduce(
            (count, electionTexts) => count + electionTexts.electionsInformation.length,
            0,
        );
        return { votes, elections, total: votes + elections };
    });

    readonly context = computed(() => {
        const presentationGroup = this.group();
        const { votesTexts, electionsTexts } = presentationGroup;

        if (votesTexts.length === 1) {
            return votesTexts[0].voteDescription;
        }

        if (electionsTexts.length === 1 && electionsTexts[0].electionsInformation.length === 1) {
            return electionsTexts[0].electionsInformation[0].election.electionDescription;
        }

        return presentationGroup.presentationGroupDescriptions;
    });

    confirmAbstention(event: Event) {
        const target = event.target as HTMLInputElement;

        if (!target.checked) {
            this.presentationGroupAnswers().enable();
            return;
        }

        event.preventDefault();

        const modalRef = this.modalService.open(this.modal(), {
            size: 'lg',
        });

        modalRef.result
            .then(() => {
                this.presentationGroupAnswers().reset();
                this.presentationGroupAnswers().disable();

                this.abstentionControl().setValue(true);
                this.abstentionControl().enable();
            })
            .catch(() => {
                /* do nothing when modal is dismissed */
            });
    }
}
