/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Metric } from '@sdm/shared-util-types';
import { forkJoin, map, Observable } from 'rxjs';
import { environment } from '@sdm/shared-ui-config';

@Injectable({
    providedIn: 'root',
})
export class MetricService {
    private readonly cpuHistory: number[] = [];
    private readonly memoryHistory: number[] = [];

    constructor(private readonly http: HttpClient) {}

    getProcessorName(): Observable<string> {
        return this.http
            .get<Metric>(`${environment.backendPath}/sdm-shared/metrics/processorName`)
            .pipe(map(metric => metric.name));
    }

    getUsedCpuPercentage(): Observable<number> {
        const raw$ = this.http
            .get<Metric>(`${environment.backendPath}/actuator/metrics/system.cpu.usage`)
            .pipe(map(metric => this.getFirstMeasurement(metric) * 100));
        return this.smoothed(raw$, this.cpuHistory);
    }

    getUsedMemoryPercentage(): Observable<number> {
        const raw$ = forkJoin({
            committedMemory: this.getCommittedMemory(),
            maxMemory: this.getMaxMemory(),
        }).pipe(
            map(({ committedMemory, maxMemory }) => {
                if (maxMemory === 0) return 0;
                return Math.round((committedMemory / maxMemory) * 100);
            }),
        );
        return this.smoothed(raw$, this.memoryHistory);
    }

    private smoothed(
        source$: Observable<number>,
        history: number[],
        windowSize = 5,
    ): Observable<number> {
        return source$.pipe(
            map(value => {
                history.push(value);
                if (history.length > windowSize) {
                    history.shift();
                }
                return Math.round(history.reduce((a, b) => a + b, 0) / history.length);
            }),
        );
    }

    private getCommittedMemory(): Observable<number> {
        return this.http
            .get<Metric>(`${environment.backendPath}/actuator/metrics/jvm.memory.committed`)
            .pipe(map(metric => this.getFirstMeasurement(metric)));
    }

    private getMaxMemory(): Observable<number> {
        return this.http
            .get<Metric>(`${environment.backendPath}/actuator/metrics/jvm.memory.max`)
            .pipe(map(metric => this.getFirstMeasurement(metric)));
    }

    private getFirstMeasurement(metric: Metric): number {
        return metric.measurements[0].value;
    }
}
