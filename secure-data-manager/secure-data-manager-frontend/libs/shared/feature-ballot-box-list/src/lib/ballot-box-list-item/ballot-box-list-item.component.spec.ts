/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ResultsModalService } from '@sdm/shared-feature-results';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { provideMockActivatedRoute, provideTestTranslate } from '@sdm/shared-util-testing';
import { BallotBox, WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { BallotBoxListItemComponent } from './ballot-box-list-item.component';

describe('BallotBoxListItemComponent', () => {
    let component: BallotBoxListItemComponent;
    let fixture: ComponentFixture<BallotBoxListItemComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [BallotBoxListItemComponent],
            providers: [
                provideTestTranslate(),
                provideMockActivatedRoute({ data: { workflowStep: 'mockWorkflowStep' } }),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Idle } as WorkflowState),
                }),
                MockProvider(ResultsModalService),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(BallotBoxListItemComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('ballotBox', {
            id: 'mockBallotBoxId',
            test: false,
        } as BallotBox);
        fixture.componentRef.setInput('isShownWhenIdle', true);
        fixture.componentRef.setInput('isCheckboxEnabled', true);

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
