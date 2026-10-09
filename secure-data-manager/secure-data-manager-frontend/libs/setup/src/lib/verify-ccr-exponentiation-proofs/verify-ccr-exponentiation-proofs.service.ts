/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '@sdm/shared-ui-config';

@Injectable({
    providedIn: 'root',
})
export class VerifyCcrExponentiationProofsService {
    private readonly url = `${environment.backendPath}/sdm-setup/verify-ccr-exponentiation-proofs`;

    constructor(private readonly httpClient: HttpClient) {}

    verify(): void {
        this.httpClient.post(this.url, {}).subscribe();
    }
}
