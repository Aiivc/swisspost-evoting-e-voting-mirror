import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Component, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { ActivatedRoute } from '@angular/router';
import { WorkflowExceptionCode, WorkflowStatus } from '@sdm/shared-util-types';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'sdm-page-actions',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './page-actions.component.html',
})
export class PageActionsComponent implements OnChanges {
  @Input() forceReady = false;
  @Input() forceInProgress = false;
  @Input() forceComplete = false;
  @Input() forceError = false;

  private workflowStatus!: WorkflowStatus;
  private forcedStatus = false;

  public errorFeedbackCode!: WorkflowExceptionCode;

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
        this.errorFeedbackCode =
          state.exceptionCode ?? WorkflowExceptionCode.None;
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

  get hasErrorFeedback(): boolean {
    return (
      this.errorFeedbackCode !== null &&
      this.errorFeedbackCode !== WorkflowExceptionCode.None &&
      this.errorFeedbackCode !== WorkflowExceptionCode.Default
    );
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
