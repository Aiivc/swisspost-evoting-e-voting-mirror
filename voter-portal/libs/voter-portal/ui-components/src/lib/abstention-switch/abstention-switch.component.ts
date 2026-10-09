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
import {
    ConcatPipe,
    isElectionTexts,
    isVoteTexts,
    PresentationGroup,
    PresentationGroupAnswers,
    SortByPipe,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { FormGroupFrom } from 'libs/voter-portal/util-types/src/lib/forms';

@Component({
    selector: 'vp-abstention-switch',
    host: { class: 'form-check form-switch form-check-reverse m-0' },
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
        const presentationGroup = this.group();
        const votes = presentationGroup.votesTexts?.length ?? 0;
        const elections =
            presentationGroup.electionsTexts?.reduce(
                (count, electionTexts) => count + electionTexts.electionsInformation.length,
                0,
            ) ?? 0;
        return { votes, elections, total: votes + elections };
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
