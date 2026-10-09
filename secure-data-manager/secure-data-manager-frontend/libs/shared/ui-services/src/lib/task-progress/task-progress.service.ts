/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Injectable, NgZone } from '@angular/core';
import { Observable, Subscriber } from 'rxjs';
import { TaskProgress, WorkflowStep } from '@sdm/shared-util-types';
import { environment } from '@sdm/shared-ui-config';

/**
 * Service for subscribing to task progress updates for any workflow step via Server-Sent Events.
 */
@Injectable({
    providedIn: 'root',
})
export class TaskProgressService {
    constructor(private readonly ngZone: NgZone) {}

    /**
     * Subscribes to real-time task progress updates for the given workflow step.
     * The returned Observable emits {@link TaskProgress} snapshots and completes when the SSE stream closes.
     */
    subscribeProgress(step: WorkflowStep): Observable<TaskProgress> {
        return new Observable((subscriber: Subscriber<TaskProgress>) => {
            const eventSource = new EventSource(
                `${environment.backendPath}/sdm-shared/workflow/progress/${step}/subscribe`,
            );

            eventSource.onmessage = (message: MessageEvent<string>) => {
                this.ngZone.run(() => {
                    subscriber.next(JSON.parse(message.data));
                });
            };

            eventSource.onerror = () => {
                this.ngZone.run(() => {
                    eventSource.close();
                    subscriber.complete();
                });
            };

            return () => eventSource.close();
        });
    }
}
