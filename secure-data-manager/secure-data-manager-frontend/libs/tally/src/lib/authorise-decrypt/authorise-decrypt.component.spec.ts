/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import {
    MockBoardMember,
    provideTestAppRoutes,
    provideTestTranslate,
    RandomArray,
} from '@sdm/shared-util-testing';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { AuthoriseDecryptService } from './authorise-decrypt.service';
import { AuthoriseDecryptComponent } from './authorise-decrypt.component';

describe('AuthoriseDecryptComponent', () => {
    let component: AuthoriseDecryptComponent;
    let fixture: ComponentFixture<AuthoriseDecryptComponent>;

    beforeEach(async () => {
        // the component reads `history.state`, which jsdom leaves as `null`
        history.replaceState({}, '');

        await TestBed.configureTestingModule({
            imports: [AuthoriseDecryptComponent],
            providers: [
                provideRouter([]),
                provideTestTranslate(),
                provideTestAppRoutes(),
                MockProvider(AuthoriseDecryptService, {
                    getElectoralBoardMembers: () => of(RandomArray(MockBoardMember)),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(AuthoriseDecryptComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
