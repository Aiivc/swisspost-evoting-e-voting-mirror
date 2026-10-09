/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { ProgressComponent } from '@sdm/shared-feature-progress';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { MockComponent, MockProvider } from 'ng-mocks';
import { EMPTY } from 'rxjs';
import { GeneratePrintFileService } from './generate-print-file.service';
import { GeneratePrintFileComponent } from './generate-print-file.component';

describe('GeneratePrintFileComponent', () => {
    let component: GeneratePrintFileComponent;
    let fixture: ComponentFixture<GeneratePrintFileComponent>;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [GeneratePrintFileComponent, FormsModule, MockComponent(ProgressComponent)],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(GeneratePrintFileService, {
                    getPrintInfo: () => EMPTY,
                    generatePrintFile: () => EMPTY,
                }),
            ],
        });

        fixture = TestBed.createComponent(GeneratePrintFileComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
