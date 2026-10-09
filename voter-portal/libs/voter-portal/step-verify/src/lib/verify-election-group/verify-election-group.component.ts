/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { ElectionTexts, SortByPipe } from 'e-voting-libraries-ui-kit';
import { VerifyElectionComponent } from '../verify-election/verify-election.component';

@Component({
    selector: 'vp-verify-election-group',
    templateUrl: './verify-election-group.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [VerifyElectionComponent, SortByPipe],
})
export class VerifyElectionGroupComponent {
    readonly electionTexts = input.required<ElectionTexts>();
}
