/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter } from '@angular/router';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { provideTestTranslate } from '@sdm/shared-util-testing';
import { SdmRoute, WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { StepperItemComponent } from './stepper-item.component';

describe('StepperItemComponent', () => {
    let component: StepperItemComponent;
    let fixture: ComponentFixture<StepperItemComponent>;

    const route: SdmRoute = {
        path: 'step',
        data: { workflowStep: 'mockWorkflowStep' },
    } as SdmRoute;
    const parent: SdmRoute = { path: 'parent' } as SdmRoute;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [StepperItemComponent],
            providers: [
                provideRouter([]),
                provideTestTranslate(),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Ready } as WorkflowState),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(StepperItemComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('route', route);
        fixture.componentRef.setInput('parent', parent);
        fixture.componentRef.setInput('activatedRouteSnapshot', {
            data: { workflowStep: 'mockWorkflowStep' },
        } as unknown as ActivatedRouteSnapshot);

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
