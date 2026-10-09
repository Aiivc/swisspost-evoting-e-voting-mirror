/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { MockProvider } from 'ng-mocks';
import { RequestCcKeysService } from './request-cc-keys.service';
import { RequestCcKeysComponent } from './request-cc-keys.component';

describe('RequestCcKeysComponent', () => {
    let component: RequestCcKeysComponent;
    let fixture: ComponentFixture<RequestCcKeysComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [RequestCcKeysComponent],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(RequestCcKeysService),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(RequestCcKeysComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
