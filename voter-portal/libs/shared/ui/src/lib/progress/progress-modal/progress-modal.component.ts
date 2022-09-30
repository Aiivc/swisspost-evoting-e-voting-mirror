/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input, OnInit} from '@angular/core';
import {NgbActiveModal} from '@ng-bootstrap/ng-bootstrap';
import {environment} from '@swiss-post/backend';
import {IProgressData, IProgressStep} from '@swiss-post/types';
import {combineLatest, merge, Observable, timer} from 'rxjs';
import {delay, filter, take, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'swp-progress',
  templateUrl: './progress-modal.component.html',
  styleUrls: ['./progress-modal.component.scss'],
})
export class ProgressModalComponent implements IProgressData, OnInit {
  @Input() titleLabel!: string;
  @Input() titleSlowLabel!: string;
  @Input() waitingTimeBeforeTitleChanges!: number;
  @Input() steps!: IProgressStep[];
  @Input() error!: Observable<boolean>;
  timeIsUp = false;

  constructor(public activeModal: NgbActiveModal) {
  }

  ngOnInit() {
    const allStepCompleted$ = combineLatest(
      this.steps.map((step) => step.isDone)
    ).pipe(filter((steps) => steps.every((isDone) => isDone)));

    const errorOccurred$ = this.error.pipe(filter((isError) => isError));

    const progressResult$ = merge(allStepCompleted$, errorOccurred$).pipe(
      take(1)
    );

    progressResult$
      .pipe(delay(environment.progressOverlayCloseDelay)) // wait 1s before closing the modal in order to let the user read
      .subscribe(() => {
        this.activeModal.dismiss('Closing progress dialog');
      });

    timer(this.waitingTimeBeforeTitleChanges)
      .pipe(takeUntil(progressResult$)) // cancel the timer if the progress result occurs before its end
      .subscribe(() => {
        this.timeIsUp = true;
      });
  }
}
