/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, input, ChangeDetectionStrategy } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { ProcessCancellationService } from '@vp/voter-portal-ui-services';
import { CancelMode, FooterCancelMode } from '@vp/voter-portal-util-types';

@Component({
    selector: 'vp-footer',
    templateUrl: './footer.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [IconComponent, TranslatePipe],
})
export class FooterComponentComponent {
    cancelMode = input<FooterCancelMode>();
    private readonly cancellationProcessService = inject(ProcessCancellationService);

    confirmCancellation(): void {
        switch (this.cancelMode()) {
            case CancelMode.CancelVote:
                this.cancellationProcessService.cancelVote();
                break;
            case CancelMode.LeaveProcess:
                this.cancellationProcessService.leaveProcess();
                break;
        }
    }
}
