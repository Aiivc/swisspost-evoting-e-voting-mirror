/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { MockStore } from '@ngrx/store/testing';
import { TranslateModule } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockStoreProvider, MockTranslateServiceProvider } from '@vp/shared-util-testing';
import { ConfirmActions } from '@vp/voter-portal-ui-state';
import { MockComponent } from 'ng-mocks';
import { ConfirmComponent } from './confirm.component';

class MockState {
    voteCastReturnCode = '12345678';
    cast = false;
}

describe('ConfirmComponent', () => {
    let fixture: ComponentFixture<ConfirmComponent>;
    let store: MockStore;
    const initialState = Object.freeze(new MockState());

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [TranslateModule, ConfirmComponent, MockComponent(IconComponent)],
            providers: [MockStoreProvider(initialState), MockTranslateServiceProvider({})],
        }).compileComponents();
    });

    beforeEach(() => {
        store = TestBed.inject(MockStore);
        fixture = TestBed.createComponent(ConfirmComponent);
        fixture.detectChanges();
    });

    describe('quit button', () => {
        it('should call quit on click on quit-button', () => {
            jest.spyOn(store, 'dispatch');

            const quitButtonElement = fixture.debugElement.query(
                By.css('#quit-button'),
            ).nativeElement;

            quitButtonElement.click();

            expect(store.dispatch).toHaveBeenCalledWith(ConfirmActions.endClicked());
        });
    });
});
