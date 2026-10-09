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
import { DownloadService } from './download.service';
import { DownloadComponent } from './download.component';

describe('DownloadComponent', () => {
    let component: DownloadComponent;
    let fixture: ComponentFixture<DownloadComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [DownloadComponent],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(DownloadService),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(DownloadComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
