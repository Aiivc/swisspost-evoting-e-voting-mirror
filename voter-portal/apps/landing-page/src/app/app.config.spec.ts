/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { TenantConfigurationService } from '@vp/landing-page-data-access';
import { FaviconService } from '@vp/shared-ui-services';
import { createSharedMockTranslateService } from '@vp/shared-util-testing';
import { MockProvider } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { AppComponent } from './app.component';
import { appConfig } from './app.config';

describe('appConfig', () => {
    let host: HTMLElement;

    const translations = {
        fr: { common: { skipLink: 'Passer directement au contenu principal' } },
    };

    beforeEach(() => {
        host = document.createElement('lp-root');
        document.body.appendChild(host);

        // jsdom implements neither scrolling nor the layout the viewport scroller reads.
        window.scrollTo = jest.fn();
    });

    afterEach(() => {
        host.remove();
    });

    function bootstrapApp() {
        TestBed.configureTestingModule({
            providers: [
                ...appConfig.providers,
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
                    getContentConfiguration: jest.fn().mockReturnValue(of([])),
                    getMode: jest.fn().mockReturnValue(EMPTY),
                    getLanguageConfiguration: jest
                        .fn()
                        .mockReturnValue(
                            of({ availableLanguages: ['de', 'fr'], defaultLanguage: 'fr' }),
                        ),
                }),
                {
                    provide: TranslateService,
                    useValue: createSharedMockTranslateService(translations, 'fr'),
                },
                MockProvider(FaviconService),
            ],
        });

        TestBed.inject(ApplicationRef).bootstrap(AppComponent, host);
    }

    function getMain() {
        return host.querySelector('main#main');
    }

    /** Lets the router scroller emit its deferred scroll event and applies the result. */
    async function settle() {
        await new Promise(resolve => setTimeout(resolve, 20));
        TestBed.inject(ApplicationRef).tick();
    }

    async function activateSkipLink() {
        await TestBed.inject(Router).navigate([], { fragment: 'main' });
        await settle();
    }

    it('should move the focus to the main landmark when the skip link is activated', async () => {
        bootstrapApp();
        await settle();

        expect(document.activeElement).not.toBe(getMain());

        await activateSkipLink();

        expect(document.activeElement).toBe(getMain());
    });

    it('should move the focus back to the main landmark when the skip link is activated again', async () => {
        bootstrapApp();
        await activateSkipLink();

        (document.activeElement as HTMLElement).blur();
        await activateSkipLink();

        expect(document.activeElement).toBe(getMain());
    });
});
