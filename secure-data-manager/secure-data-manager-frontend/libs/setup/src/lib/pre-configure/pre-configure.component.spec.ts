/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ProgressComponent } from '@sdm/shared-feature-progress';
import { SummaryService, WorkflowStateService } from '@sdm/shared-ui-services';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockComponent, MockProvider } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { NextButtonComponent } from '@sdm/shared-ui-components';
import { PreConfigureComponent } from './pre-configure.component';
import { PreConfigureService } from './pre-configure.service';

describe('PreConfigureComponent', () => {
    let component: PreConfigureComponent;
    let fixture: ComponentFixture<PreConfigureComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                PreConfigureComponent,
                MockComponent(NextButtonComponent),
                MockComponent(ProgressComponent),
            ],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(PreConfigureService, {
                    previewSummary: () => EMPTY,
                }),
                MockProvider(SummaryService, {
                    getConfigurationSummary: () => EMPTY,
                }),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Idle } as WorkflowState),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(PreConfigureComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
