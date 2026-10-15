/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { EventEmitter } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LangChangeEvent, TranslateService } from '@ngx-translate/core';
import { TenantConfigurationService } from '@vp/landing-page-data-access';
import { FooterElementComponent } from '@vp/landing-page-ui-components';
import { FaviconService } from '@vp/shared-ui-services';
import { ExternalHeaderComponent } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockProvider } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
    let fixture: ComponentFixture<AppComponent>;
    let mockLangChange: EventEmitter<LangChangeEvent>;

    function createComponent(defaultLanguage = 'fr') {
        TestBed.configureTestingModule({
            imports: [
                AppComponent,
                MockComponent(ExternalHeaderComponent),
                MockComponent(FooterElementComponent),
            ],
            providers: [
                provideRouter([]),
                MockProvider(TenantConfigurationService, {
                    getHeaderConfiguration: jest.fn().mockReturnValue(EMPTY),
                    getFooterConfiguration: jest.fn().mockReturnValue(EMPTY),
                    getFavicon: jest.fn().mockReturnValue(EMPTY),
                    getLanguageConfiguration: jest.fn().mockReturnValue(
                        of({
                            availableLanguages: ['de', 'fr'],
                            defaultLanguage,
                        }),
                    ),
                }),
                MockProvider(TranslateService, {
                    onLangChange: mockLangChange,
                    addLangs: jest.fn(),
                    setFallbackLang: jest.fn(),
                    use: jest.fn(),
                }),
                MockProvider(FaviconService),
            ],
        });

        fixture = TestBed.createComponent(AppComponent);
        fixture.detectChanges();
    }

    beforeEach(() => {
        mockLangChange = new EventEmitter<LangChangeEvent>();
        document.documentElement.lang = '';
    });

    it('should set the document language to the default language on initialization', () => {
        createComponent('fr');

        expect(document.documentElement.lang).toBe('fr');
    });

    it('should update the document language when the language changes', () => {
        createComponent();

        mockLangChange.emit({ lang: 'IT', translations: {} });

        expect(document.documentElement.lang).toBe('it');
    });
});
