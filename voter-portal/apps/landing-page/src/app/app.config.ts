/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { provideHttpClient, withXhr } from '@angular/common/http';
import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter, withInMemoryScrolling } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { provideTranslateHttpLoader } from '@ngx-translate/http-loader';
import { appRoutes } from './app.routes';

export const appConfig: ApplicationConfig = {
    providers: [
        provideHttpClient(withXhr()),
        provideZoneChangeDetection({ eventCoalescing: true }),
        provideRouter(
            appRoutes,
            // The skip link in the header is a routerLink with a fragment, so the browser never
            // jumps to the target on its own. Anchor scrolling is what scrolls to #main and gives
            // it the focus.
            withInMemoryScrolling({ anchorScrolling: 'enabled' }),
        ),
        TranslateModule.forRoot({
            loader: provideTranslateHttpLoader({
                prefix: './assets/i18n/',
                suffix: '.json',
            }),
        }).providers!,
    ],
};
