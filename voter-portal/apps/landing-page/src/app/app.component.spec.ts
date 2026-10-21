/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { TenantConfigurationService } from '@vp/landing-page-data-access';
import { FooterElementComponent } from '@vp/landing-page-ui-components';
import { FaviconService } from '@vp/shared-ui-services';
import { createSharedMockTranslateService, MockTranslateService } from '@vp/shared-util-testing';
import { ExternalHeaderComponent } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockProvider, ngMocks } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
    let fixture: ComponentFixture<AppComponent>;
    let translateService: MockTranslateService;

    const translations = {
        de: { common: { skipLink: 'Direkt zum Hauptinhalt.' } },
        fr: { common: { skipLink: 'Passer directement au contenu principal' } },
    };

    function createComponent(defaultLanguage = 'fr') {
        translateService = createSharedMockTranslateService(translations, defaultLanguage);

        TestBed.configureTestingModule({
            imports: [
                AppComponent,
                MockComponent(ExternalHeaderComponent),
                MockComponent(FooterElementComponent),
            ],
            providers: [
                provideRouter([]),
                MockProvider(TenantConfigurationService, {
                    getHeaderConfiguration: jest.fn().mockReturnValue(
                        of({
                            logo: {
                                src: '',
                                title: { de: 'Die Post', fr: 'La Poste' },
                                height: { desktop: 86, mobile: 56 },
                            },
                        }),
                    ),
                    getFooterConfiguration: jest.fn().mockReturnValue(EMPTY),
                    getFavicon: jest.fn().mockReturnValue(EMPTY),
                    getLanguageConfiguration: jest.fn().mockReturnValue(
                        of({
                            availableLanguages: ['de', 'fr'],
                            defaultLanguage,
                        }),
                    ),
                }),
                { provide: TranslateService, useValue: translateService },
                MockProvider(FaviconService),
            ],
        });

        fixture = TestBed.createComponent(AppComponent);
        fixture.detectChanges();
    }

    function getSkipLinks() {
        return ngMocks.findInstance(ExternalHeaderComponent).skipLinks;
    }

    beforeEach(() => {
        document.documentElement.lang = '';
    });

    it('should set the document language to the default language on initialization', () => {
        createComponent('fr');

        expect(document.documentElement.lang).toBe('fr');
    });

    it('should update the document language when the language changes', () => {
        createComponent();

        translateService.use('IT');

        expect(document.documentElement.lang).toBe('it');
    });

    it('should pass a skip link to the main content to the header', () => {
        createComponent('fr');

        expect(getSkipLinks()).toEqual([
            {
                label: 'Passer directement au contenu principal',
                route: '.',
                fragment: 'main',
            },
        ]);
    });

    it('should translate the skip link label when the language changes', () => {
        createComponent('fr');

        translateService.use('de');
        fixture.detectChanges();

        expect(getSkipLinks()[0].label).toBe('Direkt zum Hauptinhalt.');
    });

    it('should make the main content focusable so that the skip link can target it', () => {
        createComponent();

        const main = fixture.debugElement.query(By.css('main#main')).nativeElement;

        expect(main.getAttribute('tabindex')).toBe('-1');
    });
});
