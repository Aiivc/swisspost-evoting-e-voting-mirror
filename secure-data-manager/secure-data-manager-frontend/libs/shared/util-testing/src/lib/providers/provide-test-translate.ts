/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Provider } from '@angular/core';
import { provideTranslateService } from '@ngx-translate/core';

/**
 * Registers ngx-translate for tests.
 *
 * Since ngx-translate 17 the `TranslateService` is no longer `providedIn: 'root'`, so importing
 * `TranslateModule` (mocked or not) no longer makes the service injectable. Any component whose
 * template uses the `translate` pipe or directive therefore needs these providers.
 *
 * No loader is configured: translations resolve to their keys, which is what specs assert against.
 */
export const provideTestTranslate = (): Provider[] => provideTranslateService();
