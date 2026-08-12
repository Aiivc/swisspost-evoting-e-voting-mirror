/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    ElementRef,
    inject,
    input,
    output,
} from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { ConfirmationService } from 'libs/voter-portal/ui-confirmation/src/lib/confirmation.service';

@Component({
    selector: 'vp-choose-election-candidate',
    templateUrl: './choose-election-candidate.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [AnswerComponent, TranslateTextPipe, IconComponent, TranslatePipe],
})
export class ChooseElectionCandidateComponent {
    private readonly confirmationService = inject(ConfirmationService);
    private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef, {
        self: true,
    });

    readonly electionInformation = input.required<ElectionInformation>();
    readonly filledPositionCount = input.required<number>();
    readonly chosenCandidates = input.required<Candidate[]>();
    readonly candidate = input.required<Candidate>();
    readonly animatedEntry = input.required<boolean>();

    readonly deleted = output<void>();
    readonly accumulated = output<void>();

    readonly isAtMandateLimit = computed(() => {
        return this.filledPositionCount() >= this.electionInformation().election.numberOfMandates;
    });

    readonly isAtAccumulationLimit = computed(() => {
        const candidateAccumulation = this.chosenCandidates().filter(
            candidate =>
                candidate.candidateIdentification === this.candidate().candidateIdentification,
        );

        return (
            candidateAccumulation.length >=
            this.electionInformation().election.candidateAccumulation
        );
    });

    readonly isAccumulationAllowed = computed(() => {
        return this.electionInformation().election.candidateAccumulation > 1;
    });

    readonly canAccumulateCandidate = computed(() => {
        return (
            this.isAccumulationAllowed() &&
            !this.isAtMandateLimit() &&
            !this.isAtAccumulationLimit()
        );
    });

    readonly disabledAccumulationFeedback = computed(() => {
        if (this.canAccumulateCandidate()) return null;
        return {
            id:
                this.electionInformation().election.electionIdentification +
                this.candidate().candidateIdentification +
                '-accumulation-disabled-feedback',
            text: this.isAtMandateLimit()
                ? 'listandcandidates.nomoreavailableseat.screenreader'
                : 'listandcandidates.maxcumulreached.screenreader',
        };
    });

    unselectCandidate() {
        if (
            this.filledPositionCount() !==
            this.electionInformation().election.minimalCandidateSelectionInList
        ) {
            this.emitDeletion();
            return;
        }

        this.confirmationService
            .confirm({
                title: 'listandcandidates.clearconfirm.title',
                content: ['listandcandidates.clearconfirm.message'],
                confirmLabel: 'listandcandidates.clearconfirm.confirm',
            })
            .subscribe(confirmed => {
                if (confirmed) this.emitDeletion();
            });
    }

    private emitDeletion() {
        const el = this.elementRef.nativeElement;
        el.classList.add('candidate-exit-animated');
        el.setAttribute('inert', '');

        const animations = el.getAnimations();
        Promise.allSettled(animations.map(a => a.finished)).then(() => {
            el.classList.remove('candidate-exit-animated');
            el.removeAttribute('inert');
            this.deleted.emit();
        });
    }
}
