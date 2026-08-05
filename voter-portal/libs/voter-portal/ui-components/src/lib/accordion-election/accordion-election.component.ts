/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
	Component,
	TemplateRef,
	computed,
	contentChild,
	contentChildren,
	inject,
	input,
	output,
	WritableSignal,
	signal,
} from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import {
	AccordionComponent,
	DynamicHeadingComponent,
	IconComponent,
} from '@vp/shared-ui-components';
import {
	ElectionInformation,
	EmptyPosition,
	SortByPipe,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ABSTENTION_INFO } from '../presentation-group/abstention-info.token';
import { ElectionCandidateGroupDirective } from './election-candidate-group.directive';

export type CandidateSortMode = 'selection' | 'position' | 'alphabetical';

@Component({
    selector: 'vp-accordion-election',
    templateUrl: './accordion-election.component.html',
    imports: [
        AccordionComponent,
        DynamicHeadingComponent,
        NgTemplateOutlet,
        ReactiveFormsModule,
        TranslatePipe,
        TranslateTextPipe,
        SortByPipe,
        IconComponent,
    ],
})
export class AccordionElectionComponent {
    protected readonly abstentionInfo = inject(ABSTENTION_INFO, {
        optional: true,
    });

    readonly listTemplate = contentChild<TemplateRef<{}>>('listTemplate');
    readonly candidateHeaderTemplate = contentChild<TemplateRef<{}>>('candidateHeaderTemplate');
    readonly positionTemplate =
        contentChild<TemplateRef<{ emptyPosition: EmptyPosition }>>('positionTemplate');

    readonly candidateGroups = contentChildren(ElectionCandidateGroupDirective);

    readonly electionInformation = input.required<ElectionInformation>();
    readonly filledPositionCount = input<number>();
    readonly showCandidates = input(true);
    readonly collapsed = input<boolean | undefined>();
    readonly disabled = input<boolean | undefined>();
    readonly candidateSortEnabled = input(false);
    readonly selectedCandidatesCount = input(0);
    readonly sortedEmptyPositions = input<EmptyPosition[] | undefined>();
    candidateSortMode: WritableSignal<CandidateSortMode> = signal('selection');

    readonly candidateSortChanged = output<CandidateSortMode>();

    readonly candidateSortOptions: ReadonlyArray<{
        mode: CandidateSortMode;
        labelKey: string;
    }> = [
        {
            mode: 'selection',
            labelKey: 'listandcandidates.sort.selection',
        },
        {
            mode: 'position',
            labelKey: 'listandcandidates.sort.position',
        },
        {
            mode: 'alphabetical',
            labelKey: 'listandcandidates.sort.alphabetical',
        },
    ];

    readonly numberOfMandates = computed(
        () => this.electionInformation().election.numberOfMandates,
    );

    readonly canShowCandidateSort = computed(
        () =>
            this.candidateSortEnabled() &&
            this.showCandidates() &&
            this.electionInformation().lists.length > 0 &&
            this.selectedCandidatesCount() > 1,
    );

    onCandidateSortChange(mode: CandidateSortMode): void {
        this.candidateSortMode.set(mode);
        this.candidateSortChanged.emit(mode);
    }
}
