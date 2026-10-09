/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockTranslateServiceProvider } from '@vp/shared-util-testing';
import { MockComponent, MockPipe } from 'ng-mocks';

import { PageNotFoundComponent } from './page-not-found.component';

describe('PageNotFoundComponent', () => {
    let component: PageNotFoundComponent;
    let fixture: ComponentFixture<PageNotFoundComponent>;
    let pushStateSpy: jest.SpyInstance;

    const translations: Record<string, string> = {
        'pagenotfound.explanation': 'Message with <strong>bold</strong> text.',
    };

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [PageNotFoundComponent, MockComponent(IconComponent)],
            declarations: [MockPipe(TranslatePipe, (key: string) => translations[key] || key)],
            providers: [
                provideMockStore({ initialState: {} }),
                MockTranslateServiceProvider(
                    {
                        FR: translations,
                    },
                    'FR',
                ),
            ],
        }).compileComponents();
    });

    beforeEach(() => {
        pushStateSpy = jest.spyOn(window.history, 'pushState');
        fixture = TestBed.createComponent(PageNotFoundComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should show explanation message', () => {
        const strongText: HTMLElement =
            fixture.nativeElement.querySelector('#explanation > strong');
        expect(strongText).toBeTruthy();
    });

    it('should push a history state on init', () => {
        expect(pushStateSpy).toHaveBeenCalled();
    });

    it('should push a history state when browser back or forward is triggered', () => {
        pushStateSpy.mockClear();

        window.dispatchEvent(new PopStateEvent('popstate'));

        expect(pushStateSpy).toHaveBeenCalled();
    });
});
