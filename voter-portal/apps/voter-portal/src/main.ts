import { inject, provideAppInitializer, provideZoneChangeDetection } from '@angular/core';
/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { provideHttpClient, withInterceptorsFromDi, withXhr } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';
import {
    PreloadAllModules,
    provideRouter,
    withHashLocation,
    withInMemoryScrolling,
    withPreloading,
    withRouterConfig,
} from '@angular/router';
import {
    NgbDateAdapter,
    NgbDateParserFormatter,
    NgbDatepickerI18n,
    NgbModalConfig,
} from '@ng-bootstrap/ng-bootstrap';
import { provideEffects } from '@ngrx/effects';
import { provideStore } from '@ngrx/store';
import { provideStoreDevtools } from '@ngrx/store-devtools';
import { provideTranslateService, TranslateCompiler } from '@ngx-translate/core';
import { provideTranslateHttpLoader } from '@ngx-translate/http-loader';
import { environment } from '@vp/voter-portal-data-access';
import {
    SwpDateAdapter,
    SwpDateParserFormatter,
    SwpDatepickerI18n,
    SwpTranslateCompiler,
} from '@vp/voter-portal-ui-services';
import { metaReducers, provideSharedState } from '@vp/voter-portal-ui-state';
import { provideNgxMask } from 'ngx-mask';
import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';

bootstrapApplication(AppComponent, {
    providers: [
        provideZoneChangeDetection(),
        provideStore(
            {},
            {
                metaReducers,
                runtimeChecks: {
                    strictActionImmutability: true,
                    strictStateImmutability: true,
                },
            },
        ),
        provideEffects(),
        environment.production ? [] : provideStoreDevtools(),
        provideHttpClient(withXhr(), withInterceptorsFromDi()),
        provideTranslateService({
            fallbackLang:
                environment.availableLanguages
                    .map(l => l.id)
                    .find(l => navigator.language.includes(l.toLowerCase())) ??
                environment.defaultLang,
            loader: provideTranslateHttpLoader({
                prefix: './assets/i18n/',
                suffix: '.json',
            }),
            compiler: {
                provide: TranslateCompiler,
                useClass: SwpTranslateCompiler,
            },
        }),
        { provide: NgbDateAdapter, useClass: SwpDateAdapter },
        { provide: NgbDateParserFormatter, useClass: SwpDateParserFormatter },
        { provide: NgbDatepickerI18n, useClass: SwpDatepickerI18n },
        provideAppInitializer(() => {
            inject(NgbModalConfig).windowClass = 'notranslate';
        }),
        provideRouter(
            routes,
            withPreloading(PreloadAllModules),
            withHashLocation(),
            withInMemoryScrolling({
                anchorScrolling: 'enabled',
                scrollPositionRestoration: 'top',
            }),
            withRouterConfig({ onSameUrlNavigation: 'reload' }),
        ),
        provideSharedState(),
        provideNgxMask({ validation: false }),
    ],
}).catch(err => console.error(err));
