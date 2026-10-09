/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Directive } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RoutingService } from '@sdm/shared-ui-services';

@Directive({
    selector: '[sdmRouterLinkPrevious]',
    standalone: true,
    hostDirectives: [RouterLink],
})
export class RouterLinkPreviousDirective {
    constructor(
        readonly routerLink: RouterLink,
        readonly routingService: RoutingService,
    ) {
        this.routerLink.routerLink = this.routingService.getLinkToPreviousStep();
    }
}
