import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Component, HostBinding } from '@angular/core';
import { CommonModule } from '@angular/common';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { ActivatedRoute } from '@angular/router';
import { WorkflowStatus } from '@sdm/shared-util-types';

@Component({
  selector: 'sdm-page-actions',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './page-actions.component.html',
})
export class PageActionsComponent {
  @HostBinding('class.page-actions-ready') isReady = false;
  @HostBinding('class.page-actions-in-progress') isInProgress = false;
  @HostBinding('class.page-actions-complete') isComplete = false;
  @HostBinding('class.page-actions-error') isError = false;

  constructor(
    readonly workflowStates: WorkflowStateService,
    readonly route: ActivatedRoute,
  ) {
    const step = route.snapshot.data['workflowStep'];
    if (!step) return;

    workflowStates
      .get(step)
      .pipe(takeUntilDestroyed())
      .subscribe((state) => {
        this.isReady = state.status === WorkflowStatus.Ready;
        this.isInProgress = state.status === WorkflowStatus.InProgress;
        this.isComplete = state.status === WorkflowStatus.Complete;
        this.isError = state.status === WorkflowStatus.Error;
      });
  }
}
