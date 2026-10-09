/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { provideTestTranslate } from '@sdm/shared-util-testing';
import { WorkflowState, WorkflowStatus } from '@sdm/shared-util-types';
import { MockProvider } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { DataExchangeService } from '../data-exchange.service';
import { ExportModalComponent } from './export-modal.component';

describe('ExportModalComponent', () => {
    let component: ExportModalComponent;
    let fixture: ComponentFixture<ExportModalComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ExportModalComponent],
            providers: [
                provideTestTranslate(),
                NgbActiveModal,
                MockProvider(WorkflowStateService, {
                    get: () => of({ status: WorkflowStatus.Ready } as WorkflowState),
                }),
                MockProvider(DataExchangeService, {
                    export: () => EMPTY,
                    getExportInfo: () => EMPTY,
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ExportModalComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('exchangeIndex', '1');

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
