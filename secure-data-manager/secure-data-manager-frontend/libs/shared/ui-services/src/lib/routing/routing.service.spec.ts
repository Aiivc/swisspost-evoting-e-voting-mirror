/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { APP_ROUTES, SdmRoute } from '@sdm/shared-util-types';

import { RoutingService } from './routing.service';

describe('RoutingService', () => {
    let service: RoutingService;

    const routes: SdmRoute[] = [
        { path: 'first', data: { workflowStep: 'firstStep' } },
        { path: 'second', data: { workflowStep: 'secondStep' } },
    ] as SdmRoute[];

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                {
                    provide: APP_ROUTES,
                    useValue: routes,
                },
            ],
        });
        service = TestBed.inject(RoutingService);
    });

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    it('should register a link for each route with a workflow step', () => {
        expect(service.getLinkTo('firstStep' as never)).toEqual(['/', 'first']);
        expect(service.getLinkTo('secondStep' as never)).toEqual(['/', 'second']);
    });

    it('should return null for an unknown workflow step', () => {
        expect(service.getLinkTo('unknownStep' as never)).toBeNull();
    });
});
