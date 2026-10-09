/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { DatasetInfo } from '@sdm/shared-util-types';
import { DataCollectionService } from './data-collection.service';
import { DataCollectionComponent } from './data-collection.component';

describe('DataCollectionComponent', () => {
    let component: DataCollectionComponent;
    let fixture: ComponentFixture<DataCollectionComponent>;

    beforeEach(waitForAsync(() => {
        TestBed.configureTestingModule({
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute({
                    data: {
                        mode: 'testMode',
                        exchangeIndex: 'testExchangeIndex',
                        nextRoute: 'testNextRoute',
                    },
                }),
                MockProvider(DataCollectionService, {
                    getDatasetFilenameList: () => of({ filenames: [] } as unknown as DatasetInfo),
                }),
            ],
        });
    }));

    beforeEach(() => {
        fixture = TestBed.createComponent(DataCollectionComponent);
        component = fixture.componentInstance;
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
