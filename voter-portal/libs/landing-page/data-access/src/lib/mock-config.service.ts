/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ConfigurationService} from "@vp/lp-data-access";

@Injectable({
  providedIn: 'root',
})
export class MockConfigService implements ConfigurationService {

  getLayout(): Observable<string> {
    return of('Mocked layout configuration !');
  }
}

export { MockConfigService as LandingConfigService }
