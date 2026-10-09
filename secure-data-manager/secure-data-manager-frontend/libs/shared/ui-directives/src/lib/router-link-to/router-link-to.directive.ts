/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Directive, Input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { WorkflowStep } from '@sdm/shared-util-types';
import { RoutingService } from '@sdm/shared-ui-services';

@Directive({
    selector: '[sdmRouterLinkTo]',
    standalone: true,
    hostDirectives: [RouterLink],
})
export class RouterLinkToDirective {
    @Input({ required: true }) sdmRouterLinkTo?: WorkflowStep;

    constructor(
        readonly routerLink: RouterLink,
        readonly routingService: RoutingService,
    ) {
        if (this.sdmRouterLinkTo)
            this.routerLink.routerLink = this.routingService.getLinkTo(this.sdmRouterLinkTo);
    }
}
