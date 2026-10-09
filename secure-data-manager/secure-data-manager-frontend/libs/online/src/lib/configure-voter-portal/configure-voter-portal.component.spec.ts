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
import { EMPTY, of } from 'rxjs';
import { ConfigureVoterPortalComponent } from './configure-voter-portal.component';
import { ConfigureVoterPortalService } from './configure-voter-portal.service';

describe('ConfigureVoterPortalComponent', () => {
    let component: ConfigureVoterPortalComponent;
    let fixture: ComponentFixture<ConfigureVoterPortalComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ConfigureVoterPortalComponent],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(ConfigureVoterPortalService, {
                    getConfiguration: () => EMPTY,
                }),
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Idle } as WorkflowState),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ConfigureVoterPortalComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
