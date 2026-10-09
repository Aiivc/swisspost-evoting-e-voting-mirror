/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockComponent } from 'ng-mocks';
import {
    provideMockActivatedRoute,
    provideTestAppRoutes,
    provideTestTranslate,
} from '@sdm/shared-util-testing';
import { PasswordCreationComponent } from '@sdm/shared-feature-passwords';
import { ConstituteElectoralBoardComponent } from './constitute-electoral-board.component';

describe('BoardConstitutionComponent', () => {
    let component: ConstituteElectoralBoardComponent;
    let fixture: ComponentFixture<ConstituteElectoralBoardComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ConstituteElectoralBoardComponent, MockComponent(PasswordCreationComponent)],
            providers: [
                provideTestTranslate(),
                provideTestAppRoutes(),
                provideMockActivatedRoute(),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ConstituteElectoralBoardComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
