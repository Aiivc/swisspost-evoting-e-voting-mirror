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
import { GenerateService } from './generate.service';
import { GenerateComponent } from './generate.component';

describe('GenerateComponent', () => {
    let component: GenerateComponent;
    let fixture: ComponentFixture<GenerateComponent>;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [GenerateComponent, FormsModule, MockComponent(ProgressComponent)],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
                MockProvider(GenerateService),
            ],
        });

        fixture = TestBed.createComponent(GenerateComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
