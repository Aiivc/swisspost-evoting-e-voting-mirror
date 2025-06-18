/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {ConfigurationService} from "@vp/lp-data-access";

@Injectable({
  providedIn: 'root',
})
export class LandingConfigService implements ConfigurationService {
  private readonly http = inject(HttpClient);
  private readonly layoutUrl = 'configuration/bs/layout.json';

  getLayout(): Observable<string> {
    return this.http.get<string>(this.layoutUrl);
  }
}
