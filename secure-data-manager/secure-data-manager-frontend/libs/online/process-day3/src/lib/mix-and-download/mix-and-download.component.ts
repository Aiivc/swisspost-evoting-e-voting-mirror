/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { Component, TemplateRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule } from '@ngx-translate/core';
import { BallotBoxListComponent } from '@sdm/shared-feature-ballot-box-list';
import {
  DataExchangeService,
  ExportModalComponent,
} from '@sdm/shared-feature-data-exchange';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import {
  BallotBox,
  WorkflowStatus,
  WorkflowStep,
} from '@sdm/shared-util-types';
import { concat, map, Observable, tap } from 'rxjs';
import { filter } from 'rxjs/operators';
import { MixAndDownloadService } from './mix-and-download.service';
import { PageActionsComponent } from '@sdm/shared-ui-components';

@Component({
  selector: 'sdm-mix-and-download',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TranslateModule,
    BallotBoxListComponent,
    PageActionsComponent,
  ],
  templateUrl: './mix-and-download.component.html',
})
export class MixAndDownloadComponent {
  readonly WorkflowStatus = WorkflowStatus;
  mixAndDownloadStatus$: Observable<WorkflowStatus>;
  mixableBallotBoxes = new Set<BallotBox>();
  exportableBallotBoxes = new Set<BallotBox>();
  selectedBallotBoxes: BallotBox[] = [];
  exchangeIndex = '';
  private ballotBoxById = new Map<BallotBox['id'], BallotBox>();

  constructor(
    private readonly mixAndDownloadService: MixAndDownloadService,
    private readonly workflowStates: WorkflowStateService,
    private readonly modalService: NgbModal,
    private readonly activatedRoute: ActivatedRoute,
    private readonly dataExchangeService: DataExchangeService,
  ) {
    this.exchangeIndex = this.activatedRoute.snapshot.data['exchangeIndex'];

    this.mixAndDownloadStatus$ = this.workflowStates
      .get(WorkflowStep.MixAndDownload)
      .pipe(map((state) => state.status));

    const fetchBallotBoxes$ = this.mixAndDownloadService.getBallotBoxes().pipe(
      tap((ballotBoxes) => {
        this.mixableBallotBoxes = new Set(ballotBoxes);
        ballotBoxes.forEach((ballotBox) => {
          this.ballotBoxById.set(ballotBox.id, ballotBox);
        });
      }),
    );

    const moveDownloadedBallotBoxes$ = this.workflowStates
      .get(WorkflowStep.DownloadBallotBox)
      .pipe(
        filter((state) => state.status === WorkflowStatus.Complete),
        tap((state) => {
          const ballotBox = this.ballotBoxById.get(state.contextId ?? '');
          if (!ballotBox) return;

          this.mixableBallotBoxes.delete(ballotBox);
          this.exportableBallotBoxes.add(ballotBox);
        }),
      );

    concat(fetchBallotBoxes$, moveDownloadedBallotBoxes$)
      .pipe(takeUntilDestroyed())
      .subscribe();
  }

  openModal(modalTemplate: TemplateRef<null>) {
    this.modalService
      .open(modalTemplate, {
        ariaLabelledBy: 'confirmation-modal-title',
      })
      .result.then((wasMixAndDownloadConfirmed) => {
        if (!wasMixAndDownloadConfirmed) return;
        this.mixAndDownloadService.mixAndDownload(this.selectedBallotBoxes);
        this.selectedBallotBoxes = [];
      });
  }

  export() {
    const modalRef = this.modalService.open(ExportModalComponent);
    modalRef.componentInstance.exchangeIndex = this.exchangeIndex;

    this.dataExchangeService.export(this.exchangeIndex).subscribe(() => {
      modalRef.componentInstance.isComplete = true;
    });
  }

  get hasSelection(): boolean {
    return this.selectedBallotBoxes.length > 0;
  }
}
