/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { Component, DestroyRef, Input, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { NgbProgressbar } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule } from '@ngx-translate/core';
import { TaskProgressService, WorkflowStateService } from '@sdm/shared-ui-services';
import { TaskProgress, WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { filter, Observable, switchMap, take, takeUntil, tap, timer } from 'rxjs';
import { MetricService } from './metric.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
    selector: 'sdm-progress',
    standalone: true,
    imports: [CommonModule, TranslateModule, NgbProgressbar],
    templateUrl: './progress.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './progress.component.scss',
})
export class ProgressComponent {
    @Input() displayMetrics = true;
    workflowState$?: Observable<WorkflowState>;
    processorName$: Observable<string>;
    usedMemoryPercentage = 0;
    usedCpuPercentage = 0;
    runTime = 0;
    taskProgress: TaskProgress | null = null;

    constructor(
        readonly metricService: MetricService,
        readonly workflowStates: WorkflowStateService,
        readonly route: ActivatedRoute,
        private readonly destroyRef: DestroyRef,
        private readonly taskProgressService: TaskProgressService,
    ) {
        this.processorName$ = metricService.getProcessorName();

        const step = this.route.snapshot.data['workflowStep'];
        if (!step) return;

        this.workflowState$ = this.workflowStates.get(step);

        const progressStart$ = this.workflowState$.pipe(
            filter(state => state.status === WorkflowStatus.InProgress),
            tap((state: WorkflowState) => {
                this.runTime = this.getRunTime(state);
            }),
            take(1),
        );

        const progressEnd$ = this.workflowState$.pipe(
            filter(
                state =>
                    state.status === WorkflowStatus.Complete ||
                    state.status === WorkflowStatus.Error,
            ),
            take(1),
        );

        // refresh the timer every second
        const progressTimeRefresher$ = progressStart$.pipe(
            switchMap(() => timer(0, 1000)),
            takeUntil(progressEnd$),
        );

        progressTimeRefresher$.subscribe(() => {
            this.runTime += 1000;
        });

        // refresh the metrics every other second
        const metricsRefresher$ = progressStart$.pipe(
            switchMap(() => timer(0, 1000)),
            takeUntil(progressEnd$),
        );

        metricsRefresher$
            .pipe(switchMap(() => metricService.getUsedMemoryPercentage()))
            .subscribe(usedMemoryPercentage => {
                this.usedMemoryPercentage = usedMemoryPercentage;
            });

        metricsRefresher$
            .pipe(switchMap(() => metricService.getUsedCpuPercentage()))
            .subscribe(usedCpuPercentage => {
                this.usedCpuPercentage = usedCpuPercentage;
            });

        // Subscribe to task progress when step is in progress.
        progressStart$
            .pipe(
                switchMap(() =>
                    this.taskProgressService
                        .subscribeProgress(step)
                        .pipe(takeUntil(progressEnd$), takeUntilDestroyed(destroyRef)),
                ),
            )
            .subscribe({
                next: progress => {
                    this.taskProgress = progress;
                    return progress;
                },
                error: () => (this.taskProgress = null),
            });

        // reset everything when the step is complete
        progressEnd$.subscribe(state => {
            this.usedMemoryPercentage = 0;
            this.usedCpuPercentage = 0;

            if (!state.startTimestamp || !state.endTimestamp) return;

            this.runTime = this.getRunTime(state);
        });
    }

    get estimatedMinutesRemaining(): number | null {
        if (
            !this.taskProgress ||
            this.taskProgress.estimatedRemainingMillis < 0 ||
            this.taskProgress.percentComplete < 10
        ) {
            return null;
        }
        return Math.max(1, Math.round(this.taskProgress.estimatedRemainingMillis / 60000));
    }

    private getRunTime(state: WorkflowState): number {
        const runTimeBase = new Date(2000, 1, 1, 0, 0, 0).getTime();
        const endDate = state.endTimestamp ? new Date(state.endTimestamp) : new Date();
        const startDate = state.startTimestamp ? new Date(state.startTimestamp) : endDate;

        return runTimeBase + (endDate.getTime() - startDate.getTime());
    }
}
