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
import {
    VoterPortalConfigStatus,
    VoterPortalSdmConfig,
    WorkflowState,
    WorkflowStatus,
} from '@sdm/shared-util-types';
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

    describe('isModificationNotAllowed', () => {
        it('should be false when the voting server allows the upload', () => {
            component.voterPortalConfig = { uploadAllowed: true } as VoterPortalSdmConfig;

            expect(component.isModificationNotAllowed).toBe(false);
        });

        it('should be false when the voting server did not answer', () => {
            component.voterPortalConfig = undefined;

            expect(component.isModificationNotAllowed).toBe(false);
        });

        it('should be true when the voting server refuses the upload', () => {
            component.voterPortalConfig = { uploadAllowed: false } as VoterPortalSdmConfig;

            expect(component.isModificationNotAllowed).toBe(true);
        });
    });

    describe('updateIsUploadEnabled', () => {
        const givenALocalConfigurationThatDiffersFromTheServer = (uploadAllowed: boolean): void => {
            component.voterPortalConfig = {
                payload: {
                    config: btoa(
                        JSON.stringify({
                            extendedAuthenticationFactorType: 'birthYear',
                            contestsCapabilities: { writeIns: false },
                        }),
                    ),
                },
                state: {
                    config: VoterPortalConfigStatus.NotSynchronized,
                    favicon: VoterPortalConfigStatus.Synchronized,
                    logo: VoterPortalConfigStatus.Synchronized,
                },
                uploadAllowed,
            } as VoterPortalSdmConfig;
        };

        it('should enable the upload when the voting server allows it', () => {
            givenALocalConfigurationThatDiffersFromTheServer(true);

            component.updateIsUploadEnabled();

            expect(component.isUploadEnabled).toBe(true);
        });

        it('should disable the upload when the voting server refuses it', () => {
            givenALocalConfigurationThatDiffersFromTheServer(false);

            component.updateIsUploadEnabled();

            expect(component.isUploadEnabled).toBe(false);
        });
    });
});
