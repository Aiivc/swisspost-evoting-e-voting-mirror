/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
  Component,
  DestroyRef,
  EventEmitter,
  HostBinding,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import {
  BallotBox,
  BallotBoxCategory,
  WorkflowExceptionCode,
  WorkflowState,
  WorkflowStatus,
  WorkflowStep,
} from '@sdm/shared-util-types';
import { combineLatest, filter, map, pipe, startWith } from 'rxjs';

@Component({
  // should be a selector for proper table display
  // eslint-disable-next-line @angular-eslint/component-selector
  selector: 'tr[sdm-ballot-box-list-item]',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  templateUrl: './ballot-box-list-item.component.html',
})
export class BallotBoxListItemComponent implements OnChanges {
  readonly WorkflowStatus = WorkflowStatus;
  mixingStatus?: WorkflowStatus;
  downloadStatus?: WorkflowStatus;
  decryptionStatus?: WorkflowStatus;
  globalStatus?: WorkflowStatus;
  exceptionCode?: WorkflowExceptionCode;
  indicatorClass = '';
  @Input({ required: true }) ballotBox!: BallotBox;
  @Input({ required: true }) isShownWhenIdle!: boolean;
  @Input({ required: true }) isCheckboxEnabled!: boolean;
  @Input() isSelected?: boolean;
  @Output() selectedChange = new EventEmitter<boolean>();
  @Output() isSelectable = new EventEmitter<boolean>();
  @HostBinding('class.table-light') isTestBallotBox?: boolean;
  @HostBinding('class.table-warning') isRegularBallotBox?: boolean;
  private currentStep?: WorkflowStep;

  constructor(
    private readonly workflowStates: WorkflowStateService,
    private readonly destroyRef: DestroyRef,
    private readonly route: ActivatedRoute,
  ) {
    this.route.data.pipe(takeUntilDestroyed()).subscribe((data) => {
      this.currentStep = data['workflowStep'];
    });

    const step = this.route.snapshot.data['workflowStep'];
    if (!step) return;

    this.workflowStates.get(step).subscribe((state: WorkflowState) => {
      this.exceptionCode = state.exceptionCode;
    });
  }

  @HostBinding('class.d-none') get isHidden(): boolean {
    return !this.isShownWhenIdle && this.globalStatus === WorkflowStatus.Idle;
  }

  private get allStatuses(): (WorkflowStatus | undefined)[] {
    switch (this.currentStep) {
      case WorkflowStep.MixAndDownload:
        return [this.mixingStatus, this.downloadStatus];
      case WorkflowStep.Decrypt:
        return [this.decryptionStatus];
      default:
        return [];
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!changes['ballotBox']) return;

    this.isTestBallotBox = this.ballotBox.test;
    this.isRegularBallotBox = !this.ballotBox.test;

    const ballotBoxStatusPipe = this.getStatusPipe();

    const mixingStatus$ = this.workflowStates
      .get(WorkflowStep.MixBallotBox)
      .pipe(ballotBoxStatusPipe);

    const downloadStatus$ = this.workflowStates
      .get(WorkflowStep.DownloadBallotBox)
      .pipe(ballotBoxStatusPipe);

    const decryptionStatus$ = this.workflowStates
      .get(WorkflowStep.DecryptBallotBox)
      .pipe(ballotBoxStatusPipe);

    combineLatest([
      mixingStatus$,
      downloadStatus$,
      decryptionStatus$,
    ]).subscribe(([mixingStatus, downloadStatus, decryptionStatus]) => {
      this.mixingStatus = mixingStatus;
      this.downloadStatus = downloadStatus;
      this.decryptionStatus = decryptionStatus;

      this.globalStatus = this.getGlobalStatus();
      this.indicatorClass = this.getIndicatorClass();

      this.isSelectable.emit(
        this.globalStatus === WorkflowStatus.Ready ||
          this.globalStatus === WorkflowStatus.Error,
      );
    });
  }

  ballotBoxCategory(ballotBox: BallotBox): string {
    return ballotBox.test ? BallotBoxCategory.Test : BallotBoxCategory.Regular;
  }

  private getStatusPipe() {
    return pipe(
      filter((state: WorkflowState) => state.contextId === this.ballotBox.id),
      map((state: WorkflowState) => state.status),
      // required for "combineLatest" to emit the first workflow state
      startWith(undefined),
      takeUntilDestroyed(this.destroyRef),
    );
  }

  private getGlobalStatus(): WorkflowStatus {
    const leastAdvancedStatus =
      this.allStatuses.find(
        (status) => !!status && status !== WorkflowStatus.Complete,
      ) ?? WorkflowStatus.Complete;

    return leastAdvancedStatus ?? WorkflowStatus.Complete;
  }

  private getIndicatorClass() {
    switch (this.globalStatus) {
      case WorkflowStatus.Ready:
        return 'bg-info border-info';
      case WorkflowStatus.Complete:
        return 'bg-success border-success text-white';
      case WorkflowStatus.Error:
        return 'bg-danger border-danger text-white';
      default:
        return 'bg-dark-subtle border-dark-subtle';
    }
  }

  protected readonly WorkflowExceptionCode = WorkflowExceptionCode;
}
