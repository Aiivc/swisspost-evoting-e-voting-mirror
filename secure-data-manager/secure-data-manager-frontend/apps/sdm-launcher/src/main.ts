/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { bootstrapSdmApplication } from '@sdm/shared-feature-shell';
import { appRoutes } from './app.routes';

import '@angular/localize/init';

bootstrapSdmApplication(appRoutes);
