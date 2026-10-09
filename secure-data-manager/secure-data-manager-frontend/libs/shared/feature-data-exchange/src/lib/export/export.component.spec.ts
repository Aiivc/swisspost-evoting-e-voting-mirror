/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { DataExchangeService } from '../data-exchange.service';
import { ExportComponent } from './export.component';

describe('ExportComponent', () => {
    let component: ComponentFixture<ExportComponent>['componentInstance'];
    let fixture: ComponentFixture<ExportComponent>;

    beforeEach(waitForAsync(() => {
        TestBed.configureTestingModule({
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute({
                    data: {
                        exchangeIndex: 'testExchangeIndex',
                        nextRoute: 'testNextRoute',
                    },
                }),
                MockProvider(DataExchangeService),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Ready } as WorkflowState),
                }),
            ],
        });
    }));

    beforeEach(() => {
        fixture = TestBed.createComponent(ExportComponent);
        component = fixture.componentInstance;
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
