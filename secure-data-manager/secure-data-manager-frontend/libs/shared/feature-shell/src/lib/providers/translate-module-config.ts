/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { provideTranslateService } from '@ngx-translate/core';
import { provideTranslateHttpLoader } from '@ngx-translate/http-loader';
import { environment } from '@sdm/shared-ui-config';

export const provideTranslation = () => {
    return provideTranslateService({
        fallbackLang: environment.fallbackLang,
        loader: provideTranslateHttpLoader({
            prefix: './assets/i18n/',
            suffix: '.json',
        }),
    });
};
