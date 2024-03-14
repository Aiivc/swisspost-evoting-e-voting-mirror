/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { Injectable, NgZone } from '@angular/core';
import { Observable, Subscriber } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { VotingServerHealth } from '../../../../util-types/src/lib/voting-server-health';
import { environment } from '@sdm/shared-ui-config';

@Injectable({
  providedIn: 'root',
})
export class VotingServerHealthService {
  constructor(
    private readonly ngZone: NgZone,
    private http: HttpClient,
  ) {}

  public getVotingServerName(): Observable<string> {
    return this.http.get(
      `${environment.backendPath}/sdm-online/voting-server-health/server-name`,
      {
        responseType: 'text',
      },
    );
  }

  public getVotingServerHealth(): Observable<VotingServerHealth> {
    return new Observable((subscriber: Subscriber<VotingServerHealth>) => {
      const eventSource = new EventSource(
        `${environment.backendPath}/sdm-online/voting-server-health/subscribe`,
      );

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
