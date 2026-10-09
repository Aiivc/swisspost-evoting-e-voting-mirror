/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NgbProgressbar } from '@ng-bootstrap/ng-bootstrap';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { MockComponent, MockDirective, MockProvider } from 'ng-mocks';
import { RouterLink } from '@angular/router';
import { ComputeService } from './compute.service';
import { ComputeComponent } from './compute.component';

describe('ComputeComponent', () => {
    let component: ComputeComponent;
    let fixture: ComponentFixture<ComputeComponent>;

    beforeEach(async () => {
        jest.useFakeTimers();

        await TestBed.configureTestingModule({
            imports: [ComputeComponent, MockDirective(RouterLink), MockComponent(NgbProgressbar)],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(ComputeService),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ComputeComponent);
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
