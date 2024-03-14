import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Component, Input, OnChanges } from '@angular/core';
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
export class PageActionsComponent implements OnChanges {
  @Input() forceReady = false;
  @Input() forceInProgress = false;
  @Input() forceComplete = false;
  @Input() forceError = false;

  private workflowStatus!: WorkflowStatus;
  private forcedStatus = false;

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
        this.workflowStatus = state.status;
      });
  }

  get isReady(): boolean {
    return this.forceReady || this.isCurrentStatus(WorkflowStatus.Ready);
  }

  get isInProgress(): boolean {
    return (
      this.forceInProgress || this.isCurrentStatus(WorkflowStatus.InProgress)
    );
  }

  get isComplete(): boolean {
    return this.forceComplete || this.isCurrentStatus(WorkflowStatus.Complete);
  }

  get isError(): boolean {
    return this.forceError || this.isCurrentStatus(WorkflowStatus.Error);
  }

  ngOnChanges() {
    this.forcedStatus =
      this.forceReady ||
      this.forceInProgress ||
      this.forceComplete ||
      this.forceError;
  }

  private isCurrentStatus(status: WorkflowStatus): boolean {
    return !this.forcedStatus && this.workflowStatus === status;
  }
}
