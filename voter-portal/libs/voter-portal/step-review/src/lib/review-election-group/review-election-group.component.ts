/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { ElectionTexts, SortByPipe } from 'e-voting-libraries-ui-kit';
import { ReviewElectionComponent } from '../review-election/review-election.component';

@Component({
    selector: 'vp-review-election-group',
    templateUrl: './review-election-group.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [ReviewElectionComponent, SortByPipe],
})
export class ReviewElectionGroupComponent {
    readonly electionTexts = input.required<ElectionTexts>();
    readonly hasAbstained = input(false);
}
