/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ElectionInformation, EmptyPosition, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-choose-election-empty-position',
    templateUrl: './choose-election-empty-position.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [AnswerComponent, TranslatePipe, TranslateTextPipe, IconComponent],
})
export class ChooseElectionEmptyPositionComponent {
    readonly emptyPosition = input.required<EmptyPosition>();
    readonly electionInformation = input.required<ElectionInformation>();

    readonly selectionRequested = output<void>();

    readonly positionContext = computed(() => ({
        positionOnList: this.emptyPosition().positionOnList,
        numberOfMandates: this.electionInformation().election.numberOfMandates,
    }));
}
