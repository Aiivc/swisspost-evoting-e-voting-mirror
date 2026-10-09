/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
/*
 * To mock the backend, use the MockBackendService class
 * to provide the BackendService.
 */
import { Provider } from '@angular/core';
import { BackendService } from './backend.service';
import { OvBackendService } from './ov-backend/ov-backend.service';

export function provideBackend(): Provider {
    return { provide: BackendService, useClass: OvBackendService };
}
