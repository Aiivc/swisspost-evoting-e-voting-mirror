/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { MixAndDownloadService } from './mix-and-download.service';
import { MixAndDownloadComponent } from './mix-and-download.component';

describe('MixAndDownloadComponent', () => {
    let component: MixAndDownloadComponent;
    let fixture: ComponentFixture<MixAndDownloadComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [MixAndDownloadComponent],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(MixAndDownloadService, {
                    getBallotBoxes: () => of([]),
                }),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Idle } as WorkflowState),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(MixAndDownloadComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
