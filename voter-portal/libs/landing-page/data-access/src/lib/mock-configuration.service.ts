/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {ConfigurationService} from "./configuration.service";

@Injectable({
  providedIn: 'root',
})
export class MockConfigurationService extends ConfigurationService {

  protected getConfigurationPath(): string {
    const params = new URLSearchParams(window.location.search);
    const tenant = params.get('tenant') || 'pit';
    return `mock-configuration/${tenant}`;
  }
}

export { MockConfigurationService as TenantConfigurationService }
