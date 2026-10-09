/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { provideTestAppRoutes, provideTestTranslate } from '@sdm/shared-util-testing';
import { WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { DecryptService } from './decrypt.service';
import { DecryptComponent } from './decrypt.component';

describe('DecryptComponent', () => {
    let component: DecryptComponent;
    let fixture: ComponentFixture<DecryptComponent>;

    beforeEach(async () => {
        // the component reads `history.state`, which jsdom leaves as `null`
        history.replaceState({}, '');

        await TestBed.configureTestingModule({
            imports: [DecryptComponent],
            providers: [
                provideRouter([]),
                provideTestTranslate(),
                provideTestAppRoutes(),
                MockProvider(DecryptService, {
                    getBallotBoxes: () => of([]),
                }),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Idle } as WorkflowState),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(DecryptComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
