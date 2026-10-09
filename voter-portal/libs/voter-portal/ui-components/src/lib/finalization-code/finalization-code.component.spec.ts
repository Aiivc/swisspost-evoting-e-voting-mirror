/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { IconComponent } from '@vp/shared-ui-components';
import { MockStoreProvider, MockTranslateServiceProvider } from '@vp/shared-util-testing';
import { MockComponent } from 'ng-mocks';
import { FinalizationCodeComponent } from './finalization-code.component';

class MockState {
    voteCastReturnCode = '12345678';
    cast = false;
}

describe('FinalizationCodeComponent', () => {
    let fixture: ComponentFixture<FinalizationCodeComponent>;
    const initialState = Object.freeze(new MockState());

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [FinalizationCodeComponent, MockComponent(IconComponent)],
            providers: [MockStoreProvider(initialState), MockTranslateServiceProvider({})],
        }).compileComponents();
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(FinalizationCodeComponent);
        fixture.componentRef.setInput('headingLevel', '2');
        fixture.detectChanges();
    });

    describe('finalization code', () => {
        it('should show vote cast return code formatted correctly', () => {
            const voteCastReturnCodeElement = fixture.debugElement.query(
                By.css('#vote-cast-return-code'),
            ).nativeElement;
            expect(voteCastReturnCodeElement.textContent).toContain('1234 5678');
        });
    });
});
