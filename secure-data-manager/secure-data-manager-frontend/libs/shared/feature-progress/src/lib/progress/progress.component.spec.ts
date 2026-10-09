/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TaskProgressService, WorkflowStateService } from '@sdm/shared-ui-services';
import { provideMockActivatedRoute, provideTestTranslate } from '@sdm/shared-util-testing';
import { WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { MetricService } from './metric.service';
import { ProgressComponent } from './progress.component';

describe('ProgressComponent', () => {
    let component: ProgressComponent;
    let fixture: ComponentFixture<ProgressComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ProgressComponent],
            providers: [
                provideTestTranslate(),
                provideMockActivatedRoute({ data: { workflowStep: 'mockWorkflowStep' } }),
                MockProvider(MetricService, {
                    getProcessorName: () => of('MOCK PROCESSOR'),
                    getUsedMemoryPercentage: () => of(0),
                    getUsedCpuPercentage: () => of(0),
                }),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Ready } as WorkflowState),
                }),
                MockProvider(TaskProgressService, {
                    subscribeProgress: () => EMPTY,
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ProgressComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
