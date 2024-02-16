/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {HttpClient} from '@angular/common/http';
import {Injectable, NgZone} from '@angular/core';
import {WorkflowState, WorkflowStep} from '@sdm/shared-util-types';
import {EMPTY, filter, from, merge, Observable, ReplaySubject, share, shareReplay, switchMap, tap} from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class WorkflowStateService {
  private readonly workflowStates: Observable<WorkflowState>;
  private workflowStateMap: Map<string, Observable<WorkflowState>> = new Map();
  private workflowStateListSource = new ReplaySubject<WorkflowState[]>();

  constructor(
    private readonly ngZone: NgZone,
    private readonly http: HttpClient,
  ) {
    const workflowStates$ = this.getWorkflowStates().pipe(share());

    const workflowUpdates$ = this.workflowStateListSource
      .asObservable()
      .pipe(switchMap((stateList) => from(stateList)));

    // Connect to the SSE
    this.workflowStates = merge(workflowStates$, workflowUpdates$);

    // Register the event observables filtered by step
    Object.values(WorkflowStep).forEach((step) => {
      const stepEvents = this.workflowStates.pipe(
        filter((event) => event.step === step),
        // shareReplay so that each new subscriber immediately receives the latest emitted status
        shareReplay(),
      );

      this.workflowStateMap.set(step, stepEvents);
    });
  }

  getAll(): Observable<WorkflowState[]> {
    return this.http.get<WorkflowState[]>('/sdm-shared/workflow/state').pipe(
      tap((stateList) => {
        this.workflowStateListSource.next(stateList);
      }),
    );
  }

  get(step: WorkflowStep): Observable<WorkflowState> {
    return this.workflowStateMap.get(step) ?? EMPTY;
  }

  private getWorkflowStates(): Observable<WorkflowState> {
    return new Observable((subscriber) => {
      const eventSource = new EventSource('/sdm-shared/workflow/subscribe');

      eventSource.onmessage = (message: MessageEvent<string>) => {
        this.ngZone.run(() => {
          subscriber.next(JSON.parse(message.data));
        });
      };

      eventSource.onerror = (error) => {
        this.ngZone.run(() => {
          subscriber.error(error);
        });
      };
    });
  }
}
