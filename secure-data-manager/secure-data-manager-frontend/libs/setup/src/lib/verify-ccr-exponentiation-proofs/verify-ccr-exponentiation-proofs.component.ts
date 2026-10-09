/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Component, ChangeDetectionStrategy } from '@angular/core';

import { TranslateModule } from '@ngx-translate/core';
import {
    NextButtonComponent,
    PageActionsComponent,
    PageTitleComponent,
} from '@sdm/shared-ui-components';
import { ProgressComponent } from '@sdm/shared-feature-progress';
import { VerifyCcrExponentiationProofsService } from './verify-ccr-exponentiation-proofs.service';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { WorkflowStatus } from '@sdm/shared-util-types';

@Component({
    selector: 'sdm-verify-ccr-exponentiation-proofs',
    standalone: true,
    imports: [
        TranslateModule,
        ProgressComponent,
        PageActionsComponent,
        NextButtonComponent,
        PageTitleComponent,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './verify-ccr-exponentiation-proofs.component.html',
})
export class VerifyCcrExponentiationProofsComponent {
    private workflowStatus!: WorkflowStatus;

    constructor(
        private readonly verifyCcrExponentiationProofsService: VerifyCcrExponentiationProofsService,
        private readonly activatedRoute: ActivatedRoute,
        readonly workflowStates: WorkflowStateService,
    ) {
        const step = this.activatedRoute.snapshot.data['workflowStep'];
        if (!step) return;
        workflowStates
            .get(step)
            .pipe(takeUntilDestroyed())
            .subscribe(state => {
                this.workflowStatus = state.status;
            });
    }

    verify() {
        this.verifyCcrExponentiationProofsService.verify();
    }

    get isInProgress(): boolean {
        return this.workflowStatus === WorkflowStatus.InProgress;
    }
}
