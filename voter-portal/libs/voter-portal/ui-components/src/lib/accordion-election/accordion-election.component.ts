/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    TemplateRef,
    WritableSignal,
    computed,
    contentChild,
    contentChildren,
    inject,
    input,
    output,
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
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { CandidateSortMode, OptionalCandidateSortMode } from '@vp/voter-portal-util-types';
import { ABSTENTION_INFO } from '../presentation-group/abstention-info.token';
import { ElectionCandidateGroupDirective } from './election-candidate-group.directive';

const CANDIDATE_SORT_LABEL_KEYS: Record<CandidateSortMode, string> = {
    selection: 'listandcandidates.sort.selection',
    position: 'listandcandidates.sort.position',
    alphabetical: 'listandcandidates.sort.alphabetical',
};

// Every optional sort mode is offered unless the tenant explicitly narrows the list.
const DEFAULT_OPTIONAL_SORT_MODES: readonly OptionalCandidateSortMode[] = [
    'position',
    'alphabetical',
];

@Component({
    selector: 'vp-accordion-election',
    templateUrl: './accordion-election.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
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

    private readonly configuration = inject(ConfigurationService);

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
    }> = (
        [
            'selection',
            ...(this.configuration.optionalCandidateSortModes ?? DEFAULT_OPTIONAL_SORT_MODES),
        ] as const
    ).map(mode => ({
        mode,
        labelKey: CANDIDATE_SORT_LABEL_KEYS[mode],
    }));

    readonly numberOfMandates = computed(
        () => this.electionInformation().election.numberOfMandates,
    );

    readonly canShowCandidateSort = computed(
        () =>
            this.candidateSortEnabled() &&
            this.candidateSortOptions.length > 1 &&
            this.showCandidates() &&
            this.electionInformation().lists.length > 0 &&
            this.selectedCandidatesCount() > 1,
    );

    onCandidateSortChange(mode: CandidateSortMode): void {
        this.candidateSortMode.set(mode);
        this.candidateSortChanged.emit(mode);
    }
}
