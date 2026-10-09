/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NgbProgressbar } from '@ng-bootstrap/ng-bootstrap';
import { ProgressComponent } from '@sdm/shared-feature-progress';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { MockComponent, MockProvider } from 'ng-mocks';
import { PreComputeService } from './pre-compute.service';
import { PreComputeComponent } from './pre-compute.component';
import { NextButtonComponent } from '@sdm/shared-ui-components';

describe('PreComputeComponent', () => {
    let component: PreComputeComponent;
    let fixture: ComponentFixture<PreComputeComponent>;

    beforeEach(async () => {
        jest.useFakeTimers();

        await TestBed.configureTestingModule({
            imports: [
                PreComputeComponent,
                MockComponent(NextButtonComponent),
                MockComponent(NgbProgressbar),
                MockComponent(ProgressComponent),
            ],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(PreComputeService),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(PreComputeComponent);
        component = fixture.componentInstance;

        fixture.detectChanges();
    });

    afterEach(() => {
        jest.useRealTimers();
    });

    it('should be created', () => {
        expect(component).toBeTruthy();
    });
});
