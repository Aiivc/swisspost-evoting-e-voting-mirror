/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

import { RouterLink } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { RoutingService } from '@sdm/shared-ui-services';

@Component({
    selector: 'sdm-next-button',
    standalone: true,
    imports: [TranslateModule, RouterLink],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './next-button.component.html',
})
export class NextButtonComponent {
    @Input() disabled = false;
    linkToNextStep: string[] | null;

    constructor(readonly routingService: RoutingService) {
        this.linkToNextStep = this.routingService.getLinkToNextStep();
    }
}
