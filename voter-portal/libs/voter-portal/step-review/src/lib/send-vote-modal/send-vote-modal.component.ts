/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import {
    getDefinedBackendError,
    getDefinedShortChoiceReturnCodes,
} from '@vp/voter-portal-ui-state';
import { merge } from 'rxjs';
import { take } from 'rxjs/operators';

@Component({
    selector: 'vp-progress',
    templateUrl: './send-vote-modal.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslatePipe],
})
export class SendVoteModalComponent implements OnInit {
    private readonly store = inject(Store);
    private readonly activeModal = inject(NgbActiveModal);

    ngOnInit() {
        const shortChoiceReturnCodes$ = this.store.pipe(getDefinedShortChoiceReturnCodes);
        const backendError$ = this.store.pipe(getDefinedBackendError);

        merge(shortChoiceReturnCodes$, backendError$)
            .pipe(take(1))
            .subscribe(() => {
                this.activeModal.close();
            });
    }
}
